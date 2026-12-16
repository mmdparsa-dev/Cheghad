package com.mmdparsadev.cheghad.utils

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.core.graphics.toColorInt
import com.mmdparsadev.cheghad.R
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.floor

private val englishTitles = mapOf(
    "USD" to "US Dollar",
    "USDT" to "Tether (USDT)",
    "EUR" to "Euro",
    "GBP" to "British Pound",
    "CAD" to "Canadian Dollar",
    "AUD" to "Australian Dollar",
    "AED" to "UAE Dirham",
    "TRY" to "Turkish Lira",
    "CHF" to "Swiss Franc",
    "CNY" to "Chinese Yuan",
    "IQD" to "Iraqi Dinar",
    "SEK" to "Swedish Krona",
    "SAR" to "Saudi Riyal",
    "QAR" to "Qatari Riyal",
    "OMR" to "Omani Rial",
    "RUB" to "Russian Ruble",
    "BTC" to "Bitcoin",
    "ETH" to "Ethereum",
    "SOL" to "Solana",
    "BNB" to "Binance Coin",
    "XRP" to "Ripple",
    "DOGE" to "Dogecoin",
    "ADA" to "Cardano",
    "TRX" to "TRON",
    "AVAX" to "Avalanche",
    "DOT" to "Polkadot",
    "LINK" to "Chainlink",
    "MATIC" to "Polygon",
    "POL" to "Polygon",
    "LTC" to "Litecoin",
    "SHIB" to "Shiba Inu",
    "TON" to "Toncoin",
    "NEAR" to "NEAR Protocol",
    "PEPE" to "Pepe",
    "SUI" to "Sui",
    "UNI" to "Uniswap",
    "USOON" to "Ondo US Oil",
    "GOLD" to "Emami Gold Coin",
    "PAXG" to "PAX Gold",
    "XAU" to "Gold Ounce",
    "BAHAR" to "Bahar Azadi Coin",
    "NIM" to "Half Gold Coin",
    "RAB" to "Quarter Gold Coin",
    "GERAMI" to "Gerami Gold Coin",
    "18AYAR" to "18K Gold (Gram)",
    "GOLD18K" to "18K Gold (Gram)",
    "MESGHAL" to "Gold Mesghal",
    "BRENT" to "Brent Crude Oil",
    "BOURSE" to "TSE Bourse Index"
)

private val persianTitles = mapOf(
    "USD" to "دلار آمریکا",
    "USDT" to "تتر (USDT)",
    "EUR" to "یورو",
    "GBP" to "پوند انگلیس",
    "CAD" to "دلار کانادا",
    "AUD" to "دلار استرالیا",
    "AED" to "درهم امارات",
    "TRY" to "لیر ترکیه",
    "CHF" to "فرانک سوئیس",
    "CNY" to "یوان چین",
    "IQD" to "دینار عراق",
    "SEK" to "کرون سوئد",
    "SAR" to "ریال عربستان",
    "QAR" to "ریال قطر",
    "OMR" to "ریال عمان",
    "RUB" to "روبل روسیه",
    "BTC" to "بیت‌کوین",
    "ETH" to "اتریوم",
    "SOL" to "سولانا",
    "BNB" to "بایننس کوین",
    "XRP" to "ریپل",
    "DOGE" to "دوج‌کوین",
    "ADA" to "کاردانو",
    "TRX" to "ترون",
    "AVAX" to "آوالانچ",
    "DOT" to "پولکادات",
    "LINK" to "چین‌لینک",
    "MATIC" to "پلی‌گون",
    "POL" to "پلی‌گون",
    "LTC" to "لایت‌کوین",
    "SHIB" to "شیبا اینو",
    "TON" to "تون‌کوین",
    "NEAR" to "نیر پروتکل",
    "PEPE" to "پپه",
    "SUI" to "سویی",
    "UNI" to "یونی‌سواپ",
    "USOON" to "توکن نفت (USOON)",
    "GOLD" to "سکه امامی",
    "PAXG" to "طلای دیجیتال (PAXG)",
    "XAU" to "انس طلا",
    "BAHAR" to "سکه بهار آزادی",
    "NIM" to "نیم سکه",
    "RAB" to "ربع سکه",
    "GERAMI" to "سکه گرمی",
    "18AYAR" to "طلای ۱۸ عیار",
    "GOLD18K" to "طلای ۱۸ عیار",
    "MESGHAL" to "مثقال طلا",
    "BRENT" to "نفت برنت",
    "BOURSE" to "شاخص بورس"
)

