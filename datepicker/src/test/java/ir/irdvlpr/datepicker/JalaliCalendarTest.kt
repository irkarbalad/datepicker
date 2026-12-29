package ir.irdvlpr.datepicker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JalaliCalendarTest {

    @Test
    fun leapYearsAreDetectedByRoundTrip() {
        assertTrue(JalaliCalendar.isLeapJalaliYear(1403))
        assertFalse(JalaliCalendar.isLeapJalaliYear(1404))
        assertTrue(JalaliCalendar.isLeapJalaliYear(1408))
        assertEquals(30, JalaliCalendar.getDaysInJalaliMonth(1403, 12))
        assertEquals(29, JalaliCalendar.getDaysInJalaliMonth(1404, 12))
        assertEquals(31, JalaliCalendar.getDaysInJalaliMonth(1405, 1))
        assertEquals(30, JalaliCalendar.getDaysInJalaliMonth(1405, 7))
    }

    @Test
    fun roundTripKnownDates() {
        val date = JalaliCalendar.gregorianToJalali(2026, 12, 28)
        assertEquals(JalaliDate(1405, 10, 7), date)

        val (gy, gm, gd) = JalaliCalendar.jalaliToGregorian(1405, 10, 7)
        assertEquals(2026, gy)
        assertEquals(12, gm)
        assertEquals(28, gd)

        // 1403/12/30 exists (leap year) and maps to 2025-03-20.
        val (ly, lm, ld) = JalaliCalendar.jalaliToGregorian(1403, 12, 30)
        assertEquals(2025, ly)
        assertEquals(3, lm)
        assertEquals(20, ld)
        assertEquals(JalaliDate(1403, 12, 30), JalaliCalendar.gregorianToJalali(2025, 3, 20))

        // Nowruz 1404: 2025-03-21.
        assertEquals(JalaliDate(1404, 1, 1), JalaliCalendar.gregorianToJalali(2025, 3, 21))
        // Nowruz 1405: 2026-03-21.
        assertEquals(JalaliDate(1405, 1, 1), JalaliCalendar.gregorianToJalali(2026, 3, 21))
    }

    @Test
    fun weekdayIndexIsSaturdayBased() {
        // 2026-12-28 is a Monday -> index 2.
        assertEquals(2, JalaliCalendar.weekdayIndex(JalaliDate(1405, 10, 7)))
        // 2026-12-26 is a Saturday -> index 0.
        assertEquals(0, JalaliCalendar.weekdayIndex(JalaliDate(1405, 10, 5)))
        // 2026-12-25 is a Friday -> index 6.
        assertEquals(6, JalaliCalendar.weekdayIndex(JalaliDate(1405, 10, 4)))
    }

    @Test
    fun addDaysAndAddMonths() {
        assertEquals(JalaliDate(1405, 10, 8), JalaliCalendar.addDays(JalaliDate(1405, 10, 7), 1))
        assertEquals(JalaliDate(1406, 1, 1), JalaliCalendar.addDays(JalaliDate(1405, 12, 29), 1))

        // Month-end clamping: 1405/06/31 + 1 month -> 1405/07/30.
        assertEquals(JalaliDate(1405, 7, 30), JalaliCalendar.addMonths(JalaliDate(1405, 6, 31), 1))
        // Year rollover for 12 months.
        assertEquals(JalaliDate(1406, 10, 7), JalaliCalendar.addMonths(JalaliDate(1405, 10, 7), 12))
        // Negative months roll back across the year boundary.
        assertEquals(JalaliDate(1404, 12, 7), JalaliCalendar.addMonths(JalaliDate(1405, 1, 7), -1))
    }

    @Test
    fun parseHandlesPersianDigitsAndSeparators() {
        assertEquals(JalaliDate(1405, 10, 7), JalaliDate.parse("۱۴۰۵/۱۰/۰۷"))
        assertEquals(JalaliDate(1405, 10, 7), JalaliDate.parse("1405-10-7"))
        assertEquals(JalaliDate(1405, 10, 7), JalaliDate.parse("1405.10.07"))
        assertEquals("1405/10/07", JalaliDate(1405, 10, 7).format())
        assertEquals("۷ دی ۱۴۰۵", JalaliCalendar.formatLong(JalaliDate(1405, 10, 7)))
        assertEquals("۷ دی ۱۴۰۵", JalaliDate(1405, 10, 7).formatPersian())
        assertEquals("۱۴۰۵/۱۰/۰۷", JalaliDate(1405, 10, 7).formatShortPersian())
    }

    @Test
    fun parseRejectsInvalidDates() {
        assertNull(JalaliDate.parse(""))
        assertNull(JalaliDate.parse("   "))
        assertNull(JalaliDate.parse(null))
        assertNull(JalaliDate.parse("1405/13/01"))
        assertNull(JalaliDate.parse("1405/00/10"))
        assertNull(JalaliDate.parse("1405/07/31")) // Mehr has 30 days
        assertNull(JalaliDate.parse("1405/12/30")) // 1405 is not a leap year
        assertNull(JalaliDate.parse("not a date"))
        assertFalse(JalaliDate(1405, 12, 30).isValid())
        assertTrue(JalaliDate(1403, 12, 30).isValid())
        assertTrue(JalaliDate(1405, 6, 31).isValid())
    }

    @Test
    fun relativeDayLabels() {
        val today = JalaliDate(1405, 10, 7)
        assertEquals("امروز", JalaliCalendar.relativeDayLabel(today, today))
        assertEquals("فردا", JalaliCalendar.relativeDayLabel(JalaliCalendar.addDays(today, 1), today))
        assertEquals("دیروز", JalaliCalendar.relativeDayLabel(JalaliCalendar.addDays(today, -1), today))
        assertEquals("۳ روز دیگر", JalaliCalendar.relativeDayLabel(JalaliCalendar.addDays(today, 3), today))
        assertEquals("۲ روز گذشته", JalaliCalendar.relativeDayLabel(JalaliCalendar.addDays(today, -2), today))
    }

    @Test
    fun daysBetweenAndFormatTime() {
        val from = JalaliDate(1405, 10, 7)
        assertEquals(10L, JalaliCalendar.daysBetween(from, JalaliCalendar.addDays(from, 10)))
        assertEquals(-10L, JalaliCalendar.daysBetween(JalaliCalendar.addDays(from, 10), from))
        assertEquals("۰۹:۰۵", JalaliCalendar.formatTime(9, 5))
        assertEquals("۲۳:۵۹", JalaliCalendar.formatTime(23, 59))
    }

    @Test
    fun epochMillisRoundTrip() {
        val date = JalaliDate(1405, 10, 7)
        val millis = date.toEpochMillis(hour = 12, minute = 30)
        assertEquals(date, JalaliCalendar.fromEpochMillis(millis))
    }
}
