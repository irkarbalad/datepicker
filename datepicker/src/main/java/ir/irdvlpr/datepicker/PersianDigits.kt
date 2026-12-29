package ir.irdvlpr.datepicker

/**
 * Utility for converting between Latin (ASCII), Persian and Arabic-Indic digits.
 */
object PersianDigits {
    private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val ARABIC_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    private val ENGLISH_DIGITS = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')

    /** Converts every ASCII digit in [input] to its Persian equivalent. */
    fun toPersian(input: String?): String {
        var result = input ?: return ""
        for (i in 0..9) {
            result = result.replace(ENGLISH_DIGITS[i], PERSIAN_DIGITS[i])
        }
        return result
    }

    /** Converts a number to a string of Persian digits. */
    fun toPersian(number: Long): String = toPersian(number.toString())

    /** Converts Persian and Arabic-Indic digits in [input] to ASCII digits. */
    fun toEnglish(input: String?): String {
        var result = input ?: return ""
        for (i in 0..9) {
            result = result.replace(PERSIAN_DIGITS[i], ENGLISH_DIGITS[i])
            result = result.replace(ARABIC_DIGITS[i], ENGLISH_DIGITS[i])
        }
        return result
    }

    /** Converts every digit to ASCII and keeps only `0-9` characters. */
    fun digitsOnly(input: String?): String {
        return toEnglish(input).filter { it in '0'..'9' }
    }
}