private val persianRawTitleFallbacks = listOf(
    "US Dollar" to "دلار آمریکا",
    "Dollar" to "دلار آمریکا",
    "Euro" to "یورو",
    "Pound" to "پوند انگلیس",
    "Canadian" to "دلار کانادا",
    "Australian" to "دلار استرالیا",
    "Dirham" to "درهم امارات",
    "Lira" to "لیر ترکیه",
    "Franc" to "فرانک سوئیس",
    "Yuan" to "یوان چین",
    "Dinar" to "دینار عراق",
    "Krona" to "کرون سوئد",
    "Riyal" to "ریال عربستان",
    "Ruble" to "روبل روسیه",
    "Gold Coin" to "سکه امامی",
    "Emami" to "سکه امامی",
    "Gold Ounce" to "انس طلا",
    "Gold Mesghal" to "مثقال طلا",
    "18k Gold" to "طلای ۱۸ عیار",
    "Brent Oil" to "نفت برنت",
    "Bourse" to "شاخص بورس",
    "Bitcoin" to "بیت‌کوین",
    "Ethereum" to "اتریوم"
)

fun isUsdQuotedAsset(symbol: String?): Boolean {
    val upper = symbol?.uppercase(Locale.US) ?: return false
    return upper == "XAU" || upper == "BRENT"
}

fun isIndexAsset(symbol: String?): Boolean {
    return symbol?.equals("BOURSE", ignoreCase = true) == true
}

fun getAssetUnitLabel(
    symbol: String?,
    tomanLabel: String,
    usdLabel: String,
    pointLabel: String
): String = when {
    isUsdQuotedAsset(symbol) -> usdLabel
    isIndexAsset(symbol) -> pointLabel
    else -> tomanLabel
}

fun getAssetUnitLabel(context: Context, symbol: String?): String = getAssetUnitLabel(
    symbol = symbol,
    tomanLabel = context.getString(R.string.currency_toman),
    usdLabel = context.getString(R.string.currency_usd_unit),
    pointLabel = context.getString(R.string.currency_point_unit)
)

fun formatPriceWithUnit(
    context: Context,
    price: Double,
    symbol: String?,
    digitType: String = "fa"
): String {
    val formatted = formatPrice(price, digitType, symbol)
    val unit = getAssetUnitLabel(context, symbol)
    return "$formatted $unit"
}

fun String.toLocalizedDigits(digitType: String): String {
    if (isEmpty()) return this
    val builder = StringBuilder(length)
    for (ch in this) {
        val normalizedDigit = when (ch) {
            in '0'..'9' -> ch - '0'
            in '\u06F0'..'\u06F9' -> ch - '\u06F0'
            in '\u0660'..'\u0669' -> ch - '\u0660'
            else -> -1
        }
        when {
            normalizedDigit >= 0 -> {
                val targetChar = when (digitType) {
                    "en" -> ('0'.code + normalizedDigit).toChar()
                    "fa" -> ('\u06F0'.code + normalizedDigit).toChar()
                    else -> ('\u0660'.code + normalizedDigit).toChar()
                }
                builder.append(targetChar)
            }

            digitType == "fa" && ch == '%' -> builder.append('٪')
            digitType != "fa" && ch == '٪' -> builder.append('%')
            else -> builder.append(ch)
        }
    }
    return builder.toString()
}

fun formatPrice(price: Double, digitType: String = "fa", symbol: String? = null): String {
    if (price.isInfinite() || price.isNaN()) return "Overflow"
    val isBtc = symbol?.equals("BTC", ignoreCase = true) == true
    val formatted = when {
        isBtc -> NumberFormat.getNumberInstance(Locale.US).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }.format(price)

        abs(price) >= 1.0 || price == 0.0 -> NumberFormat.getNumberInstance(Locale.US).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 0
        }.format(price)

        else -> String.format(Locale.US, "%.4f", price)
    }
    return formatted.toLocalizedDigits(digitType)
}

