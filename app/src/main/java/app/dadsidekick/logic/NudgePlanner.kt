package app.dadsidekick.logic

import app.dadsidekick.data.Item
import app.dadsidekick.data.Urgency
import java.time.LocalTime

/**
 * Decides, on each check (about hourly), who gets reminded about what.
 *
 * For the doer (capped at [DAILY_CAP] nudges a day, never in quiet hours 9pm to 7am):
 *  - WHENEVER: no nudges; it waits for the Sunday rundown.
 *  - SOON: one nudge. With a due time it comes up to 24h before (halfway if added later than that);
 *    without one, at the next check at least 30 minutes after it was added.
 *  - URGENT: a nudge straight away, then one more in the 2 hours before the deadline.
 *  - The doer's own dated items: one reminder, timed like SOON.
 *
 * For the planner: when an URGENT item she sent passes its deadline undone, one prompt asking
 * whether to move it, take it herself or nudge again.
 */
object NudgePlanner {
    const val DAILY_CAP = 3
    private const val HOUR = 3_600_000L
    private const val MAX_LEAD = 24 * HOUR
    private const val FINAL_WINDOW = 2 * HOUR
    private const val UNDATED_DELAY = 30 * 60_000L
    val QUIET_START: LocalTime = LocalTime.of(21, 0)
    val QUIET_END: LocalTime = LocalTime.of(7, 0)

    data class Plan(val doerNudges: List<Item>, val plannerPrompts: List<Item>)

    fun isQuiet(t: LocalTime): Boolean = !t.isBefore(QUIET_START) || t.isBefore(QUIET_END)

    /** When a one-off reminder becomes due: 24h before, or halfway if the item was added later. */
    fun reminderFrom(item: Item): Long? {
        val due = item.dueAt ?: return null
        val lead = minOf(MAX_LEAD, (due - item.createdAt) / 2).coerceAtLeast(0)
        return due - lead
    }

    fun wantsNudge(item: Item, now: Long): Boolean {
        if (item.done) return false
        val due = item.dueAt
        if (due != null && due <= now) return false
        return when {
            !item.fromPlanner -> item.nudges == 0 && due != null && now >= reminderFrom(item)!!
            item.urgency == Urgency.WHENEVER || item.urgency == null -> false
            item.urgency == Urgency.SOON -> item.nudges == 0 &&
                if (due != null) now >= reminderFrom(item)!! else now >= item.createdAt + UNDATED_DELAY
            else -> when (item.nudges) { // URGENT
                0 -> true
                1 -> due != null && now >= due - FINAL_WINDOW && (item.lastNudgeAt ?: 0) < due - FINAL_WINDOW
                else -> false
            }
        }
    }

    fun plan(items: List<Item>, now: Long, timeNow: LocalTime, nudgesSentToday: Int): Plan {
        if (isQuiet(timeNow)) return Plan(emptyList(), emptyList())
        val urgencyRank = { it: Item -> when (it.urgency) { Urgency.URGENT -> 0; Urgency.SOON -> 1; else -> 2 } }
        val room = (DAILY_CAP - nudgesSentToday).coerceAtLeast(0)
        val nudges = items.filter { wantsNudge(it, now) }
            .sortedWith(compareBy<Item> { urgencyRank(it) }.thenBy { it.dueAt ?: Long.MAX_VALUE })
            .take(room)
        val prompts = items.filter {
            it.fromPlanner && !it.done && !it.missedPrompted && it.urgency == Urgency.URGENT &&
                it.dueAt != null && it.dueAt <= now
        }
        return Plan(nudges, prompts)
    }
}
