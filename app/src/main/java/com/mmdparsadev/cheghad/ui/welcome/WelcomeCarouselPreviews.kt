package com.mmdparsadev.cheghad.ui.welcome

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal enum class WelcomeFeature {
    PRICES,
    CHARTS,
    ALERTS_AND_TOOLS,
    NEWS
}

@Composable
internal fun WelcomeCarouselPreview(
    feature: WelcomeFeature,
    modifier: Modifier = Modifier
) {
    val containerColor = when (feature) {
        WelcomeFeature.PRICES -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
        WelcomeFeature.CHARTS -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        WelcomeFeature.ALERTS_AND_TOOLS -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.8f)
        WelcomeFeature.NEWS -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val accentColor = when (feature) {
        WelcomeFeature.PRICES -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f)
        WelcomeFeature.CHARTS -> MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
        WelcomeFeature.ALERTS_AND_TOOLS -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.28f)
        WelcomeFeature.NEWS -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    }
    val foregroundColor = when (feature) {
        WelcomeFeature.PRICES -> MaterialTheme.colorScheme.primary
        WelcomeFeature.CHARTS -> MaterialTheme.colorScheme.primary
        WelcomeFeature.ALERTS_AND_TOOLS -> MaterialTheme.colorScheme.onTertiaryContainer
        WelcomeFeature.NEWS -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        when (feature) {
            WelcomeFeature.PRICES -> PricesExpressivePreview(accentColor, foregroundColor)
            WelcomeFeature.CHARTS -> ChartsExpressivePreview(accentColor, foregroundColor)
            WelcomeFeature.ALERTS_AND_TOOLS -> AlertsExpressivePreview(accentColor, foregroundColor)
            WelcomeFeature.NEWS -> NewsExpressivePreview(accentColor, foregroundColor)
        }
    }
}

