package app.dadsidekick

import app.dadsidekick.parse.DueFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class DueFormatterTest {
    private val now = LocalDateTime.of(2026, 12, 1, 11, 0) // Tuesday

    @Test fun labels() {
        assertEquals("Today 3pm", DueFormatter.label(LocalDateTime.of(2026, 12, 1, 15, 0), true, now))
        assertEquals("Tomorrow", DueFormatter.label(LocalDateTime.of(2026, 12, 2, 18, 0), false, now))
        assertEquals("Thu 9:30am", DueFormatter.label(LocalDateTime.of(2026, 12, 3, 9, 30), true, now))
        assertEquals("Tue 15 Dec", DueFormatter.label(LocalDateTime.of(2026, 12, 15, 18, 0), false, now))
        assertEquals("Tue 5 Jan 2027", DueFormatter.label(LocalDateTime.of(2027, 1, 5, 18, 0), false, now))
        assertEquals("Today 12pm", DueFormatter.label(LocalDateTime.of(2026, 12, 1, 12, 0), true, now))
    }

    @Test fun overdue() {
        assertTrue(DueFormatter.isOverdue(LocalDateTime.of(2026, 12, 1, 10, 0), true, now))
        assertFalse(DueFormatter.isOverdue(LocalDateTime.of(2026, 12, 1, 10, 0), false, now))
        assertTrue(DueFormatter.isOverdue(LocalDateTime.of(2026, 11, 30, 18, 0), false, now))
    }
}
