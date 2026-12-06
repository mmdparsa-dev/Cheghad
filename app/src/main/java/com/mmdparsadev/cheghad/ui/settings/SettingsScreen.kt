package com.mmdparsadev.cheghad.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mmdparsadev.cheghad.BuildConfig
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.NewsCategory
import com.mmdparsadev.cheghad.data.models.TimeRange
import com.mmdparsadev.cheghad.ui.ExpressiveConnectedButtonGroup
import com.mmdparsadev.cheghad.ui.components.adaptiveDp
import com.mmdparsadev.cheghad.ui.components.adaptiveSp
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.AppThemeColor
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.getLocalizedTitle

@Composable
fun SettingsCard(
    title: String,
    icon: ImageVector,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(adaptiveDp(28f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = adaptiveDp(2f))
    ) {
        Column(modifier = Modifier.padding(adaptiveDp(16f))) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(adaptiveDp(38f))
                        .clip(RoundedCornerShape(adaptiveDp(10f)))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(adaptiveDp(20f))
                    )
                }
                Spacer(modifier = Modifier.width(adaptiveDp(12f)))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = adaptiveSp(16f),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (subtitle != null) {
                        Spacer(modifier = Modifier.height(adaptiveDp(2f)))
                        Text(
                            text = subtitle,
                            fontSize = adaptiveSp(11f),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(adaptiveDp(14f)))
            content()
        }
    }
}

@Composable
fun SettingsSwitchRow(
    title: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    badgeColor: Color? = null,
    shape: Shape = RoundedCornerShape(adaptiveDp(18f))
) {
    val context = LocalContext.current
    val isTv = isTvDevice()
    val tvFocus = rememberTvFocusState(
        isTv = isTv,
        focusedScale = 1.015f,
        focusedBorderWidth = adaptiveDp(2.5f),
        unfocusedBorderWidth = if (isChecked) adaptiveDp(1.5f) else adaptiveDp(1f),
        unfocusedBorderColor = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    )
    OutlinedCard(
        onClick = {
            HapticUtils.vibrate(context, HapticType.LIGHT)
            onCheckedChange(!isChecked)
        },
        interactionSource = tvFocus.interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (tvFocus.isFocused) 2f else 0f)
            .graphicsLayer {
                scaleX = tvFocus.scale
                scaleY = tvFocus.scale
            },
        shape = shape,
        colors = CardDefaults.outlinedCardColors(
            containerColor = when {
                tvFocus.isFocused -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                isChecked -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(tvFocus.borderWidth, tvFocus.borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = adaptiveDp(16f), vertical = adaptiveDp(12f)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (badgeColor != null) {
                Box(
                    modifier = Modifier
                        .size(adaptiveDp(10f))
                        .clip(CircleShape)
                        .background(badgeColor)
                )
                Spacer(modifier = Modifier.width(adaptiveDp(10f)))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = adaptiveSp(14f),
                    fontWeight = if (isChecked) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isChecked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
                if (description != null) {
                    Spacer(modifier = Modifier.height(adaptiveDp(2f)))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = adaptiveSp(11f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(adaptiveDp(12f)))

            Switch(
                checked = isChecked,
                onCheckedChange = if (isTv) null else {
                    {
                        HapticUtils.vibrate(context, HapticType.LIGHT)
                        onCheckedChange(it)
                    }
                },
                thumbContent = if (isChecked) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize)
                        )
                    }
                } else null,
                colors = SwitchDefaults.colors()
            )
        }
    }
}

