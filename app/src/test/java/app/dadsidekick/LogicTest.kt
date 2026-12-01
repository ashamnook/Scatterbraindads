package app.dadsidekick

import app.dadsidekick.data.Category
import app.dadsidekick.data.Household
import app.dadsidekick.data.InfoEntry
import app.dadsidekick.data.Item
import app.dadsidekick.data.Role
import app.dadsidekick.data.Urgency
import app.dadsidekick.logic.Categoriser
import app.dadsidekick.logic.Face
import app.dadsidekick.logic.MoodEngine
import app.dadsidekick.logic.NudgePlanner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class LogicTest {
    private val hour = 3_600_000L
    private val now = 1_800_000_000_000L
    private val noon = LocalTime.NOON
    private val home = Household(plannerName = "Sam", doerName = "Alex", babyName = "Rowan")

    private fun item(
        id: String, dueInHours: Long? = null, fromPlanner: Boolean = true, urgency: Urgency? = Urgency.SOON,
        category: Category = Category.OTHERS, nudges: Int = 0, createdHoursAgo: Long = 72, done: Boolean = false,
        lastNudgeHoursAgo: Long? = null, text: String = id,
    ) = Item(
        id = id, text = text, dueAt = dueInHours?.let { now + it * hour }, fromPlanner = fromPlanner,
        urgency = if (fromPlanner) urgency else null, category = category, nudges = nudges,
        createdAt = now - createdHoursAgo * hour, done = done, lastNudgeAt = lastNudgeHoursAgo?.let { now - it * hour },
    )

    private fun ids(plan: List<Item>) = plan.map { it.id }

    // ---------- Nudges ----------

    @Test fun urgentNudgesStraightAwayThenOnceMoreNearTheDeadline() {
        assertEquals(listOf("u"), ids(NudgePlanner.plan(listOf(item("u", 10, urgency = Urgency.URGENT)), now, noon, 0).doerNudges))
        // Already nudged once 5 hours ago; deadline 1 hour away: the final nudge is due.
        assertEquals(listOf("u"), ids(NudgePlanner.plan(listOf(item("u", 1, urgency = Urgency.URGENT, nudges = 1, lastNudgeHoursAgo = 5)), now, noon, 0).doerNudges))
        // Deadline still 6 hours away: wait.
        assertTrue(NudgePlanner.plan(listOf(item("u", 6, urgency = Urgency.URGENT, nudges = 1, lastNudgeHoursAgo = 1)), now, noon, 0).doerNudges.isEmpty())
    }

    @Test fun wheneverNeverNudgesAndSoonNudgesOnce() {
        val plan = NudgePlanner.plan(
            listOf(item("w", 3, urgency = Urgency.WHENEVER), item("s", 3), item("s2", 3, nudges = 1)), now, noon, 0,
        )
        assertEquals(listOf("s"), ids(plan.doerNudges))
    }

    @Test fun capOfThreeADayAndQuietHours() {
        val many = (1..5).map { item("u$it", it.toLong(), urgency = Urgency.URGENT) }
        assertEquals(3, NudgePlanner.plan(many, now, noon, 0).doerNudges.size)
        assertEquals(1, NudgePlanner.plan(many, now, noon, 2).doerNudges.size)
        assertTrue(NudgePlanner.plan(many, now, LocalTime.of(22, 0), 0).doerNudges.isEmpty())
    }

    @Test fun missedUrgentDeadlinePromptsThePlannerOnce() {
        val missed = item("m", -1, urgency = Urgency.URGENT)
        assertEquals(listOf("m"), ids(NudgePlanner.plan(listOf(missed), now, noon, 0).plannerPrompts))
        assertTrue(NudgePlanner.plan(listOf(missed.copy(missedPrompted = true)), now, noon, 0).plannerPrompts.isEmpty())
        assertTrue(NudgePlanner.plan(listOf(item("s", -1)), now, noon, 0).plannerPrompts.isEmpty())
    }

    @Test fun doersOwnDatedItemGetsOneReminder() {
        assertEquals(listOf("mine"), ids(NudgePlanner.plan(listOf(item("mine", 5, fromPlanner = false)), now, noon, 0).doerNudges))
        assertTrue(NudgePlanner.plan(listOf(item("undated", null, fromPlanner = false)), now, noon, 0).doerNudges.isEmpty())
    }

    // ---------- Moods ----------

    @Test fun babyMoodsInPriorityOrder() {
        fun baby(vararg texts: String) = MoodEngine.moods(
            texts.map { item(it, 5, category = Category.BABY, text = it) }, now, home, Role.DOER,
        )[2].face
        assertEquals(Face.HAPPY, baby())
        assertEquals(Face.SLEEPY, baby("Put Rowan down for his nap"))
        assertEquals(Face.CRANKY, baby("Nappies", "Put Rowan down for his nap"))
        assertEquals(Face.HUNGRY, baby("Nappies", "Do the night feed"))
    }

    @Test fun plannerAndDoerMoods() {
        val urgentOpen = listOf(item("a", 5, urgency = Urgency.URGENT))
        val moods = MoodEngine.moods(urgentOpen, now, home, Role.DOER)
        assertEquals(Face.HAPPY, moods[0].face)
        assertEquals(Face.WORRIED, moods[1].face)
        assertEquals("Sam", moods[1].name)
        assertEquals("You", moods[0].name)

        val five = (1..5).map { item("x$it", 5) }
        val m2 = MoodEngine.moods(five, now, home, Role.PLANNER)
        assertEquals(Face.OVERWHELMED, m2[0].face)
        assertEquals(Face.TIRED, m2[1].face)
        assertEquals("Alex", m2[0].name)

        val lateOne = listOf(item("late", -2, fromPlanner = false))
        assertEquals(Face.IRRITABLE, MoodEngine.moods(lateOne, now, home, Role.DOER)[0].face)
    }

    // ---------- Categories ----------

    @Test fun guessesCategories() {
        assertEquals(Category.BABY, Categoriser.guess("Nappies by Friday", "Rowan", "Alex", fromPlanner = true))
        assertEquals(Category.BABY, Categoriser.guess("Book Rowan's 6 week check", "Rowan", "Alex", fromPlanner = true))
        assertEquals(Category.PARTNER, Categoriser.guess("Pick up my prescription", "Rowan", "Alex", fromPlanner = true))
        assertEquals(Category.OTHERS, Categoriser.guess("Birthday card for your mum", "Rowan", "Alex", fromPlanner = true))
        assertEquals(Category.ME, Categoriser.guess("Book Alex's physio", "Rowan", "Alex", fromPlanner = true))
        assertEquals(Category.PARTNER, Categoriser.guess("Book Sam a massage", "Rowan", "Sam", fromPlanner = false))
        assertEquals(Category.ME, Categoriser.guess("Gym tomorrow morning", "Rowan", "Sam", fromPlanner = false))
    }

    @Test fun matchesNeedToKnow() {
        val entries = listOf(InfoEntry(label = "Nappies", value = "Pampers, size 3"), InfoEntry(label = "Wipes", value = "Unscented water wipes"))
        assertEquals("Pampers, size 3", Categoriser.matchInfo("we need nappies", entries))
        assertEquals("Unscented water wipes", Categoriser.matchInfo("Wipes are low", entries))
        assertNull(Categoriser.matchInfo("Put Rowan down for his nap", entries))
    }
}
