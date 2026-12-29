package ir.irdvlpr.datepicker

import java.time.LocalDate
import java.util.Locale

/**
 * A date in the Solar Hijri (Jalali / Persian) calendar.
 *
 * @property year Solar Hijri year, e.g. `1405`.
 * @property month Month of year, `1` (Farvardin) to `12` (Esfand).
 * @property day Day of month, `1` to `31` depending on the month and leap years.
 */
data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<JalaliDate> {

    /** Persian name of the month, e.g. `فروردین`. */
    val monthName: String
        get() = JalaliCalendar.PERSIAN_MONTH_NAMES.getOrElse(month - 1) { "" }

    /** Whether this date exists in the Jalali calendar (respects leap years). */
    fun isValid(): Boolean {
        if (year < 1 || month !in 1..12) return false
        return day in 1..JalaliCalendar.getDaysInJalaliMonth(year, month)
    }

    override fun compareTo(other: JalaliDate): Int {
        if (this.year != other.year) return this.year.compareTo(other.year)
        if (this.month != other.month) return this.month.compareTo(other.month)
        return this.day.compareTo(other.day)
    }

    /**
     * Machine readable representation used for persistence.
     *
     * @param includeMonthName when `true` returns e.g. `7 دی 1405`, otherwise `1405/10/07`.
     */
    fun format(includeMonthName: Boolean = false): String {
        return if (includeMonthName) {
            "$day $monthName $year"
        } else {
            String.format(Locale.US, "%04d/%02d/%02d", year, month, day)
        }
    }

    /** Persian friendly format with Persian digits: `۷ دی ۱۴۰۵`. */
    fun formatPersian(): String = JalaliCalendar.formatLong(this)

    /** Persian short format with Persian digits: `۱۴۰۵/۱۰/۰۷`. */
    fun formatShortPersian(): String = PersianDigits.toPersian(format())

    /** Converts the date to epoch milliseconds at the given local time (default 09:00). */
    fun toEpochMillis(hour: Int = 9, minute: Int = 0): Long {
        return JalaliCalendar.jalaliToEpochMillis(this, hour, minute)
    }

    /** Converts the date to a [LocalDate] in the Gregorian calendar. */
    fun toLocalDate(): LocalDate {
        val (gy, gm, gd) = JalaliCalendar.jalaliToGregorian(year, month, day)
        return LocalDate.of(gy, gm, gd)
    }

    companion object {
        /**
         * Parses dates such as `1405/10/07`, `1405-10-7` or `۱۴۰۵/۱۰/۰۷`.
         * Returns `null` when the input is blank, malformed or not a real Jalali date.
         */
        fun parse(dateStr: String?): JalaliDate? {
            if (dateStr.isNullOrBlank()) return null
            return try {
                val normalized = PersianDigits.toEnglish(dateStr.trim())
                    .replace('-', '/')
                    .replace('.', '/')
                val parts = normalized.split('/')
                if (parts.size == 3) {
                    val y = parts[0].toInt()
                    val m = parts[1].toInt()
                    val d = parts[2].toInt()
                    val date = JalaliDate(y, m, d)
                    if (date.isValid()) date else null
                } else null
            } catch (_: Exception) {
                null
            }
        }
    }
}