@Composable
private fun SegmentedSettingsCard(
    title: String,
    icon: ImageVector,
    options: List<Pair<String, Int>>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    SettingsCard(title = title, icon = icon) {
        ExpressiveConnectedButtonGroup(
            itemsCount = options.size,
            selectedIndex = options.indexOfFirst { it.first == selectedOption }.coerceAtLeast(0),
            onSelect = { onOptionSelected(options[it].first) }
        ) { index, isSelected ->
            Text(
                text = stringResource(options[index].second),
                fontSize = adaptiveSp(12f),
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
            )
        }
    }
}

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
    allCurrencies: List<CurrencyItem> = emptyList()
) {
    val context = LocalContext.current
    val isTv = isTvDevice()

    var showCustomColorDialog by remember { mutableStateOf(false) }
    var isTargetBullish by remember { mutableStateOf(true) }
    var customHexInput by remember { mutableStateOf("") }

    if (showCustomColorDialog) {
        CustomCandleColorDialog(
            isTargetBullish = isTargetBullish,
            initialHex = customHexInput,
            onConfirm = { finalHex ->
                if (isTargetBullish) onCandleBullishColorSelected(finalHex) else onCandleBearishColorSelected(finalHex)
                showCustomColorDialog = false
            },
            onDismiss = { showCustomColorDialog = false }
        )
    }

    if (showAgenciesSheet) {
        NewsAgenciesBottomSheet(
            digitType = digitType,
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
                    if (isTv) Modifier.widthIn(max = 880.dp).padding(horizontal = 32.dp)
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
            val currentLang = if (!currentLocales.isEmpty) currentLocales.get(0)?.language ?: "fa" else "fa"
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
                options = listOf("fa" to R.string.digits_fa, "en" to R.string.digits_en, "ar" to R.string.digits_ar),
                selectedOption = digitType,
                onOptionSelected = onDigitTypeSelected
            )

            Spacer(modifier = Modifier.height(adaptiveDp(16f)))

            SegmentedSettingsCard(
                title = stringResource(R.string.calendar_title),
                icon = Icons.Default.DateRange,
                options = listOf("jalali" to R.string.calendar_jalali, "gregorian" to R.string.calendar_gregorian),
                selectedOption = calendarType,
                onOptionSelected = onCalendarSelected
            )

            Spacer(modifier = Modifier.height(adaptiveDp(16f)))

            SegmentedSettingsCard(
                title = stringResource(R.string.trend_color_title),
                icon = Icons.Default.Palette,
                options = listOf("standard" to R.string.trend_color_standard, "inverted" to R.string.trend_color_inverted),
                selectedOption = colorSchemeMode,
                onOptionSelected = onColorSchemeSelected
            )

            Spacer(modifier = Modifier.height(adaptiveDp(16f)))

            SegmentedSettingsCard(
                title = stringResource(R.string.settings_asset_click_title),
                icon = Icons.Default.TouchApp,
                options = listOf("simple" to R.string.settings_asset_click_simple, "technical" to R.string.settings_asset_click_technical),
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
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onColorSeedSelected(colorOption.name) }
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
                                            Brush.linearGradient(listOf(colorOption.seedColor, colorOption.seedColor))
                                        }
                                    )
                                    .border(
                                        width = if (isSelected) adaptiveDp(3f) else adaptiveDp(1f),
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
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
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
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
                val themeLabels = listOf(R.string.system_default, R.string.light_mode, R.string.dark_mode)
                val themeIcons = listOf(Icons.Default.SettingsSuggest, Icons.Default.LightMode, Icons.Default.DarkMode)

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
                        selectedIndex = allCurrencies.indexOfFirst { it.id == lockscreenWidgetCurrencyId }.coerceAtLeast(0),
                        onSelect = { onLockscreenWidgetCurrencySelected(allCurrencies[it].id) },
                        scrollable = true,
                        height = adaptiveDp(40f),
                        spacing = adaptiveDp(4f)
                    ) { index, isSelected ->
                        val item = allCurrencies[index]
                        val title = getLocalizedTitle(item.symbol, item.title)
                        Text(
                            text = title,
                            fontSize = adaptiveSp(12f),
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontFamily = getFontFamilyForText(title)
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

                    val widgetThemeOptions = listOf("glassy", "dark", "light", "trend", "app_color")
                    val widgetThemeLabels = listOf(
                        R.string.widget_theme_glassy,
                        R.string.widget_theme_dark,
                        R.string.widget_theme_light,
                        R.string.widget_theme_trend,
                        R.string.widget_theme_app_color
                    )
                    ExpressiveConnectedButtonGroup(
                        itemsCount = widgetThemeOptions.size,
                        selectedIndex = widgetThemeOptions.indexOf(lockscreenWidgetTheme).coerceAtLeast(0),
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

            Spacer(modifier = Modifier.height(16.dp))

            SettingsCard(
                title = stringResource(R.string.settings_news_categories_title),
                subtitle = stringResource(R.string.settings_news_categories_subtitle),
                icon = Icons.Default.Category
            ) {
                val categories = listOf(
                    NewsCategory.Economic to R.string.news_category_economic,
                    NewsCategory.CurrencyGold to R.string.news_category_currency,
                    NewsCategory.Bourse to R.string.news_category_bourse,
                    NewsCategory.Crypto to R.string.news_category_crypto,
                    NewsCategory.World to R.string.news_category_world
                )

                categories.forEachIndexed { index, (cat, titleRes) ->
                    val isChecked = !disabledNewsCategories.contains(cat.name)
                    val shape = when (index) {
                        0 -> RoundedCornerShape(topStart = adaptiveDp(18f), topEnd = adaptiveDp(18f), bottomStart = adaptiveDp(4f), bottomEnd = adaptiveDp(4f))
                        categories.lastIndex -> RoundedCornerShape(topStart = adaptiveDp(4f), topEnd = adaptiveDp(4f), bottomStart = adaptiveDp(18f), bottomEnd = adaptiveDp(18f))
                        else -> RoundedCornerShape(adaptiveDp(4f))
                    }
                    SettingsSwitchRow(
                        title = stringResource(titleRes),
                        isChecked = isChecked,
                        shape = shape,
                        onCheckedChange = { checked ->
                            HapticUtils.vibrate(context, HapticType.LIGHT)
                            val newSet = if (checked) disabledNewsCategories - cat.name else disabledNewsCategories + cat.name
                            onDisabledNewsCategoriesChanged(newSet)
                        }
                    )
                    if (index < categories.lastIndex) {
                        Spacer(modifier = Modifier.height(adaptiveDp(3f)))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SettingsCard(
                title = stringResource(R.string.settings_news_agencies_title),
                subtitle = stringResource(R.string.settings_news_agencies_subtitle),
                icon = Icons.Default.Newspaper
            ) {
                val manageAgenciesFocus = rememberTvFocusState(
                    isTv = isTv,
                    focusedScale = 1.02f,
                    focusedBorderWidth = adaptiveDp(2.5f),
                    unfocusedBorderWidth = adaptiveDp(1f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                )
                Surface(
                    onClick = { onShowAgenciesSheetChanged(true) },
                    interactionSource = manageAgenciesFocus.interactionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(manageAgenciesFocus.scale)
                        .clip(RoundedCornerShape(adaptiveDp(24f))),
                    shape = RoundedCornerShape(adaptiveDp(24f)),
                    color = if (manageAgenciesFocus.isFocused) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                    border = BorderStroke(manageAgenciesFocus.borderWidth, manageAgenciesFocus.borderColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = adaptiveDp(16f), vertical = adaptiveDp(12f)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.settings_manage_agencies),
                            fontSize = adaptiveSp(13f),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(adaptiveDp(14f))
                        )
                    }
                }
            }

            if (BuildConfig.ENABLE_SELF_UPDATE) {
                Spacer(modifier = Modifier.height(20.dp))

                SettingsCard(
                    title = stringResource(R.string.settings_update_check_title),
                    subtitle = stringResource(R.string.version_label, BuildConfig.VERSION_NAME),
                    icon = Icons.Default.SystemUpdate
                ) {
                    Column {
                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_update_beta_title),
                            description = stringResource(R.string.settings_update_beta_subtitle),
                            isChecked = downloadBetaVersions,
                            onCheckedChange = onDownloadBetaVersionsChanged
                        )

                        Spacer(modifier = Modifier.height(adaptiveDp(16f)))

                        val checkUpdateFocus = rememberTvFocusState(
                            isTv = isTv,
                            focusedScale = 1.02f,
                            focusedBorderWidth = 2.5.dp,
                            unfocusedBorderWidth = 1.dp,
                            unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        )
                        Surface(
                            onClick = onCheckForUpdates,
                            interactionSource = checkUpdateFocus.interactionSource,
                            modifier = Modifier
                                .fillMaxWidth()
                                .scale(checkUpdateFocus.scale)
                                .clip(RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            color = if (checkUpdateFocus.isFocused) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            border = BorderStroke(checkUpdateFocus.borderWidth, checkUpdateFocus.borderColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isCheckingUpdates) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = if (isCheckingUpdates) stringResource(R.string.settings_update_checking) else stringResource(R.string.settings_update_check_btn),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "چقد • Cheghad",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.app_description),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.version_label, BuildConfig.VERSION_NAME),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            val uriHandler = LocalUriHandler.current

            Spacer(modifier = Modifier.height(adaptiveDp(24f)))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.settings_footer_made_by),
                    fontSize = adaptiveSp(12f),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(adaptiveDp(4f)))
                val githubFocus = rememberTvFocusState(
                    isTv = isTv,
                    focusedScale = 1.08f,
                    focusedBorderWidth = 2.dp,
                    unfocusedBorderWidth = 0.dp,
                    unfocusedBorderColor = Color.Transparent
                )
                Text(
                    text = stringResource(R.string.settings_footer_github),
                    fontSize = adaptiveSp(11f),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = if (githubFocus.isFocused) 1f else 0.8f),
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .scale(githubFocus.scale)
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (githubFocus.isFocused) {
                                Modifier.border(githubFocus.borderWidth, githubFocus.borderColor, RoundedCornerShape(8.dp))
                            } else Modifier
                        )
                        .clickable(
                            interactionSource = githubFocus.interactionSource,
                            indication = ripple(bounded = true)
                        ) {
                            uriHandler.openUri("https://github.com/mmdparsa-dev/Cheghad")
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(adaptiveDp(48f)))
        }
    }
}
