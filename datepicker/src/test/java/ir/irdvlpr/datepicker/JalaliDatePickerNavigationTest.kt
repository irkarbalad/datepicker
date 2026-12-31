package ir.irdvlpr.datepicker

import org.junit.Assert.assertEquals
import org.junit.Test

class JalaliDatePickerNavigationTest {

    @Test
    fun yearPageStartsAtTwentyYearBucketsFromBaseYear() {
        assertEquals(1250, yearPageFor(1250))
        assertEquals(1250, yearPageFor(1269))
        assertEquals(1270, yearPageFor(1270))
        assertEquals(1390, yearPageFor(1390))
        assertEquals(1390, yearPageFor(1405))
        assertEquals(1390, yearPageFor(1409))
        assertEquals(1410, yearPageFor(1410))
        // Years before the supported base are clamped to the first page.
        assertEquals(1250, yearPageFor(1200))
    }
}
