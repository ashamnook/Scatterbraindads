package app.dadsidekick.parse

import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Short, plain due labels: "Today 3pm", "Tomorrow", "Thu 9:30am", "Mon 15 Dec". */
object DueFormatter {
    private val weekday = DateTimeFormatter.ofPattern("EEE", Locale.UK)
    private val dayMonth = DateTimeFormatter.ofPattern("EEE d MMM", Locale.UK)
    private val dayMonthYear = DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.UK)

    fun label(due: LocalDateTime, hasTime: Boolean, now: LocalDateTime): String {
        val today = now.toLocalDate()
        val d = due.toLocalDate()
        val dayPart = when {
            d == today -> "Today"
            d == today.plusDays(1) -> "Tomorrow"
            d == today.minusDays(1) -> "Yesterday"
            d.isAfter(today) && d.isBefore(today.plusDays(7)) -> d.format(weekday)
            d.year == today.year -> d.format(dayMonth)
            else -> d.format(dayMonthYear)
        }
        return if (hasTime) "$dayPart ${time(due.toLocalTime())}" else dayPart
    }

    fun time(t: LocalTime): String {
        val hour = if (t.hour % 12 == 0) 12 else t.hour % 12
        val minutes = if (t.minute == 0) "" else ":%02d".format(t.minute)
        return "$hour$minutes${if (t.hour < 12) "am" else "pm"}"
    }

    /** Timed items are overdue once the time passes; day-only items once the day is over. */
    fun isOverdue(due: LocalDateTime, hasTime: Boolean, now: LocalDateTime): Boolean =
        if (hasTime) due.isBefore(now) else due.toLocalDate().isBefore(now.toLocalDate())
}
