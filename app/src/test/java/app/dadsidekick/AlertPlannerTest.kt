package app.dadsidekick

import app.dadsidekick.alerts.AlertPlanner
import app.dadsidekick.data.Item
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class AlertPlannerTest {
    private val hour = 3_600_000L
    private val now = 1_000_000_000_000L
    private val today = LocalDate.of(2026, 12, 1)
    private val noon = LocalTime.NOON

    private fun item(id: String, dueInHours: Long?, createdHoursAgo: Long = 72, alerted: Boolean = false) = Item(
        id = id,
        text = id,
        dueAt = dueInHours?.let { now + it * hour },
        createdAt = now - createdHoursAgo * hour,
        alertedAt = if (alerted) now - hour else null,
    )

    private fun pick(items: List<Item>, time: LocalTime = noon, last: LocalDate? = null) =
        AlertPlanner.pick(items, now, today, time, last).map { it.id }

    @Test fun picksItemsDueWithin24HoursSoonestFirst() =
        assertEquals(listOf("soon", "later"), pick(listOf(item("later", 20), item("far", 40), item("soon", 3), item("none", null))))

    @Test fun onlyOneAlertADay() =
        assertTrue(pick(listOf(item("soon", 3)), last = today).isEmpty())

    @Test fun quietAtNight() {
        assertTrue(pick(listOf(item("soon", 3)), time = LocalTime.of(22, 0)).isEmpty())
        assertTrue(pick(listOf(item("soon", 3)), time = LocalTime.of(6, 30)).isEmpty())
    }

    @Test fun neverTwiceOrForPastItems() =
        assertTrue(pick(listOf(item("done-before", 3, alerted = true), item("past", -1))).isEmpty())

    @Test fun justAddedItemWaitsUntilHalfway() {
        // Added 1 hour ago, due in 10 hours: alert window opens 5.5 hours before it's due.
        assertTrue(pick(listOf(item("fresh", 10, createdHoursAgo = 1))).isEmpty())
        // Added 8 hours ago, due in 4 hours: halfway point (6h before due) has passed.
        assertEquals(listOf("older"), pick(listOf(item("older", 4, createdHoursAgo = 8))))
    }
}
