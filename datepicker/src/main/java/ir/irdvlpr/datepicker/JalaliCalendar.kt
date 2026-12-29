package ir.irdvlpr.datepicker

import java.time.LocalDate
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale

/**
 * Pure Kotlin conversion and formatting utilities for the Solar Hijri (Jalali) calendar.
 *
 * The Gregorian <-> Jalali conversion uses the well-known jdf algorithm. Leap years are
 * detected by converting `Esfand 30` to Gregorian and back, so leap-year handling always
 * stays consistent with the conversion itself (for example 1403 is a leap year).
 */
object JalaliCalendar {

    val PERSIAN_MONTH_NAMES: List<String> = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    val PERSIAN_WEEK_DAYS: List<String> = listOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه"
    )

    val PERSIAN_WEEK_DAYS_SHORT: List<String> = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

    /** Today's date in the Jalali calendar using the device time zone. */
    fun now(): JalaliDate {
        val today = LocalDate.now()
        return gregorianToJalali(today.year, today.monthValue, today.dayOfMonth)
    }

    /** Converts epoch milliseconds to a Jalali date using the device time zone. */
    fun fromEpochMillis(timeMillis: Long): JalaliDate {
        val cal = Calendar.getInstance().apply { this.timeInMillis = timeMillis }
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    /** Converts a Jalali date to epoch milliseconds at the given local time. */
    fun jalaliToEpochMillis(jalali: JalaliDate, hour: Int = 9, minute: Int = 0): Long {
        val (gy, gm, gd) = jalaliToGregorian(jalali.year, jalali.month, jalali.day)
        val cal = GregorianCalendar(gy, gm - 1, gd, hour, minute, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /** Returns `true` when the given Jalali year has 30 days in Esfand (a leap year). */
    fun isLeapJalaliYear(year: Int): Boolean {
        val (gy, gm, gd) = jalaliToGregorian(year, 12, 30)
        val back = gregorianToJalali(gy, gm, gd)
        return back.year == year && back.month == 12 && back.day == 30
    }

    /** Number of days in a Jalali month: 31 for months 1-6, 30 for 7-11 and 29/30 for Esfand. */
    fun getDaysInJalaliMonth(year: Int, month: Int): Int {
        return when (month) {
            in 1..6 -> 31
            in 7..11 -> 30
            12 -> if (isLeapJalaliYear(year)) 30 else 29
            else -> 30
        }
    }

    /** Adds (or subtracts) a number of days. */
    fun addDays(date: JalaliDate, days: Int): JalaliDate {
        val local = date.toLocalDate().plusDays(days.toLong())
        return gregorianToJalali(local.year, local.monthValue, local.dayOfMonth)
    }

    /** Adds (or subtracts) months, clamping the day to the length of the target month. */
    fun addMonths(date: JalaliDate, months: Int): JalaliDate {
        val total = date.year * 12 + (date.month - 1) + months
        val newYear = Math.floorDiv(total, 12)
        val newMonth = Math.floorMod(total, 12) + 1
        val newDay = date.day.coerceAtMost(getDaysInJalaliMonth(newYear, newMonth))
        return JalaliDate(newYear, newMonth, newDay)
    }

    /** Number of days from [from] to [to] (positive when [to] is later). */
    fun daysBetween(from: JalaliDate, to: JalaliDate): Long {
        return to.toLocalDate().toEpochDay() - from.toLocalDate().toEpochDay()
    }

    /** Weekday index where Saturday = 0, Sunday = 1, ... and Friday = 6. */
    fun weekdayIndex(date: JalaliDate): Int {
        val dow = date.toLocalDate().dayOfWeek.value // Monday = 1 ... Sunday = 7
        return (dow + 1) % 7
    }

    /** Long Persian format with Persian digits: `۷ دی ۱۴۰۵`. */
    fun formatLong(date: JalaliDate): String {
        return "${PersianDigits.toPersian(date.day.toLong())} ${date.monthName} ${PersianDigits.toPersian(date.year.toLong())}"
    }

    /** Formats a stored date string (`1405/10/07`) as `۷ دی ۱۴۰۵`. */
    fun formatLong(dateStr: String): String {
        val date = JalaliDate.parse(dateStr) ?: return PersianDigits.toPersian(dateStr)
        return formatLong(date)
    }

    /** Formats a stored date string with Persian digits: `۱۴۰۵/۱۰/۰۷`. */
    fun formatShort(dateStr: String): String {
        return PersianDigits.toPersian(dateStr.replace('-', '/'))
    }

    /** Formats a 24h time with Persian digits: `09:05` -> `۰۹:۰۵`. */
    fun formatTime(hour: Int, minute: Int): String {
        return PersianDigits.toPersian(String.format(Locale.US, "%02d:%02d", hour, minute))
    }

    /** Relative Persian label such as `امروز`, `فردا`, `۳ روز دیگر` or `۲ روز گذشته`. */
    fun relativeDayLabel(target: JalaliDate, today: JalaliDate = now()): String {
        val diff = daysBetween(today, target)
        return when {
            diff == 0L -> "امروز"
            diff == 1L -> "فردا"
            diff == -1L -> "دیروز"
            diff > 1L -> "${PersianDigits.toPersian(diff)} روز دیگر"
            else -> "${PersianDigits.toPersian(-diff)} روز گذشته"
        }
    }

    /** Converts a Gregorian date to Jalali. */
    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val gDaysInMonth = intArrayOf(0, 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)

        val gYear = gy
        val gMonth = gm
        val gDay = gd

        val gy2 = if (gMonth > 2) gYear + 1 else gYear

        var days = 355666 + (365 * gYear) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400)

        for (i in 0 until gMonth) {
            days += gDaysInMonth[i]
        }
        days += gDay

        var jYear = -1595 + (33 * (days / 12053))
        days %= 12053

        jYear += 4 * (days / 1461)
        days %= 1461

        if (days > 365) {
            jYear += ((days - 1) / 365)
            days = (days - 1) % 365
        }

        val jMonth: Int
        val jDay: Int

        if (days < 186) {
            jMonth = 1 + (days / 31)
            jDay = 1 + (days % 31)
        } else {
            jMonth = 7 + ((days - 186) / 30)
            jDay = 1 + ((days - 186) % 30)
        }

        return JalaliDate(jYear, jMonth, jDay)
    }

    /** Converts a Jalali date to Gregorian and returns `[year, month, day]`. */
    fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): IntArray {
        val jYear = jy + 1595
        var days = -355668 + (365 * jYear) + ((jYear / 33) * 8) + (((jYear % 33) + 3) / 4) + jd

        if (jm < 7) {
            days += (jm - 1) * 31
        } else {
            days += ((jm - 7) * 30) + 186
        }

        var gYear = 400 * (days / 146097)
        days %= 146097

        if (days > 36524) {
            days--
            gYear += 100 * (days / 36524)
            days %= 36524
            if (days >= 365) days++
        }

        gYear += 4 * (days / 1461)
        days %= 1461

        if (days > 365) {
            gYear += ((days - 1) / 365)
            days = (days - 1) % 365
        }

        var gDay = days + 1

        val salA = intArrayOf(
            0, 31,
            if ((gYear % 4 == 0 && gYear % 100 != 0) || (gYear % 400 == 0)) 29 else 28,
            31, 30, 31, 30, 31, 31, 30, 31, 30, 31
        )

        var gMonth = 0
        while (gMonth < 13 && gDay > salA[gMonth]) {
            gDay -= salA[gMonth]
            gMonth++
        }

        return intArrayOf(gYear, gMonth, gDay)
    }
}
