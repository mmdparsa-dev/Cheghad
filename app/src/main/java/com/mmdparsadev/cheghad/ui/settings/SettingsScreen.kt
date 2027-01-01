package com.mmdparsadev.cheghad.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.api.ProxyConfig
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.TimeRange
import com.mmdparsadev.cheghad.ui.ExpressiveConnectedButtonGroup
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.AppThemeColor
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.getLocalizedTitle

@Composable
fun SettingsScreen(
    innerPadding: PaddingValues,
    onLanguageSelected: (String) -> Unit,
    appThemeMode: String,
    onThemeSelected: (String) -> Unit,
    calendarType: String = "jalali",
    onCalendarSelected: (String) -> Unit = {},
    colorSchemeMode: String = "standard",
    onColorSchemeSelected: (String) -> Unit = {},
    colorSeedName: String = "DEFAULT",
    onColorSeedSelected: (String) -> Unit = {},
    digitType: String = "fa",
    onDigitTypeSelected: (String) -> Unit = {},
    timeRangeOrder: List<TimeRange>,
    onTimeRangeOrderChanged: (List<TimeRange>) -> Unit,
    disabledNewsCategories: Set<String> = emptySet(),
    onDisabledNewsCategoriesChanged: (Set<String>) -> Unit = {},
    disabledNewsAgencies: Set<String> = emptySet(),
    onDisabledNewsAgenciesChanged: (Set<String>) -> Unit = {},
    showAgenciesSheet: Boolean = false,
    onShowAgenciesSheetChanged: (Boolean) -> Unit = {},
    isCheckingUpdates: Boolean = false,
    onCheckForUpdates: () -> Unit = {},
    downloadBetaVersions: Boolean = false,
    onDownloadBetaVersionsChanged: (Boolean) -> Unit = {},
    lockscreenWidgetCurrencyId: String = "USD",
    onLockscreenWidgetCurrencySelected: (String) -> Unit = {},
    lockscreenWidgetTheme: String = "glassy",
    onLockscreenWidgetThemeSelected: (String) -> Unit = {},
    candleBullishColor: String = "#00C853",
    onCandleBullishColorSelected: (String) -> Unit = {},
    candleBearishColor: String = "#FF3D00",
    onCandleBearishColorSelected: (String) -> Unit = {},
    assetClickAction: String = "simple",
    onAssetClickActionSelected: (String) -> Unit = {},
    liveNotificationEnabled: Boolean = false,
    onLiveNotificationEnabledChanged: (Boolean) -> Unit = {},
    liveNotificationCurrencySymbol: String = "USD",
    onLiveNotificationCurrencySelected: (String) -> Unit = {},
    liveNotificationShowOnLockscreen: Boolean = true,
    onLiveNotificationShowOnLockscreenChanged: (Boolean) -> Unit = {},
    onRefreshLiveNotification: () -> Unit = {},
    autoRefreshEnabled: Boolean = true,
    onAutoRefreshEnabledChanged: (Boolean) -> Unit = {},
    autoRefreshForegroundSeconds: Int = 180,
    onAutoRefreshForegroundSecondsChanged: (Int) -> Unit = {},
    autoRefreshBackgroundMinutes: Int = 15,
    onAutoRefreshBackgroundMinutesChanged: (Int) -> Unit = {},
    proxyConfig: ProxyConfig = ProxyConfig(),
    onProxyConfigChanged: (ProxyConfig) -> Unit = {},
    allCurrencies: List<CurrencyItem> = emptyList()
) {
    val isTv = isTvDevice()

    var showCustomColorDialog by remember { mutableStateOf(false) }
    var isTargetBullish by remember { mutableStateOf(true) }
    var customHexInput by remember { mutableStateOf("") }

    if (showCustomColorDialog) {
        CustomCandleColorDialog(
            isTargetBullish = isTargetBullish,
            initialHex = customHexInput,
            onConfirm = { finalHex ->
                if (isTargetBullish) onCandleBullishColorSelected(finalHex) else onCandleBearishColorSelected(
                    finalHex
                )
                showCustomColorDialog = false
            },
            onDismiss = { showCustomColorDialog = false }
        )
    }

    if (showAgenciesSheet) {
        NewsAgenciesBottomSheet(
            disabledNewsAgencies = disabledNewsAgencies,
            onDisabledNewsAgenciesChanged = onDisabledNewsAgenciesChanged,
            onDismiss = { onShowAgenciesSheetChanged(false) }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isTv) Modifier
                        .widthIn(max = 880.dp)
                        .padding(horizontal = 32.dp)
                    else Modifier.padding(horizontal = adaptiveDp(16f))
                )
        ) {
            Spacer(modifier = Modifier.height(adaptiveDp(12f)))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(adaptiveDp(44f))
                        .clip(RoundedCornerShape(adaptiveDp(12f)))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(adaptiveDp(24f))
                    )
                }
                Spacer(modifier = Modifier.width(adaptiveDp(14f)))
                Column {
                    Text(
                        text = stringResource(R.string.settings_title),
                        fontSize = adaptiveSp(22f),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        fontSize = adaptiveSp(12f),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(adaptiveDp(20f)))

            val currentLocales = AppCompatDelegate.getApplicationLocales()
            val fallbackLang = LocalLocale.current.platformLocale.language
            val resolvedLang = if (!currentLocales.isEmpty) {
                currentLocales.get(0)?.language ?: fallbackLang
            } else {
                fallbackLang
            }
            val currentLang = if (resolvedLang == "en") "en" else "fa"
            SegmentedSettingsCard(
                title = stringResource(R.string.language),
                icon = Icons.Default.Translate,
                options = listOf("fa" to R.string.persian, "en" to R.string.english),
                selectedOption = currentLang,
                onOptionSelected = onLanguageSelected
            )

            Spacer(modifier = Modifier.height(adaptiveDp(16f)))

            SegmentedSettingsCard(
                title = stringResource(R.string.digits_system_title),
                icon = Icons.Default.FormatListNumbered,
                options = listOf(
                    "fa" to R.string.digits_fa,
                    "en" to R.string.digits_en,
                    "ar" to R.string.digits_ar
                ),
                selectedOption = digitType,
                onOptionSelected = onDigitTypeSelected
            )

            Spacer(modifier = Modifier.height(adaptiveDp(16f)))

            SegmentedSettingsCard(
                title = stringResource(R.string.calendar_title),
                icon = Icons.Default.DateRange,
                options = listOf(
                    "jalali" to R.string.calendar_jalali,
                    "gregorian" to R.string.calendar_gregorian
                ),
                selectedOption = calendarType,
                onOptionSelected = onCalendarSelected
            )

            Spacer(modifier = Modifier.height(adaptiveDp(16f)))

            SegmentedSettingsCard(
                title = stringResource(R.string.trend_color_title),
                icon = Icons.Default.Palette,
                options = listOf(
                    "standard" to R.string.trend_color_standard,
                    "inverted" to R.string.trend_color_inverted
                ),
                selectedOption = colorSchemeMode,
                onOptionSelected = onColorSchemeSelected
            )

            Spacer(modifier = Modifier.height(adaptiveDp(16f)))

            SegmentedSettingsCard(
                title = stringResource(R.string.settings_asset_click_title),
                icon = Icons.Default.TouchApp,
                options = listOf(
                    "simple" to R.string.settings_asset_click_simple,
                    "technical" to R.string.settings_asset_click_technical
                ),
                selectedOption = assetClickAction,
                onOptionSelected = onAssetClickActionSelected
            )

            Spacer(modifier = Modifier.height(adaptiveDp(16f)))

            CandleColorSettingsCard(
                candleBullishColor = candleBullishColor,
                onCandleBullishColorSelected = onCandleBullishColorSelected,
                candleBearishColor = candleBearishColor,
                onCandleBearishColorSelected = onCandleBearishColorSelected,
                onOpenCustomColorPicker = { bullish, initialHex ->
                    isTargetBullish = bullish
                    customHexInput = initialHex
                    showCustomColorDialog = true
                }
            )

            Spacer(modifier = Modifier.height(adaptiveDp(16f)))

            SettingsCard(
                title = stringResource(R.string.settings_color_title),
                icon = Icons.Default.Palette
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(adaptiveDp(16f))
                ) {
                    AppThemeColor.entries.forEach { colorOption ->
                        val isSelected = colorOption.name == colorSeedName
                        (val interactionSource, val isFocused, val scale, val borderWidth, val borderColor) = rememberTvFocusState(
                            isTv = isTv,
                            focusedScale = 1.12f,
                            focusedBorderWidth = 3.dp,
                            unfocusedBorderWidth = if (isSelected) adaptiveDp(3f) else adaptiveDp(1f),
                            unfocusedBorderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(
                                alpha = 0.3f
                            )
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .zIndex(if (isFocused) 2f else 0f)
                                .scale(scale)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { onColorSeedSelected(colorOption.name) }
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(adaptiveDp(48f))
                                    .clip(CircleShape)
                                    .background(
                                        if (colorOption == AppThemeColor.DEFAULT) {
                                            Brush.linearGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.primary,
                                                    MaterialTheme.colorScheme.secondary,
                                                    MaterialTheme.colorScheme.tertiary
                                                )
                                            )
                                        } else {
                                            Brush.linearGradient(
                                                listOf(
                                                    colorOption.seedColor,
                                                    colorOption.seedColor
                                                )
                                            )
                                        }
                                    )
                                    .border(
                                        width = borderWidth,
                                        color = borderColor,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(adaptiveDp(24f))
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(adaptiveDp(6f)))
                            Text(
                                text = stringResource(colorOption.stringRes),
                                fontSize = adaptiveSp(10f),
                                fontWeight = if (isSelected || isFocused) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected || isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = 0.7f
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(adaptiveDp(16f)))

            SettingsCard(
                title = stringResource(R.string.theme),
                icon = Icons.Default.BrightnessMedium
            ) {
                val themeOptions = listOf("system", "light", "dark")
                val themeLabels =
                    listOf(R.string.system_default, R.string.light_mode, R.string.dark_mode)
                val themeIcons = listOf(
                    Icons.Default.SettingsSuggest,
                    Icons.Default.LightMode,
                    Icons.Default.DarkMode
                )

                ExpressiveConnectedButtonGroup(
                    itemsCount = themeOptions.size,
                    selectedIndex = themeOptions.indexOf(appThemeMode).coerceAtLeast(0),
                    onSelect = { onThemeSelected(themeOptions[it]) }
                ) { index, isSelected ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = themeIcons[index],
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(adaptiveDp(16f))
                        )
                        Spacer(modifier = Modifier.width(adaptiveDp(6f)))
                        Text(
                            text = stringResource(themeLabels[index]),
                            fontSize = adaptiveSp(12f),
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(adaptiveDp(16f)))

            AutoRefreshSettingsCard(
                enabled = autoRefreshEnabled,
                onEnabledChanged = onAutoRefreshEnabledChanged,
                foregroundIntervalSeconds = autoRefreshForegroundSeconds,
                onForegroundIntervalChanged = onAutoRefreshForegroundSecondsChanged,
                backgroundIntervalMinutes = autoRefreshBackgroundMinutes,
                onBackgroundIntervalChanged = onAutoRefreshBackgroundMinutesChanged,
                digitType = digitType
            )

            Spacer(modifier = Modifier.height(adaptiveDp(16f)))

            ProxySettingsCard(
                config = proxyConfig,
                onConfigChanged = onProxyConfigChanged,
                digitType = digitType
            )

            if (!isTv) {
                Spacer(modifier = Modifier.height(adaptiveDp(16f)))

                LiveNotificationSettingsCard(
                    enabled = liveNotificationEnabled,
                    onEnabledChanged = onLiveNotificationEnabledChanged,
                    selectedCurrencySymbol = liveNotificationCurrencySymbol,
                    onCurrencySelected = onLiveNotificationCurrencySelected,
                    showOnLockscreen = liveNotificationShowOnLockscreen,
                    onShowOnLockscreenChanged = onLiveNotificationShowOnLockscreenChanged,
                    onRefreshNotification = onRefreshLiveNotification,
                    digitType = digitType,
                    allCurrencies = allCurrencies
                )

                Spacer(modifier = Modifier.height(adaptiveDp(16f)))

                SettingsCard(
                    title = stringResource(R.string.settings_lockscreen_widgets_title),
                    icon = Icons.Default.Lock
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.settings_lockscreen_widgets_currency_label),
                            fontSize = adaptiveSp(13f),
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = adaptiveDp(8f))
                        )

                        ExpressiveConnectedButtonGroup(
                            itemsCount = allCurrencies.size,
                            selectedIndex = allCurrencies.indexOfFirst { it.id == lockscreenWidgetCurrencyId }
                                .coerceAtLeast(0),
                            onSelect = { onLockscreenWidgetCurrencySelected(allCurrencies[it].id) },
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

                        Text(
                            text = stringResource(R.string.settings_lockscreen_widgets_theme_label),
                            fontSize = adaptiveSp(13f),
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = adaptiveDp(8f))
                        )

                        val widgetThemeOptions =
                            listOf("glassy", "dark", "light", "trend", "app_color")
                        val widgetThemeLabels = listOf(
                            R.string.widget_theme_glassy,
                            R.string.widget_theme_dark,
                            R.string.widget_theme_light,
                            R.string.widget_theme_trend,
                            R.string.widget_theme_app_color
                        )
                        ExpressiveConnectedButtonGroup(
                            itemsCount = widgetThemeOptions.size,
                            selectedIndex = widgetThemeOptions.indexOf(lockscreenWidgetTheme)
                                .coerceAtLeast(0),
                            onSelect = { onLockscreenWidgetThemeSelected(widgetThemeOptions[it]) }
                        ) { index, isSelected ->
                            Text(
                                text = stringResource(widgetThemeLabels[index]),
                                fontSize = adaptiveSp(11f),
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(adaptiveDp(16f)))

            SettingsCard(
                title = stringResource(R.string.settings_time_ranges),
                subtitle = stringResource(R.string.reorder_ranges_help),
                icon = Icons.Default.Tune
            ) {
                TimeRangeReorderSection(
                    timeRangeOrder = timeRangeOrder,
                    onTimeRangeOrderChanged = onTimeRangeOrderChanged,
                    digitType = digitType
                )
            }

            Spacer(modifier = Modifier.height(adaptiveDp(16f)))

            SettingsNewsAndFooterSection(
                isTv = isTv,
                disabledNewsCategories = disabledNewsCategories,
                onDisabledNewsCategoriesChanged = onDisabledNewsCategoriesChanged,
                onShowAgenciesSheetChanged = onShowAgenciesSheetChanged,
                downloadBetaVersions = downloadBetaVersions,
                onDownloadBetaVersionsChanged = onDownloadBetaVersionsChanged,
                isCheckingUpdates = isCheckingUpdates,
                onCheckForUpdates = onCheckForUpdates
            )

            Spacer(modifier = Modifier.height(adaptiveDp(48f)))
        }
    }
}
