package com.mmdparsadev.cheghad

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.mmdparsadev.cheghad.ui.calculator.formatCalculatorAssetAmount
import com.mmdparsadev.cheghad.ui.calculator.formatCalculatorToman
import com.mmdparsadev.cheghad.utils.formatAppLastUpdated
import com.mmdparsadev.cheghad.utils.formatPrice
import com.mmdparsadev.cheghad.utils.formatPriceInput
import com.mmdparsadev.cheghad.utils.formatPriceTextFieldValue
import com.mmdparsadev.cheghad.utils.formatTargetPrice
import com.mmdparsadev.cheghad.utils.gregorianToJalali
import com.mmdparsadev.cheghad.utils.parseTargetPrice
import com.mmdparsadev.cheghad.utils.toLocalizedDigits
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PriceFormattingTest {

    @Test
    fun testFormatTargetPriceWithCommasAndDigitSystems() {
        assertEquals("1,234,567", formatTargetPrice(1234567.0, "en"))
        assertEquals("۱,۲۳۴,۵۶۷", formatTargetPrice(1234567.0, "fa"))
        assertEquals("١,٢٣٤,٥٦٧", formatTargetPrice(1234567.0, "ar"))

        assertEquals("1,234.5", formatTargetPrice(1234.5, "en"))
        assertEquals("۱,۲۳۴.۵", formatTargetPrice(1234.5, "fa"))
        assertEquals("١,٢٣٤.٥", formatTargetPrice(1234.5, "ar"))

        assertEquals("", formatTargetPrice(0.0, "fa"))
    }

    @Test
    fun testFormatPriceInput() {
        assertEquals("1,000,000", formatPriceInput("1000000", "en"))
        assertEquals("۱,۰۰۰,۰۰۰", formatPriceInput("1000000", "fa"))
        assertEquals("١,٠٠٠,٠٠٠", formatPriceInput("1000000", "ar"))

        assertEquals("۱,۰۰۰,۰۰۰", formatPriceInput("۱۰۰۰۰۰۰", "fa"))
        assertEquals("١,٠٠٠,٠٠٠", formatPriceInput("١٠٠٠٠٠٠", "ar"))

        assertEquals("1,234.5", formatPriceInput("1234.5", "en"))
        assertEquals("۱,۲۳۴.۵", formatPriceInput("1234.5", "fa"))
        assertEquals("۱,۲۳۴.", formatPriceInput("1234.", "fa"))

        assertEquals("", formatPriceInput("", "fa"))
    }

    @Test
    fun testParseTargetPrice() {
        assertEquals(1234567.0, parseTargetPrice("1,234,567")!!, 0.001)
        assertEquals(1234567.0, parseTargetPrice("۱,۲۳۴,۵۶۷")!!, 0.001)
        assertEquals(1234567.0, parseTargetPrice("١,٢٣٤,٥٦٧")!!, 0.001)

        assertEquals(1234.5, parseTargetPrice("1,234.5")!!, 0.001)
        assertEquals(1234.5, parseTargetPrice("۱,۲۳۴.۵")!!, 0.001)
        assertEquals(1234.5, parseTargetPrice("١,٢٣٤.٥")!!, 0.001)

        assertNull(parseTargetPrice(""))
        assertNull(parseTargetPrice("abc"))
    }

    @Test
    fun testFormatPriceTextFieldValueTypingAndCursor() {
        val oldVal = TextFieldValue("۱,۲۳۴", TextRange(5))
        val newVal = TextFieldValue("۱,۲۳۴۵", TextRange(6))
        val formatted = formatPriceTextFieldValue(oldVal, newVal, "fa")

        assertEquals("۱۲,۳۴۵", formatted.text)
        assertEquals(6, formatted.selection.end)
    }

    @Test
    fun testFormatPriceTextFieldValueBackspaceComma() {
        // When cursor is after comma "12,|345" (index 3) and user deletes comma
        val oldVal = TextFieldValue("12,345", TextRange(3))
        val newVal = TextFieldValue("12345", TextRange(2))
        val formatted = formatPriceTextFieldValue(oldVal, newVal, "en")

        // Preceding digit '2' should be removed as well, resulting in "1,345"
        assertEquals("1,345", formatted.text)
    }

    @Test
    fun testCalculatorOverflowDisplaysOverflow() {
        assertEquals("Overflow", formatPrice(Double.POSITIVE_INFINITY, "fa"))
        assertEquals("Overflow", formatPrice(Double.NEGATIVE_INFINITY, "en"))
        assertEquals("Overflow", formatPrice(Double.NaN, "en"))
        assertEquals("Overflow", formatCalculatorToman(Double.POSITIVE_INFINITY, "en", "Toman"))
        assertEquals("Overflow", formatCalculatorAssetAmount(Double.POSITIVE_INFINITY, "USD", "fa"))
        assertEquals(
            "Overflow",
            formatCalculatorAssetAmount(0.0, "USD", "en", inputOverflow = true)
        )
        assertEquals("100,000 Toman", formatCalculatorToman(100_000.0, "en", "Toman"))
        assertEquals("1.5000 USD", formatCalculatorAssetAmount(1.5, "USD", "en"))
    }

    @Test
    fun gregorianToJalali_matchesOfficialIranianLeapYearBoundaries() {
        assertEquals(Triple(1403, 12, 30), gregorianToJalali(2025, 3, 20))
        assertEquals(Triple(1404, 1, 1), gregorianToJalali(2025, 3, 21))
        assertEquals(Triple(1404, 12, 29), gregorianToJalali(2026, 3, 20))
        assertEquals(Triple(1405, 1, 1), gregorianToJalali(2026, 3, 21))
        assertEquals(Triple(1405, 9, 24), gregorianToJalali(2026, 12, 15))
    }

    @Test
    fun toLocalizedDigits_normalizesPersianAndArabicDigitsAcrossAllTargets() {
        assertEquals("14:05:10", "۱۴:۰۵:۱۰".toLocalizedDigits("en"))
        assertEquals("14:05:10", "١٤:٠٥:١٠".toLocalizedDigits("en"))
        assertEquals("١٤:٠٥:١٠", "۱۴:۰۵:۱۰".toLocalizedDigits("ar"))
        assertEquals("۱۴:۰۵:۱۰", "14:05:10".toLocalizedDigits("fa"))
        assertEquals("+2.50%", "+۲.۵۰٪".toLocalizedDigits("en"))
        assertEquals("+٢.٥٠%", "+2.50%".toLocalizedDigits("ar"))
    }

    @Test
    fun formatAppLastUpdated_respectsDigitSystemAndTimestamp() {
        val prevTz = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tehran"))
            val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran"), Locale.US).apply {
                set(2026, Calendar.DECEMBER, 15, 13, 28, 9)
                set(Calendar.MILLISECOND, 0)
            }
            val ts = cal.timeInMillis

            val enJalali = formatAppLastUpdated(ts, "jalali", "en", Locale.US)
            assertEquals("24 Azar 1405 • 13:28:09", enJalali)
            assertFalse(enJalali.any { it in '\u06F0'..'\u06F9' })

            val arJalali = formatAppLastUpdated(ts, "jalali", "ar", Locale.forLanguageTag("ar"))
            assertTrue(arJalali.contains("٢٤"))
            assertTrue(arJalali.contains("١٤٠٥"))
            assertFalse(arJalali.any { it in '\u06F0'..'\u06F9' })

            val faJalali = formatAppLastUpdated(ts, "jalali", "fa", Locale.forLanguageTag("fa"))
            assertEquals("۲۴ آذر ۱۴۰۵ • ۱۳:۲۸:۰۹", faJalali)
        } finally {
            TimeZone.setDefault(prevTz)
        }
    }
}