fun formatTargetPrice(price: Double, digitType: String = "fa"): String {
    if (price <= 0.0) return ""
    val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
        isGroupingUsed = true
        minimumFractionDigits = 0
        maximumFractionDigits = if (price % 1.0 == 0.0) 0 else 2
    }
    val formatted =
        if (price % 1.0 == 0.0) formatter.format(price.toLong()) else formatter.format(price)
    return formatted.toLocalizedDigits(digitType)
}

fun formatPriceInput(input: String, digitType: String): String {
    if (input.isEmpty()) return ""

    val sb = StringBuilder()
    var hasDecimal = false
    for (ch in input) {
        when {
            ch in '0'..'9' -> sb.append(ch)
            ch in '\u06F0'..'\u06F9' -> sb.append((ch - '\u06F0' + '0'.code).toChar())
            ch in '\u0660'..'\u0669' -> sb.append((ch - '\u0660' + '0'.code).toChar())
            (ch == '.' || ch == '٫' || ch == '/') && !hasDecimal -> {
                sb.append('.')
                hasDecimal = true
            }
        }
    }
    val clean = sb.toString()
    if (clean.isEmpty()) return ""
    if (clean == ".") return "0.".toLocalizedDigits(digitType)

    val parts = clean.split('.')
    val intPartRaw = parts[0]
    val decPartRaw = if (parts.size > 1) parts[1] else null

    val intPartTrimmed = if (intPartRaw.length > 1 && intPartRaw.startsWith('0')) {
        intPartRaw.trimStart('0').ifEmpty { "0" }
    } else {
        intPartRaw
    }

    val formattedIntPart = if (intPartTrimmed.isEmpty()) {
        "0"
    } else {
        val len = intPartTrimmed.length
        buildString(len + len / 3) {
            for (i in 0 until len) {
                if (i > 0 && (len - i) % 3 == 0) append(',')
                append(intPartTrimmed[i])
            }
        }
    }

    val finalFormatted = when {
        decPartRaw != null -> "$formattedIntPart.${decPartRaw.take(4)}"
        clean.endsWith('.') -> "$formattedIntPart."
        else -> formattedIntPart
    }

    return finalFormatted.toLocalizedDigits(digitType)
}

private fun Char.isSignificantPriceChar(): Boolean =
    this in '0'..'9' || this in '\u06F0'..'\u06F9' || this in '\u0660'..'\u0669' ||
            this == '.' || this == '٫' || this == '/'

fun formatPriceTextFieldValue(
    oldValue: TextFieldValue,
    newValue: TextFieldValue,
    digitType: String
): TextFieldValue {
    var rawText = newValue.text
    var cursorEnd = newValue.selection.end

    // Backspacing onto a grouping comma also removes the digit before it so the formatter doesn't re-insert the same comma.
    if (newValue.text.length == oldValue.text.length - 1 &&
        oldValue.selection.start == oldValue.selection.end &&
        oldValue.selection.start > 0
    ) {
        val deletedCharIndex = oldValue.selection.start - 1
        val deletedChar = oldValue.text[deletedCharIndex]
        if ((deletedChar == ',' || deletedChar == '،') && deletedCharIndex > 0) {
            rawText = rawText.removeRange(deletedCharIndex - 1, deletedCharIndex)
            cursorEnd = (cursorEnd - 1).coerceAtLeast(0)
        }
    }

    if (rawText.isEmpty()) return TextFieldValue("", selection = TextRange.Zero)

    val cursorBounded = cursorEnd.coerceIn(0, rawText.length)
    var sigCharsBeforeCursor = 0
    for (i in 0 until cursorBounded) {
        if (rawText[i].isSignificantPriceChar()) sigCharsBeforeCursor++
    }

    val formatted = formatPriceInput(rawText, digitType)
    if (formatted.isEmpty()) return TextFieldValue("", selection = TextRange.Zero)

    var newCursor = 0
    if (sigCharsBeforeCursor > 0) {
        var count = 0
        for (i in formatted.indices) {
            if (formatted[i].isSignificantPriceChar()) count++
            if (count <= sigCharsBeforeCursor) newCursor = i + 1
        }
    }

    return TextFieldValue(
        text = formatted,
        selection = TextRange(newCursor.coerceIn(0, formatted.length))
    )
}

