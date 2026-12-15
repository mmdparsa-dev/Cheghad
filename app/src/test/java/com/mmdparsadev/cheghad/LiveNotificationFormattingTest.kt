package com.mmdparsadev.cheghad

import com.mmdparsadev.cheghad.utils.formatCompactNotificationPrice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveNotificationFormattingTest {

    @Test
    fun formatCompactNotificationPrice_matchesUserExamplesInPersianAndEnglish() {
        assertEquals("۱۸.۴b", formatCompactNotificationPrice(18_450_000_000.0, "fa"))
        assertEquals("18.4b", formatCompactNotificationPrice(18_450_000_000.0, "en"))
        assertEquals("۱۵۸.۱", formatCompactNotificationPrice(158.1, "fa"))
        assertEquals("158.1", formatCompactNotificationPrice(158.1, "en"))
    }

    @Test
    fun formatCompactNotificationPrice_respectsSevenCharLimitAcrossAllMagnitudes() {
        val samples = listOf(
            0.0,
            0.00042,
            0.1581,
            3.14159,
            42.5,
            158.1,
            2_650.45,
            9_999.99,
            85_420.0,
            142_800.0,
            999_999.0,
            1_250_000.0,
            152_490_000.0,
            18_450_000_000.0,
            999_999_999_999.0,
            1_250_000_000_000.0,
            -18_450_000_000.0,
            -158.1
        )

        for (price in samples) {
            val fa = formatCompactNotificationPrice(price, "fa")
            val en = formatCompactNotificationPrice(price, "en")
            assertTrue("fa '$fa' exceeded 7 chars for $price", fa.length in 1..7)
            assertTrue("en '$en' exceeded 7 chars for $price", en.length in 1..7)
        }
    }

    @Test
    fun formatCompactNotificationPrice_handlesCompactSuffixesAndSmallFractions() {
        assertEquals("152.4m", formatCompactNotificationPrice(152_490_000.0, "en"))
        assertEquals("85.4k", formatCompactNotificationPrice(85_420.0, "en"))
        assertEquals("2650.4", formatCompactNotificationPrice(2_650.45, "en"))
        assertEquals("0.3452", formatCompactNotificationPrice(0.3452, "en"))
        assertEquals("0", formatCompactNotificationPrice(0.0, "en"))
        assertEquals("---", formatCompactNotificationPrice(Double.NaN, "en"))
    }
}
