package com.mmdparsadev.cheghad.ui.components

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val LocalAdaptiveDpScale = staticCompositionLocalOf { 1.0f }
val LocalAdaptiveSpScale = staticCompositionLocalOf { 1.0f }

@Composable
fun isTvDevice(): Boolean {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val uiModeManager = remember(context) {
        context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    }
    return uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
            (configuration.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION
}

fun computeAdaptiveScales(screenWidthDp: Int, isTv: Boolean): Pair<Float, Float> {
    if (isTv) return 0.75f to 0.80f
    val dpScale = when {
        screenWidthDp >= 1200 -> 1.50f
        screenWidthDp >= 840 -> 1.35f
        screenWidthDp >= 600 -> 1.12f
        screenWidthDp <= 320 -> 0.80f
        screenWidthDp <= 360 -> 0.88f
        else -> 1.0f
    }
    val spScale = when {
        screenWidthDp >= 1200 -> 1.50f
        screenWidthDp >= 840 -> 1.30f
        screenWidthDp >= 600 -> 1.10f
        screenWidthDp <= 320 -> 0.78f
        screenWidthDp <= 360 -> 0.85f
        else -> 0.95f
    }
    return dpScale to spScale
}

@Composable
fun adaptiveSp(baseSp: Float): TextUnit = (baseSp * LocalAdaptiveSpScale.current).sp

@Composable
fun adaptiveDp(baseDp: Float): Dp = (baseDp * LocalAdaptiveDpScale.current).dp

@Composable
fun AutoResizingText(
    text: String,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = 1,
    lineHeight: TextUnit = TextUnit.Unspecified
) {
    var currentFontSize by remember(text.length, fontSize) { mutableStateOf(fontSize) }
    var readyToDraw by remember(fontSize) { mutableStateOf(false) }

    // Keep text visible across equal-width live price ticks; only suppress the initial shrink frame.
    Text(
        text = text,
        modifier = modifier.drawWithContent {
            if (readyToDraw) drawContent()
        },
        color = color,
        fontSize = currentFontSize,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        textAlign = textAlign,
        maxLines = maxLines,
        softWrap = false,
        lineHeight = lineHeight,
        onTextLayout = { layoutResult ->
            if (layoutResult.didOverflowWidth && currentFontSize.value > 10f) {
                currentFontSize = (currentFontSize.value * 0.92f).sp
            } else {
                readyToDraw = true
            }
        },
        style = LocalTextStyle.current.merge(
            TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )
    )
}
