package com.mmdparsadev.cheghad.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.graphics.toColorInt
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.parseHexColor
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun CustomCandleColorDialog(
    isTargetBullish: Boolean,
    initialHex: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isTv = isTvDevice()
    val initialColorInt = remember(initialHex, isTargetBullish) {
        try {
            (if (initialHex.startsWith("#")) initialHex else "#$initialHex").toColorInt()
        } catch (_: Exception) {
            if (isTargetBullish) 0xFF00C853.toInt() else 0xFFFF3D00.toInt()
        }
    }
    val initialHsv = remember(initialColorInt) {
        FloatArray(3).apply { android.graphics.Color.colorToHSV(initialColorInt, this) }
    }
    val hueSliderState = remember(initialColorInt) {
        SliderState(value = initialHsv[0].coerceIn(0f, 360f), trackRange = 0f..360f)
    }
    val saturationSliderState = remember(initialColorInt) {
        SliderState(value = initialHsv[1].coerceIn(0f, 1f), trackRange = 0f..1.0f)
    }
    val brightnessSliderState = remember(initialColorInt) {
        SliderState(value = initialHsv[2].coerceIn(0.15f, 1f), trackRange = 0.15f..1.0f)
    }
    val hue = hueSliderState.value
    val saturation = saturationSliderState.value
    val brightness = brightnessSliderState.value

    val currentColorInt =
        android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, brightness))
    val currentColor = Color(currentColorInt)
    val currentHex = String.format(Locale.US, "#%06X", 0xFFFFFF and currentColorInt)

    val quickColors = if (isTargetBullish) {
        listOf(
            "#00C853",
            "#00E676",
            "#69F0AE",
            "#26A69A",
            "#00BCD4",
            "#00B0FF",
            "#2196F3",
            "#76FF03",
            "#FFEB3B",
            "#FFFFFF"
        )
    } else {
        listOf(
            "#FF3D00",
            "#FF1744",
            "#EF5350",
            "#FF5252",
            "#FF6D00",
            "#FF9100",
            "#9C27B0",
            "#D500F9",
            "#78909C",
            "#37474F"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(if (isTargetBullish) R.string.settings_custom_color_title_bullish else R.string.settings_custom_color_title_bearish),
                fontSize = adaptiveSp(16f),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(adaptiveDp(60f))
                        .clip(RoundedCornerShape(adaptiveDp(14f)))
                        .background(Color(0xFF131722))
                        .padding(horizontal = adaptiveDp(16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Canvas(
                            modifier = Modifier.size(
                                width = adaptiveDp(18f),
                                height = adaptiveDp(36f)
                            )
                        ) {
                            val w = size.width
                            val h = size.height
                            val cX = w / 2f
                            drawLine(
                                color = currentColor,
                                start = Offset(cX, 2f),
                                end = Offset(cX, h - 2f),
                                strokeWidth = 2.dp.toPx()
                            )
                            drawRect(
                                color = currentColor,
                                topLeft = Offset(2f, h * 0.22f),
                                size = Size(w - 4f, h * 0.52f)
                            )
                        }
                        Spacer(modifier = Modifier.width(adaptiveDp(14f)))
                        Column {
                            Text(
                                currentHex,
                                fontSize = adaptiveSp(15f),
                                fontWeight = FontWeight.Bold,
                                color = currentColor
                            )
                            Text(
                                text = stringResource(if (isTargetBullish) R.string.settings_candle_dialog_bullish else R.string.settings_candle_dialog_bearish),
                                fontSize = adaptiveSp(10f),
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .size(adaptiveDp(28f))
                                .clip(CircleShape)
                                .background(currentColor)
                                .border(
                                    adaptiveDp(1.5f),
                                    Color.White.copy(alpha = 0.5f),
                                    CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(adaptiveDp(16f)))

                val density = LocalDensity.current
                val thumbRadiusPx = with(density) { adaptiveDp(12f).toPx() }

                if (isTv) {
                    Slider(
                        state = hueSliderState,
                        onValueChange = { hueSliderState.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = adaptiveDp(4f)),
                        colors = SliderDefaults.colors(
                            thumbColor = currentColor,
                            activeTrackColor = currentColor
                        )
                    )
                    Slider(
                        state = saturationSliderState,
                        onValueChange = { saturationSliderState.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = adaptiveDp(4f)),
                        colors = SliderDefaults.colors(
                            thumbColor = currentColor,
                            activeTrackColor = currentColor
                        )
                    )
                } else {
                    Canvas(
                        modifier = Modifier
                            .size(adaptiveDp(200f))
                            .pointerInput(thumbRadiusPx) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    val cX = size.width / 2f
                                    val cY = size.height / 2f
                                    val wheelRadius =
                                        minOf(size.width, size.height) / 2f - thumbRadiusPx

                                    fun updateFromPoint(pt: Offset) {
                                        val dx = pt.x - cX
                                        val dy = pt.y - cY
                                        val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                                        val clampedDist = dist.coerceAtMost(wheelRadius)
                                        var angleDeg =
                                            Math.toDegrees(atan2(dy.toDouble(), dx.toDouble()))
                                                .toFloat()
                                        if (angleDeg < 0f) angleDeg += 360f
                                        hueSliderState.value = angleDeg.coerceIn(0f, 360f)
                                        saturationSliderState.value =
                                            (clampedDist / wheelRadius).coerceIn(0f, 1f)
                                    }

                                    updateFromPoint(down.position)
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull() ?: break
                                        if (!change.pressed) break
                                        change.consume()
                                        updateFromPoint(change.position)
                                    }
                                }
                            }
                    ) {
                        val cX = size.width / 2f
                        val cY = size.height / 2f
                        val wheelRadius = size.minDimension / 2f - thumbRadiusPx

                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color(0xFFFF0000),
                                    Color(0xFFFFFF00),
                                    Color(0xFF00FF00),
                                    Color(0xFF00FFFF),
                                    Color(0xFF0000FF),
                                    Color(0xFFFF00FF),
                                    Color(0xFFFF0000)
                                ),
                                center = Offset(cX, cY)
                            ),
                            radius = wheelRadius,
                            center = Offset(cX, cY)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White, Color.Transparent),
                                center = Offset(cX, cY),
                                radius = wheelRadius
                            ),
                            radius = wheelRadius,
                            center = Offset(cX, cY)
                        )
                        if (brightness < 1f) {
                            drawCircle(
                                color = Color.Black.copy(alpha = 1f - brightness),
                                radius = wheelRadius,
                                center = Offset(cX, cY)
                            )
                        }
                        drawCircle(
                            color = Color.White.copy(alpha = 0.4f),
                            radius = wheelRadius,
                            center = Offset(cX, cY),
                            style = Stroke(width = 1.5.dp.toPx())
                        )

                        val angleRad = Math.toRadians(hue.toDouble())
                        val dist = saturation * wheelRadius
                        val thumbCenter = Offset(
                            cX + (dist * cos(angleRad)).toFloat(),
                            cY + (dist * sin(angleRad)).toFloat()
                        )

                        drawCircle(
                            color = Color.Black.copy(alpha = 0.35f),
                            radius = thumbRadiusPx + 1.5.dp.toPx(),
                            center = thumbCenter + Offset(0f, 1.5.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White,
                            radius = thumbRadiusPx,
                            center = thumbCenter
                        )
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.15f),
                            radius = thumbRadiusPx,
                            center = thumbCenter,
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawCircle(
                            color = currentColor,
                            radius = thumbRadiusPx - 2.5.dp.toPx(),
                            center = thumbCenter
                        )
                    }
                }

                Spacer(modifier = Modifier.height(adaptiveDp(12f)))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = adaptiveDp(4f)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.BrightnessMedium,
                        contentDescription = null,
                        modifier = Modifier.size(adaptiveDp(18f)),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(adaptiveDp(6f)))
                    Slider(
                        state = brightnessSliderState,
                        onValueChange = { brightnessSliderState.value = it },
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = currentColor,
                            activeTrackColor = currentColor,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                    Spacer(modifier = Modifier.width(adaptiveDp(6f)))
                    Text(
                        text = "${(brightness * 100).toInt()}%",
                        fontSize = adaptiveSp(11f),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(adaptiveDp(8f)))

                Text(
                    text = stringResource(R.string.settings_custom_color_quick_palette),
                    fontSize = adaptiveSp(11f),
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = adaptiveDp(6f))
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(adaptiveDp(8f)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    quickColors.forEach { qHex ->
                        val qc = parseHexColor(qHex)
                        val isPicked = currentHex.equals(qHex, ignoreCase = true)
                        (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                            isTv = isTv,
                            focusedScale = 1.18f,
                            focusedBorderWidth = 2.5.dp,
                            unfocusedBorderWidth = if (isPicked) adaptiveDp(2.5f) else adaptiveDp(1f),
                            unfocusedBorderColor = if (isPicked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(
                                alpha = 0.5f
                            )
                        )
                        Box(
                            modifier = Modifier
                                .padding(vertical = 3.dp)
                                .zIndex(if (isFocused) 2f else 0f)
                                .scale(scale)
                                .size(adaptiveDp(30f))
                                .clip(CircleShape)
                                .background(qc)
                                .border(
                                    width = borderWidth,
                                    color = borderColor,
                                    shape = CircleShape
                                )
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = {
                                        HapticUtils.vibrate(context, HapticType.LIGHT)
                                        try {
                                            val parsed = qHex.toColorInt()
                                            val tempHsv = FloatArray(3)
                                            android.graphics.Color.colorToHSV(parsed, tempHsv)
                                            hueSliderState.value = tempHsv[0].coerceIn(0f, 360f)
                                            saturationSliderState.value =
                                                tempHsv[1].coerceIn(0f, 1f)
                                            brightnessSliderState.value =
                                                tempHsv[2].coerceIn(0.15f, 1f)
                                        } catch (_: Exception) {
                                        }
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPicked) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (qHex == "#FFFFFF" || qHex == "#FFEB3B" || qHex == "#76FF03" || qHex == "#69F0AE") Color.Black else Color.White,
                                    modifier = Modifier.size(adaptiveDp(14f))
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.06f,
                focusedBorderWidth = 2.dp,
                unfocusedBorderWidth = 0.dp,
                unfocusedBorderColor = Color.Transparent
            )
            TextButton(
                onClick = {
                    HapticUtils.vibrate(context, HapticType.SUCCESS)
                    onConfirm(currentHex.uppercase(Locale.US))
                },
                interactionSource = interactionSource,
                border = if (isFocused) BorderStroke(
                    borderWidth,
                    borderColor
                ) else null,
                modifier = Modifier.scale(scale)
            ) {
                Text(
                    stringResource(R.string.settings_custom_color_confirm),
                    fontWeight = FontWeight.Bold,
                    fontSize = adaptiveSp(13f)
                )
            }
        },
        dismissButton = {
            (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                isTv = isTv,
                focusedScale = 1.06f,
                focusedBorderWidth = 2.dp,
                unfocusedBorderWidth = 0.dp,
                unfocusedBorderColor = Color.Transparent
            )
            TextButton(
                onClick = onDismiss,
                interactionSource = interactionSource,
                border = if (isFocused) BorderStroke(
                    borderWidth,
                    borderColor
                ) else null,
                modifier = Modifier.scale(scale)
            ) {
                Text(
                    stringResource(R.string.settings_custom_color_cancel),
                    fontSize = adaptiveSp(13f)
                )
            }
        }
    )
}
