package ir.irdvlpr.datepicker

import org.junit.Assert.assertEquals
import org.junit.Test

class PersianDigitsTest {

    @Test
    fun convertsBetweenPersianAndEnglishDigits() {
        assertEquals("1234567890", PersianDigits.toEnglish("۱۲۳۴۵۶۷۸۹۰"))
        assertEquals("1234567890", PersianDigits.toEnglish("١٢٣٤٥٦٧٨٩٠"))
        assertEquals("۱۲۳۴۵", PersianDigits.toPersian("12345"))
        assertEquals("۱۲۳", PersianDigits.toPersian(123L))
        assertEquals("1234", PersianDigits.digitsOnly("۱۲a۳۴"))
        assertEquals("", PersianDigits.toPersian(null))
        assertEquals("", PersianDigits.toEnglish(null))
        assertEquals("", PersianDigits.digitsOnly(null))
    }
}
