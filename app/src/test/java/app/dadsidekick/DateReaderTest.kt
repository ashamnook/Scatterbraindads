package app.dadsidekick

import app.dadsidekick.parse.DateReader
import app.dadsidekick.parse.ParsedItem
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class DateReaderTest {

    // Tuesday 1 December 2026, 11:00
    private val now = LocalDateTime.of(2026, 12, 1, 11, 0)

    private fun parse(text: String) = DateReader.parse(text, now)
    private fun at(y: Int, m: Int, d: Int, h: Int, min: Int = 0) = LocalDateTime.of(y, m, d, h, min)
    private fun day(y: Int, m: Int, d: Int) = LocalDateTime.of(y, m, d, 18, 0)

    @Test fun weekdayAndTime() =
        assertEquals(ParsedItem("Physio", at(2026, 12, 3, 15), true), parse("physio Thursday 3pm"))

    @Test fun byFriday() =
        assertEquals(ParsedItem("Buy nappies", day(2026, 12, 4), false), parse("Buy nappies by Friday"))

    @Test fun tonight() =
        assertEquals(ParsedItem("Charge the car", day(2026, 12, 1), false), parse("charge the car tonight"))

    @Test fun spokenPmWithDotsAndTomorrow() =
        assertEquals(ParsedItem("Team call", at(2026, 12, 2, 14, 30), true), parse("Team call at 2:30 p.m. tomorrow"))

    @Test fun dayOfMonthNamedNextYear() =
        assertEquals(
            ParsedItem("Book the 12 week scan", day(2027, 1, 5), false),
            parse("Book the 12 week scan on the 5th of January"),
        )

    @Test fun bareAtSevenMeansEvening() =
        assertEquals(ParsedItem("Call mum", at(2026, 12, 1, 19), true), parse("call mum at 7"))

    @Test fun todaysWeekdayWithLaterTimeIsToday() =
        assertEquals(ParsedItem("Gym", at(2026, 12, 1, 18), true), parse("gym Tuesday 6pm"))

    @Test fun todaysWeekdayWithPastTimeIsNextWeek() =
        assertEquals(ParsedItem("Gym", at(2026, 12, 8, 9), true), parse("gym Tuesday 9am"))

    @Test fun nextThursdayIsNextWeek() =
        assertEquals(ParsedItem("Dentist", day(2026, 12, 10), false), parse("next Thursday dentist"))

    @Test fun noDate() =
        assertEquals(ParsedItem("Take the bins out", null, false), parse("take the bins out"))

    @Test fun inThreeDays() =
        assertEquals(ParsedItem("Renew parking permit", day(2026, 12, 4), false), parse("renew parking permit in 3 days"))

    @Test fun inTwoHours() =
        assertEquals(ParsedItem("Nappies", at(2026, 12, 1, 13), true), parse("nappies in two hours"))

    @Test fun ukNumericDate() =
        assertEquals(ParsedItem("Pay nursery deposit", day(2026, 12, 15), false), parse("pay nursery deposit 15/12"))

    @Test fun pastTimeTodayRollsToTomorrow() =
        assertEquals(ParsedItem("Pick up prescription", at(2026, 12, 2, 10), true), parse("pick up prescription at 10am"))

    @Test fun shortWeekdayWordsAreLeftAlone() =
        assertEquals(ParsedItem("Sun cream", null, false), parse("sun cream"))

    @Test fun byEightPm() =
        assertEquals(ParsedItem("Order formula", at(2026, 12, 1, 20), true), parse("Order formula by 8 p.m."))

    @Test fun ordinalOnly() =
        assertEquals(ParsedItem("Present", day(2026, 12, 23), false), parse("Present for the 23rd"))

    @Test fun weekdayEvening() =
        assertEquals(ParsedItem("Dinner", at(2026, 12, 6, 18), true), parse("dinner on Sunday evening"))

    @Test fun tomorrowMorning() =
        assertEquals(ParsedItem("Bottle steriliser", at(2026, 12, 2, 9), true), parse("bottle steriliser tomorrow morning"))

    @Test fun thisWeekend() =
        assertEquals(ParsedItem("Build the cot", day(2026, 12, 5), false), parse("build the cot this weekend"))

    @Test fun twentyFourHourClock() =
        assertEquals(ParsedItem("Health visitor", at(2026, 12, 1, 14, 15), true), parse("health visitor 14:15"))
}
