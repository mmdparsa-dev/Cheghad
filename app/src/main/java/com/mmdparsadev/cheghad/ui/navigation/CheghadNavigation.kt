package com.mmdparsadev.cheghad.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils

enum class CheghadDestination(
    val id: String,
    val labelRes: Int,
    val icon: ImageVector
) {
    Market("home", R.string.nav_market, Icons.Default.Dashboard),
    Calculator("calculator", R.string.nav_calculator, Icons.Default.Calculate),
    News("news", R.string.nav_news, Icons.Default.Newspaper),
    Alarms("portfolio", R.string.nav_portfolio, Icons.Default.Notifications),
    Settings("settings", R.string.nav_settings, Icons.Default.Settings)
}

@Composable
fun BottomNavigationBar(currentScreen: String, onScreenSelected: (String) -> Unit) {
    val isTv = isTvDevice()
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (isTv) 0.dp else 8.dp,
        tonalElevation = if (isTv) 4.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (!isTv) Modifier.navigationBarsPadding() else Modifier)
                .padding(
                    vertical = if (isTv) 8.dp else 12.dp,
                    horizontal = if (isTv) 24.dp else 0.dp
                ),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CheghadDestination.entries.forEach { destination ->
                NavBarItem(
                    title = stringResource(destination.labelRes),
                    icon = destination.icon,
                    isSelected = currentScreen == destination.id,
                    onClick = { onScreenSelected(destination.id) }
                )
            }
        }
    }
}

@Composable
private fun NavBarItem(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val isTv = isTvDevice()
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isHighlighted = isSelected || (isTv && isFocused)

    val alphaAnim by animateFloatAsState(
        targetValue = if (isHighlighted) 1f else 0.6f,
        label = "AlphaAnim"
    )
    val scaleAnim by animateFloatAsState(
        targetValue = if (isTv && isFocused) 1.12f else 1f,
        label = "ScaleAnim"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isHighlighted) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
        label = "BgColorAnim"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isHighlighted) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
        label = "IconColorAnim"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .zIndex(if (isTv && isFocused) 2f else 0f)
            .graphicsLayer {
                scaleX = scaleAnim
                scaleY = scaleAnim
            }
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (isTv && isFocused) 2.5.dp else 0.dp,
                color = if (isTv && isFocused) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = {
                    HapticUtils.vibrate(context, HapticType.LIGHT)
                    onClick()
                }
            )
            .padding(horizontal = if (isTv) 16.dp else 12.dp, vertical = if (isTv) 8.dp else 6.dp)
            .alpha(alphaAnim)
    ) {
        Box(
            modifier = Modifier
                .width(if (isTv) 56.dp else 64.dp)
                .height(if (isTv) 28.dp else 32.dp)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = iconColor)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            fontSize = if (isTv) 11.sp else 12.sp,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
            color = iconColor
        )
    }
}
