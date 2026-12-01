package app.dadsidekick.parse

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

/**
 * What we pulled out of one spoken note.
 * [due] is null when no date or time was spoken. [hasTime] is false when only a day was given
 * ("by Friday"); in that case [due] uses [DateReader.DATE_ONLY_TIME] so it still sorts and alerts sensibly.
 */
data class ParsedItem(val title: String, val due: LocalDateTime?, val hasTime: Boolean)

/**
 * A deliberately simple, rule-based reader for UK-English phrases like
 * "physio Thursday 3pm", "buy nappies by Friday", "call mum at 7", "scan on the 5th of January".
 * Anything it doesn't understand stays in the title, and the user can fix it by tapping the item.
 */
object DateReader {

    /** Internal time used for items with a date but no time. */
    val DATE_ONLY_TIME: LocalTime = LocalTime.of(18, 0)

    private val NUMBER_WORDS = mapOf(
        "a" to 1, "an" to 1, "one" to 1, "two" to 2, "three" to 3, "four" to 4, "five" to 5,
        "six" to 6, "seven" to 7, "eight" to 8, "nine" to 9, "ten" to 10, "eleven" to 11, "twelve" to 12,
    )

    private val MONTHS = mapOf(
        "january" to 1, "jan" to 1, "february" to 2, "feb" to 2, "march" to 3, "mar" to 3,
        "april" to 4, "apr" to 4, "may" to 5, "june" to 6, "jun" to 6, "july" to 7, "jul" to 7,
        "august" to 8, "aug" to 8, "september" to 9, "sept" to 9, "sep" to 9,
        "october" to 10, "oct" to 10, "november" to 11, "nov" to 11, "december" to 12, "dec" to 12,
    )

    // Short forms like "sun", "sat", "wed" are left out on purpose: "sun cream", "sat down".
    private val WEEKDAYS = mapOf(
        "monday" to DayOfWeek.MONDAY,
        "tuesday" to DayOfWeek.TUESDAY, "tues" to DayOfWeek.TUESDAY,
        "wednesday" to DayOfWeek.WEDNESDAY, "weds" to DayOfWeek.WEDNESDAY,
        "thursday" to DayOfWeek.THURSDAY, "thurs" to DayOfWeek.THURSDAY,
        "friday" to DayOfWeek.FRIDAY,
        "saturday" to DayOfWeek.SATURDAY,
        "sunday" to DayOfWeek.SUNDAY,
    )

    private fun alt(words: Collection<String>) = words.sortedByDescending { it.length }.joinToString("|")

    /** Little words that belong to the date, so "buy nappies by Friday" leaves "buy nappies". */
    private const val LEAD = """(?:(?:on|by|before|until|till|due|this|for|at|from|the)\s+)*"""
    private const val TIME_LEAD = """(?:(?:at|by|before|from|until|till)\s+)?"""
    private const val HOUR = """(\d{1,2}|one|two|three|four|five|six|seven|eight|nine|ten|eleven|twelve)"""

    private val MONTH_ALT = alt(MONTHS.keys)
    private val WEEKDAY_ALT = alt(WEEKDAYS.keys)
    private val IC = setOf(RegexOption.IGNORE_CASE)

    private val inRelative = Regex(
        """\b(?:in|within)\s+(\d{1,3}|a|an|one|two|three|four|five|six|seven|eight|nine|ten|eleven|twelve)\s+(minutes?|mins?|hours?|hrs?|days?|weeks?)\b""",
        IC,
    )
    private val dayMonth = Regex("""\b$LEAD(\d{1,2})(?:st|nd|rd|th)?(?:\s+of)?\s+($MONTH_ALT)\b""", IC)
    private val monthDay = Regex("""\b$LEAD($MONTH_ALT)\s+(?:the\s+)?(\d{1,2})(?:st|nd|rd|th)?\b""", IC)
    private val numeric = Regex("""\b$LEAD(\d{1,2})/(\d{1,2})(?:/(\d{4}|\d{2}))?\b""", IC)
    private val ordinal = Regex("""\b$LEAD(\d{1,2})(?:st|nd|rd|th)\b""", IC)
    private val weekPhrase = Regex("""\b$LEAD(next\s+weekend|next\s+week|weekend|end\s+of\s+(?:the\s+)?week)\b""", IC)
    private val relativeDay = Regex("""\b$LEAD(day\s+after\s+tomorrow|tomorrow|tmrw|today|tonight)\b""", IC)
    private val weekday = Regex("""\b$LEAD(next\s+)?($WEEKDAY_ALT)\b""", IC)

