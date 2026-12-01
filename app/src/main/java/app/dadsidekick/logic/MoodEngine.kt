package app.dadsidekick.logic

import app.dadsidekick.data.Category
import app.dadsidekick.data.Household
import app.dadsidekick.data.Item
import app.dadsidekick.data.Role
import app.dadsidekick.data.Urgency

/** Faces the avatars can pull. Each person uses only some of them. */
enum class Face(val label: String) {
    HAPPY("Happy"),
    TIRED("Tired"), WORRIED("Worried"), // planner
    OVERWHELMED("Overwhelmed"), IRRITABLE("Irritable"), // doer
    HUNGRY("Hungry"), SLEEPY("Sleepy"), CRANKY("Cranky"), // baby
}

enum class Person { DOER, PLANNER, BABY }

/** What one avatar card shows. [focus] is the item its action button should open, if any. */
data class Mood(
    val person: Person,
    val name: String,
    val face: Face,
    val says: String,
    val focus: Item?,
)

/**
 * Tamagotchi-style moods from what's still open.
 * - Planner: Worried (anything urgent or overdue from her is open) > Tired (2+ open) > Happy.
 * - Doer: Overwhelmed (5+ open) > Irritable (3-4 open, or something overdue) > Happy.
 * - Baby: Hungry (feeding task) > Cranky (nappies, wipes, overdue, or 3+ open) > Sleepy (nap/bed task) > Happy.
 * Messages are written for whoever is looking ([viewer]).
 */
object MoodEngine {
    private val feeding = Regex("""feed|bottle|formula|milk""", RegexOption.IGNORE_CASE)
    private val changing = Regex("""napp|wipe|change""", RegexOption.IGNORE_CASE)
    private val sleeping = Regex("""\bnap\b|sleep|bed|settle""", RegexOption.IGNORE_CASE)

    fun moods(items: List<Item>, nowMillis: Long, household: Household, viewer: Role): List<Mood> {
        val open = items.filter { !it.done }.sortedWith(compareBy<Item> { it.dueAt == null }.thenBy { it.dueAt }.thenBy { it.createdAt })
        val overdue = { it: Item -> it.dueAt != null && it.dueAt < nowMillis }
        return listOf(doer(open, overdue, household, viewer), planner(open, overdue, household, viewer), baby(open, overdue, household))
    }

    private fun doer(open: List<Item>, overdue: (Item) -> Boolean, h: Household, viewer: Role): Mood {
        val late = open.firstOrNull(overdue)
        val n = open.size
        val face = when {
            n >= 5 -> Face.OVERWHELMED
            n >= 3 || late != null -> Face.IRRITABLE
            else -> Face.HAPPY
        }
        val mine = viewer == Role.DOER
        val says = when (face) {
            Face.HAPPY -> if (mine) "Smashing it." else "On top of things."
            Face.OVERWHELMED -> if (mine) "$n on the go. Pick just one." else "$n on ${h.doerName}’s plate. Go easy."
            else -> when {
                mine && late != null -> "“${late.text}” is nagging at you."
                mine -> "$n left. Nearly there."
                else -> "A bit short-fused. $n things left."
            }
        }
        return Mood(Person.DOER, if (mine) "You" else h.doerName, face, says, late ?: open.firstOrNull())
    }

    private fun planner(open: List<Item>, overdue: (Item) -> Boolean, h: Household, viewer: Role): Mood {
        val hers = open.filter { it.fromPlanner }
        val urgent = hers.filter { it.urgency == Urgency.URGENT || overdue(it) }
        val face = when {
            urgent.isNotEmpty() -> Face.WORRIED
            hers.size >= 2 -> Face.TIRED
            else -> Face.HAPPY
        }
        val mine = viewer == Role.PLANNER
        val says = if (mine) {
            when (face) {
                Face.HAPPY -> "You’ve handed it all over. Breathe."
                Face.TIRED -> "${hers.size} things with ${h.doerName}. Rest if you can."
                else -> "${urgent.size} urgent ${if (urgent.size == 1) "thing" else "things"} open. Parentoo is nudging ${h.doerName}."
            }
        } else {
            when (face) {
                Face.HAPPY -> "Feeling looked after. Thank you!"
                Face.TIRED -> "Running on empty. Could you take “${hers.first().text}”?"
                else -> "A bit worried about “${urgent.first().text}”."
            }
        }
        return Mood(Person.PLANNER, if (mine) "You" else h.plannerName, face, says, urgent.firstOrNull() ?: hers.firstOrNull())
    }

    private fun baby(open: List<Item>, overdue: (Item) -> Boolean, h: Household): Mood {
        val babyOpen = open.filter { it.category == Category.BABY }
        val hungry = babyOpen.firstOrNull { feeding.containsMatchIn(it.text) }
        val cranky = babyOpen.firstOrNull(overdue)
            ?: babyOpen.firstOrNull { changing.containsMatchIn(it.text) }
            ?: babyOpen.takeIf { it.size >= 3 }?.first()
        val sleepy = babyOpen.firstOrNull { sleeping.containsMatchIn(it.text) }
        val (face, task) = when {
            hungry != null -> Face.HUNGRY to hungry
            cranky != null -> Face.CRANKY to cranky
            sleepy != null -> Face.SLEEPY to sleepy
            babyOpen.isNotEmpty() -> Face.CRANKY to babyOpen.first()
            else -> Face.HAPPY to null
        }
        val says = when {
            task == null -> "All fed, changed and cosy. Coo!"
            face == Face.HUNGRY -> "Feed me! “${task.text}”."
            face == Face.SLEEPY -> "Yaaawn… time for “${task.text}”."
            overdue(task) -> "Grumble… “${task.text}” is overdue."
            else -> "Grumble… still waiting on “${task.text}”."
        }
        return Mood(Person.BABY, h.babyName, face, says, task)
    }
}
