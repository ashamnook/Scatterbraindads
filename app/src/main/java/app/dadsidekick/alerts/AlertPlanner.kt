package app.dadsidekick.alerts

import app.dadsidekick.data.Item
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime

/**
 * Decides whether to send today's single deadline alert, and what goes in it.
 *
 * Rules (from the PRD: "at most one a day, only for real deadlines, in time to act"):
 *  - Nothing if an alert has already gone out today, or it's quiet hours (9pm to 7am).
 *  - An item becomes alert-worthy 24 hours before it's due. If it was added less than
 *    48 hours before it's due, the warning comes halfway between adding it and the deadline,
 *    so you aren't pinged about something you said a minute ago.
 *  - Never alert twice for the same item, or for anything already past.
 */
object AlertPlanner {
    val MAX_LEAD: Duration = Duration.ofHours(24)
    val QUIET_START: LocalTime = LocalTime.of(21, 0)
    val QUIET_END: LocalTime = LocalTime.of(7, 0)

    fun isQuiet(t: LocalTime): Boolean = !t.isBefore(QUIET_START) || t.isBefore(QUIET_END)

    fun alertFrom(item: Item): Long? {
        val due = item.dueAt ?: return null
        val lead = minOf(MAX_LEAD.toMillis(), (due - item.createdAt) / 2)
        return due - lead.coerceAtLeast(0)
    }

    fun pick(
        open: List<Item>,
        nowMillis: Long,
        today: LocalDate,
        timeNow: LocalTime,
        lastAlertDay: LocalDate?,
    ): List<Item> {
        if (lastAlertDay == today || isQuiet(timeNow)) return emptyList()
        return open
            .filter { item ->
                val due = item.dueAt
                val from = alertFrom(item)
                !item.done && item.alertedAt == null && due != null && from != null &&
                    due > nowMillis && nowMillis >= from
            }
            .sortedBy { it.dueAt }
    }
}