    private val clockAmPm = Regex("""\b$TIME_LEAD(\d{1,2})(?:[:.](\d{2}))?\s*(a\.m\.|p\.m\.|a\.m|p\.m|am|pm)(?![a-z])""", IC)
    private val clock24 = Regex("""\b$TIME_LEAD([01]?\d|2[0-3]):([0-5]\d)\b""", IC)
    private val namedTime = Regex("""\b$TIME_LEAD(noon|midday|midnight)\b""", IC)
    private val oClock = Regex("""\b$TIME_LEAD$HOUR\s+o'?\s?clock\b""", IC)
    private val bareAt = Regex("""\b(?:at|by|before)\s+$HOUR\b(?!\s*[:./]\d)""", IC)
    private val partOfDay = Regex("""\b(?:in\s+the\s+|this\s+)?(morning|afternoon|evening)\b""", IC)

    private class Work(text: String) {
        private val chars = StringBuilder(text)

        /** Finds [regex]; if [read] accepts the match, blanks it out of the title and returns the value. */
        fun <T : Any> take(regex: Regex, read: (List<String>) -> T?): T? {
            val snapshot = chars.toString()
            val match = regex.find(snapshot) ?: return null
            val value = read(match.groupValues) ?: return null
            for (i in match.range) chars.setCharAt(i, ' ')
            return value
        }

        override fun toString() = chars.toString()
    }

    private data class WeekdaySpec(val day: DayOfWeek, val isNext: Boolean)

    fun parse(input: String, now: LocalDateTime): ParsedItem {
        val work = Work(input)
        val today = now.toLocalDate()

        // "in 2 hours" gives an exact moment; "in 3 days" gives a day.
        var exact: LocalDateTime? = null
        var date: LocalDate? = null
        work.take(inRelative) { g ->
            val n = toNumber(g[1])?.toLong() ?: return@take null
            val unit = g[2].lowercase()
            when {
                unit.startsWith("m") -> exact = now.plusMinutes(n)
                unit.startsWith("h") -> exact = now.plusHours(n)
                unit.startsWith("d") -> date = today.plusDays(n)
                else -> date = today.plusWeeks(n)
            }
            Unit
        }
        exact?.let { return ParsedItem(cleanTitle(work.toString(), input), it, true) }

        date = date
            ?: work.take(dayMonth) { g -> futureDate(today, g[1].toInt(), MONTHS.getValue(g[2].lowercase()), null) }
            ?: work.take(monthDay) { g -> futureDate(today, g[2].toInt(), MONTHS.getValue(g[1].lowercase()), null) }
            ?: work.take(numeric) { g -> futureDate(today, g[1].toInt(), g[2].toInt(), g[3].toIntOrNull()) }
            ?: work.take(ordinal) { g -> dayOfMonth(today, g[1].toInt()) }
            ?: work.take(weekPhrase) { g -> weekPhraseDate(today, g[1].lowercase().replace(Regex("""\s+"""), " ")) }
            ?: work.take(relativeDay) { g -> relativeDayDate(today, g[1].lowercase().replace(Regex("""\s+"""), " ")) }

        val weekdaySpec = if (date == null) {
            work.take(weekday) { g -> WeekdaySpec(WEEKDAYS.getValue(g[2].lowercase()), g[1].isNotBlank()) }
        } else null

        val time: LocalTime? =
            work.take(clockAmPm) { g -> amPm(g[1].toInt(), g[2].toIntOrNull() ?: 0, g[3]) }
                ?: work.take(clock24) { g -> LocalTime.of(g[1].toInt(), g[2].toInt()) }
                ?: work.take(namedTime) { g -> if (g[1].equals("midnight", true)) LocalTime.of(23, 59) else LocalTime.NOON }
                ?: work.take(oClock) { g -> guessHour(g[1]) }
                ?: work.take(bareAt) { g -> guessHour(g[1]) }
                ?: work.take(partOfDay) { g ->
                    when (g[1].lowercase()) {
                        "morning" -> LocalTime.of(9, 0)
                        "afternoon" -> LocalTime.of(14, 0)
                        else -> LocalTime.of(18, 0)
                    }
                }

        if (date == null && weekdaySpec != null) {
            date = resolveWeekday(today, now.toLocalTime(), weekdaySpec, time)
        }

        val title = cleanTitle(work.toString(), input)
        val d = date
        return when {
            d != null && time != null -> ParsedItem(title, d.atTime(time), true)
            d != null -> ParsedItem(title, d.atTime(DATE_ONLY_TIME), false)
            time != null -> {
                val t = today.atTime(time)
                ParsedItem(title, if (t.isAfter(now)) t else t.plusDays(1), true)
            }
            else -> ParsedItem(title, null, false)
        }
    }