@Composable
private fun PricesExpressivePreview(
    accentColor: Color,
    foregroundColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(adaptiveDp(20f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Soft rounded triangle inspired by Material 3 Expressive shapes
            val triRadius = minOf(w, h) * 0.2f
            val triCenter = Offset(cx, cy - triRadius * 0.9f)
            val triPath = Path().apply {
                for (i in 0..2) {
                    val angle = (-90.0 + i * 120.0) * PI / 180.0
                    val x = triCenter.x + (triRadius * cos(angle)).toFloat()
                    val y = triCenter.y + (triRadius * sin(angle)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(
                triPath,
                color = accentColor,
                style = Stroke(width = triRadius * 0.42f, cap = StrokeCap.Round)
            )
            drawPath(triPath, color = accentColor)

            // Scalloped burst on bottom-left
            val burstCenter = Offset(cx - triRadius * 0.95f, cy + triRadius * 0.85f)
            val burstPath =
                buildBurstPath(burstCenter, triRadius * 0.82f, triRadius * 0.62f, lobes = 10)
            drawPath(burstPath, color = accentColor)

            // Rounded square on bottom-right
            val sqSize = triRadius * 1.48f
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(cx + triRadius * 0.16f, cy + triRadius * 0.12f),
                size = Size(sqSize, sqSize),
                cornerRadius = CornerRadius(sqSize * 0.26f, sqSize * 0.26f)
            )
        }

        Surface(
            shape = RoundedCornerShape(adaptiveDp(18f)),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = adaptiveDp(14f),
                    vertical = adaptiveDp(9f)
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(adaptiveDp(8f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = foregroundColor,
                    modifier = Modifier.size(adaptiveDp(20f))
                )
                Text(
                    text = "USD • GOLD • BTC",
                    fontSize = adaptiveSp(12f),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = getFontFamilyForText(),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ChartsExpressivePreview(
    accentColor: Color,
    foregroundColor: Color
) {
    val surfaceLine = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(adaptiveDp(24f))
    ) {
        val w = size.width
        val h = size.height
        for (i in 1..3) {
            val y = h * i / 4f
            drawLine(surfaceLine, Offset(0f, y), Offset(w, y), strokeWidth = 2f)
        }

        val candles = listOf(
            Triple(0.58f, 0.36f, 0.44f),
            Triple(0.52f, 0.28f, 0.38f),
            Triple(0.66f, 0.34f, 0.56f),
            Triple(0.60f, 0.22f, 0.42f),
            Triple(0.46f, 0.14f, 0.26f),
            Triple(0.40f, 0.10f, 0.22f)
        )
        val step = w / (candles.size + 1)
        val barWidth = step * 0.48f
        val linePoints = mutableListOf<Offset>()

        candles.forEachIndexed { idx, [lowFrac, highFrac, bodyTopFrac] ->
            val x = step * (idx + 1)
            val bodyBottomFrac = (bodyTopFrac + 0.15f).coerceAtMost(lowFrac)
            val isUp = idx != 2
            val color =
                if (isUp) foregroundColor.copy(alpha = 0.78f) else accentColor.copy(alpha = 0.9f)
            drawLine(
                color = color,
                start = Offset(x, h * highFrac),
                end = Offset(x, h * lowFrac),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(x - barWidth / 2f, h * bodyTopFrac),
                size = Size(barWidth, (h * (bodyBottomFrac - bodyTopFrac)).coerceAtLeast(10f)),
                cornerRadius = CornerRadius(6f, 6f)
            )
            linePoints += Offset(x, h * ((bodyTopFrac + bodyBottomFrac) / 2f))
        }

        val trendPath = Path().apply {
            linePoints.forEachIndexed { idx, pt ->
                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
            }
        }
        drawPath(
            path = trendPath,
            color = foregroundColor,
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun AlertsExpressivePreview(
    accentColor: Color,
    foregroundColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(adaptiveDp(22f)),
        horizontalArrangement = Arrangement.spacedBy(adaptiveDp(12f), Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(adaptiveDp(72f)),
            shape = RoundedCornerShape(adaptiveDp(22f)),
            color = accentColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = foregroundColor,
                    modifier = Modifier.size(adaptiveDp(32f))
                )
            }
        }
        Surface(
            modifier = Modifier.size(adaptiveDp(72f)),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Calculate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(adaptiveDp(32f))
                )
            }
        }
    }
}

@Composable
private fun NewsExpressivePreview(
    accentColor: Color,
    foregroundColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(adaptiveDp(22f)),
        verticalArrangement = Arrangement.spacedBy(adaptiveDp(10f), Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        repeat(3) { index ->
            Surface(
                modifier = Modifier.fillMaxWidth(if (index == 1) 0.96f else 0.86f),
                shape = RoundedCornerShape(adaptiveDp(16f)),
                color = MaterialTheme.colorScheme.surface.copy(alpha = if (index == 1) 0.9f else 0.7f)
            ) {
                Row(
                    modifier = Modifier.padding(adaptiveDp(10f)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(adaptiveDp(28f))
                            .clip(RoundedCornerShape(adaptiveDp(8f)))
                            .background(accentColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Newspaper,
                            contentDescription = null,
                            tint = foregroundColor.copy(alpha = 0.78f),
                            modifier = Modifier.size(adaptiveDp(16f))
                        )
                    }
                    Spacer(modifier = Modifier.width(adaptiveDp(10f)))
                    Column(verticalArrangement = Arrangement.spacedBy(adaptiveDp(5f))) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(if (index == 0) 0.75f else 0.9f)
                                .height(adaptiveDp(7f))
                                .clip(CircleShape)
                                .background(foregroundColor.copy(alpha = 0.24f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(adaptiveDp(6f))
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                    }
                }
            }
        }
    }
}

private fun buildBurstPath(center: Offset, outerR: Float, innerR: Float, lobes: Int): Path {
    val path = Path()
    val steps = lobes * 2
    for (i in 0 until steps) {
        val angle = (i * 360.0 / steps) * PI / 180.0
        val r = if (i % 2 == 0) outerR else innerR
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