fun formatPercent(percent: Double, digitType: String = "fa"): String {
    val formattedValue = String.format(Locale.US, "%.2f", percent)
    if (formattedValue == "0.00" || formattedValue == "-0.00") {
        return "0.00%".toLocalizedDigits(digitType)
    }
    val sign = if (percent > 0) "+" else ""
    return "$sign$formattedValue%".toLocalizedDigits(digitType)
}

fun formatTimeAgo(context: Context, timestamp: Long): String {
    if (timestamp <= 0L) return context.getString(R.string.news_latest)
    val diff = System.currentTimeMillis() - timestamp
    if (diff <= 0) return context.getString(R.string.time_just_now)
    val minutes = diff / (1000 * 60)
    val hours = minutes / 60
    val days = hours / 24
    return when {
        minutes < 2 -> context.getString(R.string.time_just_now)
        minutes < 60 -> {
            val count = minutes.toInt()
            context.resources.getQuantityString(R.plurals.time_minutes_ago, count, count)
        }

        hours < 24 -> {
            val count = hours.toInt()
            context.resources.getQuantityString(R.plurals.time_hours_ago, count, count)
        }

        else -> {
            val count = days.toInt()
            context.resources.getQuantityString(R.plurals.time_days_ago, count, count)
        }
    }
}

fun getLocalizedTitle(symbol: String, rawTitle: String): String {
    val key = symbol.uppercase()
    if (Locale.getDefault().language == "en") {
        return englishTitles[key] ?: rawTitle
    }
    persianTitles[key]?.let { return it }
    return persianRawTitleFallbacks.firstOrNull { (needle, _) ->
        rawTitle.contains(needle, ignoreCase = true)
    }?.second ?: rawTitle
}

fun parseTargetPrice(priceStr: String): Double? {
    val normalized = buildString(priceStr.length) {
        for (ch in priceStr) {
            when {
                ch == ',' || ch == '،' || ch == ' ' -> Unit
                ch == '٫' -> append('.')
                ch in '\u06F0'..'\u06F9' -> append((ch - '\u06F0' + '0'.code).toChar())
                ch in '\u0660'..'\u0669' -> append((ch - '\u0660' + '0'.code).toChar())
                else -> append(ch)
            }
        }
    }.trim()
    return normalized.toDoubleOrNull()
}

fun parseHexColor(hex: String, fallback: Color = Color.Gray): Color =
    try {
        Color(hex.toColorInt())
    } catch (_: Exception) {
        fallback
    }

data class JalaliDateTime(
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int,
    val second: Int
)

private val gregorianDayOffsets = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)

/**
 * Converts a Gregorian calendar date into the official Iranian Solar Hijri date.
 */
fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
    val gy2 = if (gm > 2) gy + 1 else gy
    var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) + gd + gregorianDayOffsets[(gm - 1).coerceIn(0, 11)]
    var jy = -1595 + (33 * (days / 12053))
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
        jy += (days - 1) / 365
        days = (days - 1) % 365
    }
    val jm: Int
    val jd: Int
    if (days < 186) {
        jm = 1 + (days / 31)
        jd = 1 + (days % 31)
    } else {
        jm = 7 + ((days - 186) / 30)
        jd = 1 + ((days - 186) % 30)
    }
    return Triple(jy, jm, jd)
}

fun timestampToJalaliDateTime(
    timestampMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault()
): JalaliDateTime {
    val cal = Calendar.getInstance(timeZone, Locale.US).apply { timeInMillis = timestampMillis }
    val (jy, jm, jd) = gregorianToJalali(
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )
    return JalaliDateTime(
        year = jy,
        month = jm,
        day = jd,
        hour = cal.get(Calendar.HOUR_OF_DAY),
        minute = cal.get(Calendar.MINUTE),
        second = cal.get(Calendar.SECOND)
    )
}