    private fun toNumber(word: String): Int? = word.toIntOrNull() ?: NUMBER_WORDS[word.lowercase()]

    private fun amPm(hour: Int, minute: Int, suffix: String): LocalTime? {
        if (hour !in 1..12 || minute !in 0..59) return null
        val pm = suffix.lowercase().startsWith("p")
        return LocalTime.of(hour % 12 + if (pm) 12 else 0, minute)
    }

    /** "at 7" with no am/pm: 1–7 is evening-ish, 8–11 morning, 12 noon, 13–23 as said. */
    private fun guessHour(word: String): LocalTime? {
        val n = toNumber(word) ?: return null
        return when (n) {
            in 1..7 -> LocalTime.of(n + 12, 0)
            in 8..11 -> LocalTime.of(n, 0)
            12 -> LocalTime.NOON
            in 13..23 -> LocalTime.of(n, 0)
            else -> null
        }
    }

    private fun futureDate(today: LocalDate, day: Int, month: Int, year: Int?): LocalDate? = runCatching {
        if (year != null) {
            LocalDate.of(if (year < 100) 2000 + year else year, month, day)
        } else {
            val d = LocalDate.of(today.year, month, day)
            if (d.isBefore(today)) d.plusYears(1) else d
        }
    }.getOrNull()

    private fun dayOfMonth(today: LocalDate, day: Int): LocalDate? {
        if (day !in 1..31) return null
        val thisMonth = runCatching { today.withDayOfMonth(day) }.getOrNull()
        if (thisMonth != null && !thisMonth.isBefore(today)) return thisMonth
        return runCatching { today.plusMonths(1).withDayOfMonth(day) }.getOrNull()
    }

    private fun weekPhraseDate(today: LocalDate, phrase: String): LocalDate = when {
        phrase == "next weekend" -> today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY)).plusWeeks(1)
        phrase == "next week" -> today.with(TemporalAdjusters.next(DayOfWeek.MONDAY))
        phrase.startsWith("end") -> today.with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY))
        today.dayOfWeek == DayOfWeek.SUNDAY -> today
        else -> today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))
    }

    private fun relativeDayDate(today: LocalDate, phrase: String): LocalDate = when (phrase) {
        "day after tomorrow" -> today.plusDays(2)
        "tomorrow", "tmrw" -> today.plusDays(1)
        else -> today // today, tonight
    }

    /**
     * "Thursday" means the coming Thursday. If today is Thursday, it means today only when a
     * later time was also spoken. "next Thursday" means the Thursday of next week (UK usage).
     */
    private fun resolveWeekday(today: LocalDate, nowTime: LocalTime, spec: WeekdaySpec, time: LocalTime?): LocalDate {
        val ahead = (spec.day.value - today.dayOfWeek.value + 7) % 7
        var d = when {
            ahead > 0 -> today.plusDays(ahead.toLong())
            time != null && time.isAfter(nowTime) -> today
            else -> today.plusDays(7)
        }
        if (spec.isNext) {
            val endOfThisWeek = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
            if (!d.isAfter(endOfThisWeek)) d = d.plusDays(7)
        }
        return d
    }

    private val trailingAnd = Regex("""(?:\s+and)+$""", IC)

    private fun cleanTitle(masked: String, original: String): String {
        var t = masked.replace(Regex("""\s+"""), " ").trim()
        t = t.replace(Regex("""\s+([,.;:!?])"""), "$1")
        t = t.trim(' ', ',', '.', ';', ':', '-')
        t = t.replace(trailingAnd, "").trim(' ', ',', '.', ';', ':', '-')
        if (t.isBlank()) t = original.trim()
        return t.replaceFirstChar { it.uppercase() }
    }
}
