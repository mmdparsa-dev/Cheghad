package com.mmdparsadev.cheghad.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.ui.ExpressiveConnectedButtonGroup
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.utils.toLocalizedDigits

val AUTO_REFRESH_FOREGROUND_OPTIONS_SECONDS = listOf(30, 60, 180, 300, 600)
val AUTO_REFRESH_BACKGROUND_OPTIONS_MINUTES = listOf(15, 30, 45, 60, 120)

@Composable
fun AutoRefreshSettingsCard(
    enabled: Boolean,
    onEnabledChanged: (Boolean) -> Unit,
    foregroundIntervalSeconds: Int,
    onForegroundIntervalChanged: (Int) -> Unit,
    backgroundIntervalMinutes: Int,
    onBackgroundIntervalChanged: (Int) -> Unit,
    digitType: String,
    modifier: Modifier = Modifier
) {
    val isTv = isTvDevice()
    SettingsCard(
        title = stringResource(R.string.settings_auto_refresh_title),
        icon = Icons.Default.Autorenew,
        modifier = modifier
    ) {
        Column {
            SegmentedSwitchListItem(
                title = stringResource(R.string.settings_auto_refresh_enable),
                description = stringResource(R.string.settings_auto_refresh_enable_desc),
                isChecked = enabled,
                index = 0,
                count = 1,
                isTv = isTv,
                onCheckedChange = onEnabledChanged
            )

            AnimatedVisibility(
                visible = enabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = adaptiveDp(14f))) {
                    Text(
                        text = stringResource(R.string.settings_auto_refresh_foreground),
                        fontSize = adaptiveSp(13f),
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = adaptiveDp(8f))
                    )

                    val selectedForegroundIndex =
                        AUTO_REFRESH_FOREGROUND_OPTIONS_SECONDS.indexOf(foregroundIntervalSeconds)
                            .let { if (it >= 0) it else 2 }

                    ExpressiveConnectedButtonGroup(
                        itemsCount = AUTO_REFRESH_FOREGROUND_OPTIONS_SECONDS.size,
                        selectedIndex = selectedForegroundIndex,
                        onSelect = { index ->
                            onForegroundIntervalChanged(
                                AUTO_REFRESH_FOREGROUND_OPTIONS_SECONDS[index]
                            )
                        }
                    ) { index, isSelected ->
                        val seconds = AUTO_REFRESH_FOREGROUND_OPTIONS_SECONDS[index]
                        val label = if (seconds < 60) {
                            stringResource(
                                R.string.settings_auto_refresh_sec_chip,
                                seconds.toString().toLocalizedDigits(digitType)
                            )
                        } else {
                            stringResource(
                                R.string.settings_auto_refresh_min_chip,
                                (seconds / 60).toString().toLocalizedDigits(digitType)
                            )
                        }
                        Text(
                            text = label,
                            fontSize = adaptiveSp(12f),
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(adaptiveDp(16f)))

                    Text(
                        text = stringResource(R.string.settings_auto_refresh_background),
                        fontSize = adaptiveSp(13f),
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(adaptiveDp(2f)))
                    Text(
                        text = stringResource(R.string.settings_auto_refresh_background_note),
                        fontSize = adaptiveSp(11f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = adaptiveDp(8f))
                    )

                    val selectedBackgroundIndex =
                        AUTO_REFRESH_BACKGROUND_OPTIONS_MINUTES.indexOf(backgroundIntervalMinutes)
                            .let { if (it >= 0) it else 0 }

                    ExpressiveConnectedButtonGroup(
                        itemsCount = AUTO_REFRESH_BACKGROUND_OPTIONS_MINUTES.size,
                        selectedIndex = selectedBackgroundIndex,
                        onSelect = { index ->
                            onBackgroundIntervalChanged(
                                AUTO_REFRESH_BACKGROUND_OPTIONS_MINUTES[index]
                            )
                        }
                    ) { index, isSelected ->
                        val minutes = AUTO_REFRESH_BACKGROUND_OPTIONS_MINUTES[index]
                        val label = stringResource(
                            R.string.settings_auto_refresh_min_chip,
                            minutes.toString().toLocalizedDigits(digitType)
                        )
                        Text(
                            text = label,
                            fontSize = adaptiveSp(12f),
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