private val jalaliMonthsFa = listOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
    "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
)

private val jalaliMonthsEn = listOf(
    "Farvardin", "Ordibehesht", "Khordad", "Tir", "Mordad", "Shahrivar",
    "Mehr", "Aban", "Azar", "Dey", "Bahman", "Esfand"
)

fun formatAppLastUpdated(
    timestampMillis: Long,
    calendarType: String,
    digitType: String,
    locale: Locale
): String {
    val datePart = if (calendarType == "jalali") {
        val jdt = timestampToJalaliDateTime(timestampMillis)
        val monthName = if (locale.language == "en") {
            jalaliMonthsEn[(jdt.month - 1).coerceIn(0, 11)]
        } else {
            jalaliMonthsFa[(jdt.month - 1).coerceIn(0, 11)]
        }
        "${jdt.day} $monthName ${jdt.year}"
    } else {
        val gregLocale = if (locale.language == "en") Locale.US else locale
        SimpleDateFormat("d MMMM yyyy", gregLocale).format(Date(timestampMillis))
    }
    val timePart = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(timestampMillis))
    return "$datePart • $timePart".toLocalizedDigits(digitType)
}

/**
 * Formats [price] to at most 7 characters for Android 16 promoted notification status-bar chips.
 */
fun formatCompactNotificationPrice(price: Double, digitType: String = "fa"): String {
    if (!price.isFinite()) return "---"
    if (price == 0.0) return "0".toLocalizedDigits(digitType)

    val sign = if (price < 0.0) "-" else ""
    val absPrice = abs(price)
    val maxBodyLen = 7 - sign.length

    val body = when {
        absPrice >= 1_000_000_000.0 -> formatScaledCompact(
            absPrice / 1_000_000_000.0,
            "b",
            maxBodyLen
        )

        absPrice >= 1_000_000.0 -> formatScaledCompact(absPrice / 1_000_000.0, "m", maxBodyLen)
        absPrice >= 10_000.0 -> formatScaledCompact(absPrice / 1_000.0, "k", maxBodyLen)
        absPrice >= 100.0 -> formatFixedCompact(absPrice, decimals = 1, maxLen = maxBodyLen)
        absPrice >= 1.0 -> formatFixedCompact(absPrice, decimals = 2, maxLen = maxBodyLen)
        else -> formatFractionCompact(absPrice, maxBodyLen)
    }

    return "$sign$body".take(7).toLocalizedDigits(digitType)
}

private fun formatScaledCompact(scaled: Double, suffix: String, maxLen: Int): String {
    val tenths = floor(scaled * 10.0 + 1e-9).toLong()
    val whole = tenths / 10L
    val frac = tenths % 10L
    val withFrac = "$whole.$frac$suffix"
    if (frac != 0L && withFrac.length <= maxLen) {
        return withFrac
    }
    return "$whole$suffix".take(maxLen)
}

private fun formatFixedCompact(value: Double, decimals: Int, maxLen: Int): String {
    val scale = if (decimals == 1) 10.0 else 100.0
    val scaled = floor(value * scale + 1e-9).toLong()
    val divisor = scale.toLong()
    val whole = scaled / divisor
    val frac = scaled % divisor
    if (frac == 0L) return whole.toString().take(maxLen)
    val fracStr = if (decimals == 2) {
        frac.toString().padStart(2, '0').trimEnd('0')
    } else {
        frac.toString()
    }
    val candidate = "$whole.$fracStr"
    return if (candidate.length <= maxLen) candidate else whole.toString().take(maxLen)
}

private fun formatFractionCompact(value: Double, maxLen: Int): String {
    val decimals = if (value < 0.01) 5 else 4
    val formatted = String.format(Locale.US, "%.${decimals}f", value)
        .trimEnd('0')
        .trimEnd('.')
    val cleaned = if (formatted.isEmpty() || formatted == "0") "0" else formatted
    return cleaned.take(maxLen)
}
