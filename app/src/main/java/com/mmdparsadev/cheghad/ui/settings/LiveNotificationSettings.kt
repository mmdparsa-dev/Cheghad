package com.mmdparsadev.cheghad.ui.settings

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.notifications.LivePriceNotificationManager
import com.mmdparsadev.cheghad.ui.ExpressiveConnectedButtonGroup
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.getLocalizedTitle
import com.mmdparsadev.cheghad.utils.toLocalizedDigits

val LIVE_NOTIFICATION_INTERVAL_OPTIONS = listOf(15, 30, 45, 60, 120)

@Composable
fun LiveNotificationSettingsCard(
    enabled: Boolean,
    onEnabledChanged: (Boolean) -> Unit,
    selectedCurrencySymbol: String,
    onCurrencySelected: (String) -> Unit,
    intervalMinutes: Int,
    onIntervalChanged: (Int) -> Unit,
    showOnLockscreen: Boolean,
    onShowOnLockscreenChanged: (Boolean) -> Unit,
    onRefreshNotification: () -> Unit,
    digitType: String,
    allCurrencies: List<CurrencyItem>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasNotificationPermission by remember {
        mutableStateOf(LivePriceNotificationManager.hasPostNotificationsPermission(context))
    }
    var canPostPromoted by remember {
        mutableStateOf(LivePriceNotificationManager.canPostPromotedNotifications(context))
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPermission =
                    LivePriceNotificationManager.hasPostNotificationsPermission(context)
                canPostPromoted =
                    LivePriceNotificationManager.canPostPromotedNotifications(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
        canPostPromoted = LivePriceNotificationManager.canPostPromotedNotifications(context)
        if (granted) {
            onEnabledChanged(true)
            onRefreshNotification()
        }
    }

    SettingsCard(
        title = stringResource(R.string.settings_live_notification_title),
        icon = Icons.Default.NotificationsActive,
        modifier = modifier
    ) {
        Column {
            SegmentedSwitchListItem(
                title = stringResource(R.string.settings_live_notification_enable),
                description = stringResource(R.string.settings_live_notification_enable_desc),
                isChecked = enabled,
                index = 0,
                count = 1,
                onCheckedChange = { wantEnable ->
                    if (!wantEnable) {
                        onEnabledChanged(false)
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !LivePriceNotificationManager.hasPostNotificationsPermission(context)
                    ) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onEnabledChanged(true)
                    }
                }
            )

            AnimatedVisibility(
                visible = enabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = adaptiveDp(14f))) {
                    if (!hasNotificationPermission &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ) {
                        LiveNotificationWarningBanner(
                            message = stringResource(
                                R.string.settings_live_notification_permission_missing
                            ),
                            actionLabel = stringResource(
                                R.string.settings_live_notification_permission_grant
                            ),
                            onAction = {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        )
                        Spacer(modifier = Modifier.height(adaptiveDp(12f)))
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA && !canPostPromoted) {
                        LiveNotificationWarningBanner(
                            message = stringResource(
                                R.string.settings_live_notification_promotion_warning
                            ),
                            actionLabel = stringResource(
                                R.string.settings_live_notification_promotion_open
                            ),
                            onAction = { openPromotionSettingsSafely(context) }
                        )
                        Spacer(modifier = Modifier.height(adaptiveDp(12f)))
                    }

                    if (allCurrencies.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.settings_live_notification_currency),
                            fontSize = adaptiveSp(13f),
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = adaptiveDp(8f))
                        )

                        val selectedCurrencyIndex =
                            allCurrencies.indexOfFirst { (val id, val symbol) ->
                                symbol.equals(selectedCurrencySymbol, ignoreCase = true) ||
                                        id.equals(selectedCurrencySymbol, ignoreCase = true)
                        }.coerceAtLeast(0)

                        ExpressiveConnectedButtonGroup(
                            itemsCount = allCurrencies.size,
                            selectedIndex = selectedCurrencyIndex,
                            onSelect = { index -> onCurrencySelected(allCurrencies[index].symbol) },
                            scrollable = true,
                            height = adaptiveDp(40f),
                            spacing = adaptiveDp(4f)
                        ) { index, isSelected ->
                            (val symbol, val title1 = title) = allCurrencies[index]
                            val title = getLocalizedTitle(symbol, title1)
                            Text(
                                text = title,
                                fontSize = adaptiveSp(12f),
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                fontFamily = getFontFamilyForText()
                            )
                        }

                        Spacer(modifier = Modifier.height(adaptiveDp(16f)))
                    }

                    Text(
                        text = stringResource(R.string.settings_live_notification_interval),
                        fontSize = adaptiveSp(13f),
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(adaptiveDp(2f)))
                    Text(
                        text = stringResource(R.string.settings_live_notification_interval_note),
                        fontSize = adaptiveSp(11f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = adaptiveDp(8f))
                    )

                    val selectedIntervalIndex =
                        LIVE_NOTIFICATION_INTERVAL_OPTIONS.indexOf(intervalMinutes)
                            .let { if (it >= 0) it else 0 }

                    ExpressiveConnectedButtonGroup(
                        itemsCount = LIVE_NOTIFICATION_INTERVAL_OPTIONS.size,
                        selectedIndex = selectedIntervalIndex,
                        onSelect = { index ->
                            onIntervalChanged(LIVE_NOTIFICATION_INTERVAL_OPTIONS[index])
                        }
                    ) { index, isSelected ->
                        val minutes = LIVE_NOTIFICATION_INTERVAL_OPTIONS[index]
                        val label = stringResource(
                            R.string.settings_live_notification_interval_chip,
                            minutes.toString().toLocalizedDigits(digitType)
                        )
                        Text(
                            text = label,
                            fontSize = adaptiveSp(12f),
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(adaptiveDp(16f)))

                    SegmentedSwitchListItem(
                        title = stringResource(R.string.settings_live_notification_lockscreen),
                        description = stringResource(
                            R.string.settings_live_notification_lockscreen_desc
                        ),
                        isChecked = showOnLockscreen,
                        index = 0,
                        count = 1,
                        onCheckedChange = onShowOnLockscreenChanged
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveNotificationWarningBanner(
    message: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(adaptiveDp(16f)),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
        )
    ) {
        Column(modifier = Modifier.padding(adaptiveDp(12f))) {
            Text(
                text = message,
                fontSize = adaptiveSp(12f),
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.height(adaptiveDp(8f)))
            OutlinedButton(
                onClick = onAction,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(
                    text = actionLabel,
                    fontSize = adaptiveSp(12f),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun openPromotionSettingsSafely(context: Context) {
    try {
        context.startActivity(LivePriceNotificationManager.createPromotionSettingsIntent(context))
    } catch (_: Exception) {
    }
}
