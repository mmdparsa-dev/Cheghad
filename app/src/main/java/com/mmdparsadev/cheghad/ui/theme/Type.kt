package com.mmdparsadev.cheghad.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mmdparsadev.cheghad.R

val VazirFontFamily: FontFamily = FontFamily(
    Font(
        resId = R.font.google_sans_vazirmatn_rounded,
        weight = FontWeight.Thin,
        variationSettings = FontVariation.Settings(FontVariation.weight(100))
    ),
    Font(
        resId = R.font.google_sans_vazirmatn_rounded,
        weight = FontWeight.ExtraLight,
        variationSettings = FontVariation.Settings(FontVariation.weight(200))
    ),
    Font(
        resId = R.font.google_sans_vazirmatn_rounded,
        weight = FontWeight.Light,
        variationSettings = FontVariation.Settings(FontVariation.weight(300))
    ),
    Font(
        resId = R.font.google_sans_vazirmatn_rounded,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.google_sans_vazirmatn_rounded,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.google_sans_vazirmatn_rounded,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.google_sans_vazirmatn_rounded,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    ),
    Font(
        resId = R.font.google_sans_vazirmatn_rounded,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(800))
    ),
    Font(
        resId = R.font.google_sans_vazirmatn_rounded,
        weight = FontWeight.Black,
        variationSettings = FontVariation.Settings(FontVariation.weight(900))
    )
)

fun getFontFamilyForText(text: String): FontFamily = VazirFontFamily

// Drop extra vertical padding so Persian glyphs align cleanly inside tight cards.
val defaultPlatformStyle = PlatformTextStyle(includeFontPadding = false)

val Typography: Typography
    get() = Typography(
        displayLarge = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 57.sp,
            platformStyle = defaultPlatformStyle
        ),
        displayMedium = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 45.sp,
            platformStyle = defaultPlatformStyle
        ),
        displaySmall = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 36.sp,
            platformStyle = defaultPlatformStyle
        ),
        headlineLarge = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 32.sp,
            platformStyle = defaultPlatformStyle
        ),
        headlineMedium = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 28.sp,
            platformStyle = defaultPlatformStyle
        ),
        headlineSmall = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 24.sp,
            platformStyle = defaultPlatformStyle
        ),
        titleLarge = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 22.sp,
            platformStyle = defaultPlatformStyle
        ),
        titleMedium = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            platformStyle = defaultPlatformStyle
        ),
        titleSmall = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            platformStyle = defaultPlatformStyle
        ),
        bodyLarge = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp,
            platformStyle = defaultPlatformStyle
        ),
        bodyMedium = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            platformStyle = defaultPlatformStyle
        ),
        bodySmall = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            platformStyle = defaultPlatformStyle
        ),
        labelLarge = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            platformStyle = defaultPlatformStyle
        ),
        labelMedium = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            platformStyle = defaultPlatformStyle
        ),
        labelSmall = TextStyle(
            fontFamily = VazirFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            platformStyle = defaultPlatformStyle
        )
    )
