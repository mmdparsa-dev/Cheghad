package com.mmdparsadev.cheghad

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Resources
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.mmdparsadev.cheghad.data.models.AlarmEntity
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.CurrencyType
import com.mmdparsadev.cheghad.data.models.PriceDirection
import com.mmdparsadev.cheghad.data.models.TimeRange
import com.mmdparsadev.cheghad.data.repository.UserSettings
import com.mmdparsadev.cheghad.data.update.GitHubRelease
import com.mmdparsadev.cheghad.data.update.UpdateManager
import com.mmdparsadev.cheghad.ui.ConnectivityStatusBanner
import com.mmdparsadev.cheghad.ui.ExpressiveLoadingIndicator
import com.mmdparsadev.cheghad.ui.NewsScreen
import com.mmdparsadev.cheghad.ui.UpdateDialog
import com.mmdparsadev.cheghad.ui.alarms.AlarmsScreen
import com.mmdparsadev.cheghad.ui.alarms.EditAlarmDialog
import com.mmdparsadev.cheghad.ui.calculator.CurrencyCalculatorScreen
import com.mmdparsadev.cheghad.ui.detail.AssetDetailDialog
import com.mmdparsadev.cheghad.ui.home.MarketHomeScreen
import com.mmdparsadev.cheghad.ui.navigation.BottomNavigationBar
import com.mmdparsadev.cheghad.ui.navigation.CheghadDestination
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.settings.SettingsScreen
import com.mmdparsadev.cheghad.ui.technical.TechnicalChartScreen
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.ui.viewmodel.CurrencyUiState
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.formatPriceWithUnit
import com.mmdparsadev.cheghad.utils.getLocalizedTitle
import com.mmdparsadev.cheghad.utils.parseHexColor

@Composable
internal fun CheghadMainHost(
    isTv: Boolean,
    currentScreen: String,
    onScreenSelected: (String) -> Unit,
    uiState: CurrencyUiState,
    userSettings: UserSettings,
    timeRangeOrder: List<TimeRange>,
    selectedItemForDetail: CurrencyItem?,
    selectedAlarmForEdit: AlarmEntity?,
    availableUpdateRelease: GitHubRelease?,
    onRefreshData: () -> Unit,
    onFetchHistory: (CurrencyItem, TimeRange) -> Unit,
    onDismissItemDetail: () -> Unit,
    onOpenTechnicalChart: (CurrencyItem) -> Unit,
    onSaveNewAlarm: (CurrencyItem, Double, Boolean) -> Unit,
    onDismissAlarmEdit: () -> Unit,
    onUpdateAlarm: (AlarmEntity) -> Unit,
    contentRenderer: @Composable (PaddingValues) -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    if (isTv) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column {
                    ConnectivityStatusBanner(uiState = uiState)
                    AnimatedVisibility(
                        visible = currentScreen != "technical_chart",
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                BottomNavigationBar(
                                    currentScreen = currentScreen,
                                    onScreenSelected = onScreenSelected
                                )
                            }
                            val tvRefreshFocus = rememberTvFocusState(
                                isTv = true,
                                focusedScale = 1.06f,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                                    alpha = 0.5f
                                )
                            )
                            Surface(
                                onClick = onRefreshData,
                                interactionSource = tvRefreshFocus.interactionSource,
                                shape = RoundedCornerShape(24.dp),
                                color = if (tvRefreshFocus.isFocused) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp,
                                border = BorderStroke(
                                    tvRefreshFocus.borderWidth,
                                    tvRefreshFocus.borderColor
                                ),
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .height(44.dp)
                                    .scale(tvRefreshFocus.scale)
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = 14.dp,
                                        vertical = 8.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (uiState.isLoading) {
                                        ExpressiveLoadingIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = MaterialTheme.colorScheme.primary,
                                            isRefreshing = true
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = stringResource(R.string.button_refresh),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    val refreshText = stringResource(R.string.button_refresh)
                                    Text(
                                        text = refreshText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontFamily = getFontFamilyForText(refreshText)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            contentRenderer(innerPadding)
        }
    } else {
        NavigationSuiteScaffold(
            navigationSuiteItems = {
                CheghadDestination.entries.forEach { destination ->
                    item(
                        icon = {
                            Icon(
                                destination.icon,
                                contentDescription = stringResource(destination.labelRes)
                            )
                        },
                        label = {
                            val labelText = stringResource(destination.labelRes)
                            Text(
                                text = labelText,
                                fontSize = 12.sp,
                                fontFamily = getFontFamilyForText(labelText)
                            )
                        },
                        selected = currentScreen == destination.id,
                        onClick = {
                            HapticUtils.vibrate(context, HapticType.LIGHT)
                            onScreenSelected(destination.id)
                        }
                    )
                }
            },
            layoutType = if (currentScreen == "technical_chart") NavigationSuiteType.None else NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(
                currentWindowAdaptiveInfoV2()
            ),
            containerColor = MaterialTheme.colorScheme.background,
            navigationSuiteColors = NavigationSuiteDefaults.colors(
                navigationBarContainerColor = MaterialTheme.colorScheme.surface,
                navigationRailContainerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    if (currentScreen != "technical_chart") {
                        ConnectivityStatusBanner(uiState = uiState)
                    }
                }
            ) { innerPadding ->
                contentRenderer(innerPadding)
            }
        }
    }

    selectedItemForDetail?.let { item ->
        AssetDetailDialog(
            item = item,
            timeRangeOrder = timeRangeOrder,
            historyPoints = uiState.historyPoints[item.symbol] ?: emptyList(),
            historyTimestamps = uiState.historyTimestamps[item.symbol] ?: emptyList(),
            isHistoryLoading = uiState.isHistoryLoading,
            calendarType = userSettings.calendarType,
            colorSchemeMode = userSettings.colorSchemeMode,
            digitType = userSettings.digitType,
            onFetchHistory = { range -> onFetchHistory(item, range) },
            onDismiss = onDismissItemDetail,
            onOpenTechnicalChart = {
                onDismissItemDetail()
                onOpenTechnicalChart(item)
            },
            onSaveAlarm = { price, isAbove ->
                onSaveNewAlarm(item, price, isAbove)
                onDismissItemDetail()
                Toast.makeText(
                    context,
                    resources.getString(R.string.alarm_created_success),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    selectedAlarmForEdit?.let { alarm ->
        EditAlarmDialog(
            alarm = alarm,
            digitType = userSettings.digitType,
            onDismiss = onDismissAlarmEdit,
            onSaveAlarm = { updatedAlarm ->
                onUpdateAlarm(updatedAlarm)
                onDismissAlarmEdit()
                Toast.makeText(
                    context,
                    resources.getString(R.string.toast_settings_saved),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    if (BuildConfig.ENABLE_SELF_UPDATE) {
        availableUpdateRelease?.let { release ->
            UpdateDialog(
                release = release,
                digitType = userSettings.digitType,
                onDismiss = { UpdateManager.setPendingUpdate(null) }
            )
        }
    }
}

@Composable
internal fun CheghadAppContent(
    currentScreen: String,
    innerPadding: PaddingValues,
    uiState: CurrencyUiState,
    userSettings: UserSettings,
    homeScrollState: LazyListState,
    homeItemSymbols: List<String>,
    isEditingHome: Boolean,
    onToggleEditHome: () -> Unit,
    bottomListSortOrder: String,
    onSortOrderSelected: (String) -> Unit,
    isEditingCustomSort: Boolean,
    onToggleEditCustomSort: () -> Unit,
    marketCustomOrder: List<String>,
    onMarketCustomOrderChanged: (List<String>) -> Unit,
    onPersistCustomOrder: (List<String>) -> Unit,
    onHomeSymbolsChanged: (List<String>) -> Unit,
    onRefresh: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onAssetClick: (CurrencyItem) -> Unit,
    onAssetHide: (String) -> Unit,
    onFetchNews: () -> Unit,
    disabledNewsCategories: Set<String>,
    disabledNewsAgencies: Set<String>,
    bookmarkedNewsIds: Set<String>,
    onToggleNewsBookmark: (String) -> Unit,
    onOpenAgenciesSettings: () -> Unit,
    onLanguageSelected: (String) -> Unit,
    onThemeSelected: (String) -> Unit,
    onCalendarSelected: (String) -> Unit,
    onColorSchemeSelected: (String) -> Unit,
    onColorSeedSelected: (String) -> Unit,
    onDigitTypeSelected: (String) -> Unit,
    timeRangeOrder: List<TimeRange>,
    onTimeRangeOrderChanged: (List<TimeRange>) -> Unit,
    onDisabledNewsCategoriesChanged: (Set<String>) -> Unit,
    onDisabledNewsAgenciesChanged: (Set<String>) -> Unit,
    showAgenciesSheet: Boolean,
    onShowAgenciesSheetChanged: (Boolean) -> Unit,
    isCheckingUpdatesManually: Boolean,
    onCheckForUpdates: () -> Unit,
    onDownloadBetaVersionsChanged: (Boolean) -> Unit,
    onLockscreenWidgetCurrencySelected: (String) -> Unit,
    onLockscreenWidgetThemeSelected: (String) -> Unit,
    onCandleBullishColorSelected: (String) -> Unit,
    onCandleBearishColorSelected: (String) -> Unit,
    onAssetClickActionSelected: (String) -> Unit,
    onLiveNotificationEnabledChanged: (Boolean) -> Unit = {},
    onLiveNotificationCurrencySelected: (String) -> Unit = {},
    onLiveNotificationIntervalChanged: (Int) -> Unit = {},
    onLiveNotificationShowOnLockscreenChanged: (Boolean) -> Unit = {},
    onRefreshLiveNotification: () -> Unit = {},
    onAutoRefreshEnabledChanged: (Boolean) -> Unit = {},
    onAutoRefreshForegroundSecondsChanged: (Int) -> Unit = {},
    onAutoRefreshBackgroundMinutesChanged: (Int) -> Unit = {},
    selectedTechnicalAsset: CurrencyItem?,
    selectedTechnicalSymbol: String?,
    onBackFromTechnical: () -> Unit,
    onDeleteAlarm: (AlarmEntity) -> Unit,
    onEditAlarm: (AlarmEntity) -> Unit,
    onOpenTechnicalChart: () -> Unit
) {
    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            val screenOrder =
                listOf("home", "calculator", "news", "portfolio", "settings", "technical_chart")
            val initialIndex = screenOrder.indexOf(initialState)
            val targetIndex = screenOrder.indexOf(targetState)
            val emphasizedEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

            if (targetIndex > initialIndex) {
                (slideInHorizontally(
                    tween(
                        300,
                        easing = emphasizedEasing
                    )
                ) { (it * 0.1f).toInt() } + fadeIn(tween(300)))
                    .togetherWith(
                        slideOutHorizontally(
                            tween(
                                300,
                                easing = emphasizedEasing
                            )
                        ) { -(it * 0.1f).toInt() } + fadeOut(tween(150)))
            } else {
                (slideInHorizontally(
                    tween(
                        300,
                        easing = emphasizedEasing
                    )
                ) { -(it * 0.1f).toInt() } + fadeIn(tween(300)))
                    .togetherWith(
                        slideOutHorizontally(
                            tween(
                                300,
                                easing = emphasizedEasing
                            )
                        ) { (it * 0.1f).toInt() } + fadeOut(tween(150)))
            }
        },
        label = "ScreenTransition"
    ) { screen ->
        when (screen) {
            "home" -> MarketHomeScreen(
                uiState = uiState,
                innerPadding = innerPadding,
                homeScrollState = homeScrollState,
                homeItemSymbols = homeItemSymbols,
                isEditingHome = isEditingHome,
                onToggleEditHome = onToggleEditHome,
                calendarType = userSettings.calendarType,
                colorSchemeMode = userSettings.colorSchemeMode,
                digitType = userSettings.digitType,
                bottomListSortOrder = bottomListSortOrder,
                onSortOrderSelected = onSortOrderSelected,
                isEditingCustomSort = isEditingCustomSort,
                onToggleEditCustomSort = onToggleEditCustomSort,
                marketCustomOrder = marketCustomOrder,
                onMarketCustomOrderChanged = onMarketCustomOrderChanged,
                onPersistCustomOrder = onPersistCustomOrder,
                onHomeSymbolsChanged = onHomeSymbolsChanged,
                onRefresh = onRefresh,
                onCategorySelected = onCategorySelected,
                onAssetClick = onAssetClick,
                onAssetHide = onAssetHide
            )

            "news" -> NewsScreen(
                innerPadding = innerPadding,
                digitType = userSettings.digitType,
                newsArticles = uiState.newsArticles,
                isRefreshing = uiState.isNewsLoading,
                onRefresh = onFetchNews,
                disabledCategories = disabledNewsCategories,
                disabledAgencies = disabledNewsAgencies,
                newsEnabled = userSettings.newsEnabled,
                bookmarkedIds = bookmarkedNewsIds,
                onToggleBookmark = onToggleNewsBookmark,
                onOpenAgenciesSettings = onOpenAgenciesSettings
            )

            "calculator" -> CurrencyCalculatorScreen(
                items = uiState.items,
                digitType = userSettings.digitType,
                innerPadding = innerPadding
            )

            "settings" -> SettingsScreen(
                innerPadding = innerPadding,
                onLanguageSelected = onLanguageSelected,
                appThemeMode = userSettings.themeMode,
                onThemeSelected = onThemeSelected,
                calendarType = userSettings.calendarType,
                onCalendarSelected = onCalendarSelected,
                colorSchemeMode = userSettings.colorSchemeMode,
                onColorSchemeSelected = onColorSchemeSelected,
                colorSeedName = userSettings.colorSeed,
                onColorSeedSelected = onColorSeedSelected,
                digitType = userSettings.digitType,
                onDigitTypeSelected = onDigitTypeSelected,
                timeRangeOrder = timeRangeOrder,
                onTimeRangeOrderChanged = onTimeRangeOrderChanged,
                disabledNewsCategories = disabledNewsCategories,
                onDisabledNewsCategoriesChanged = onDisabledNewsCategoriesChanged,
                disabledNewsAgencies = disabledNewsAgencies,
                onDisabledNewsAgenciesChanged = onDisabledNewsAgenciesChanged,
                showAgenciesSheet = showAgenciesSheet,
                onShowAgenciesSheetChanged = onShowAgenciesSheetChanged,
                isCheckingUpdates = isCheckingUpdatesManually,
                onCheckForUpdates = onCheckForUpdates,
                downloadBetaVersions = userSettings.downloadBetaVersions,
                onDownloadBetaVersionsChanged = onDownloadBetaVersionsChanged,
                lockscreenWidgetCurrencyId = userSettings.lockscreenWidgetCurrencyId,
                onLockscreenWidgetCurrencySelected = onLockscreenWidgetCurrencySelected,
                lockscreenWidgetTheme = userSettings.lockscreenWidgetTheme,
                onLockscreenWidgetThemeSelected = onLockscreenWidgetThemeSelected,
                candleBullishColor = userSettings.candleBullishColor,
                onCandleBullishColorSelected = onCandleBullishColorSelected,
                candleBearishColor = userSettings.candleBearishColor,
                onCandleBearishColorSelected = onCandleBearishColorSelected,
                assetClickAction = userSettings.assetClickAction,
                onAssetClickActionSelected = onAssetClickActionSelected,
                liveNotificationEnabled = userSettings.liveNotificationEnabled,
                onLiveNotificationEnabledChanged = onLiveNotificationEnabledChanged,
                liveNotificationCurrencySymbol = userSettings.liveNotificationCurrencySymbol,
                onLiveNotificationCurrencySelected = onLiveNotificationCurrencySelected,
                liveNotificationIntervalMinutes = userSettings.liveNotificationIntervalMinutes,
                onLiveNotificationIntervalChanged = onLiveNotificationIntervalChanged,
                liveNotificationShowOnLockscreen = userSettings.liveNotificationShowOnLockscreen,
                onLiveNotificationShowOnLockscreenChanged = onLiveNotificationShowOnLockscreenChanged,
                onRefreshLiveNotification = onRefreshLiveNotification,
                autoRefreshEnabled = userSettings.autoRefreshEnabled,
                onAutoRefreshEnabledChanged = onAutoRefreshEnabledChanged,
                autoRefreshForegroundSeconds = userSettings.autoRefreshForegroundSeconds,
                onAutoRefreshForegroundSecondsChanged = onAutoRefreshForegroundSecondsChanged,
                autoRefreshBackgroundMinutes = userSettings.autoRefreshBackgroundMinutes,
                onAutoRefreshBackgroundMinutesChanged = onAutoRefreshBackgroundMinutesChanged,
                allCurrencies = uiState.items
            )

            "technical_chart" -> {
                val fallback = uiState.items.firstOrNull() ?: CurrencyItem(
                    id = "1",
                    symbol = "USD",
                    title = "US Dollar",
                    currentPrice = 0.0,
                    previousPrice = 0.0,
                    changeAmount = 0.0,
                    changePercentage = 0.0,
                    priceDirection = PriceDirection.Unchanged,
                    lastUpdatedTimestamp = System.currentTimeMillis(),
                    iconUrl = "",
                    category = CurrencyType.Currency
                )
                val resolvedTechnicalAsset = selectedTechnicalAsset
                    ?: selectedTechnicalSymbol?.let { sym -> uiState.items.find { it.symbol == sym } }
                    ?: fallback
                TechnicalChartScreen(
                    initialCurrency = resolvedTechnicalAsset,
                    allCurrencies = uiState.items,
                    digitType = userSettings.digitType,
                    calendarType = userSettings.calendarType,
                    bullishColor = parseHexColor(
                        userSettings.candleBullishColor,
                        Color(0xFF00C853)
                    ),
                    bearishColor = parseHexColor(
                        userSettings.candleBearishColor,
                        Color(0xFFFF3D00)
                    ),
                    onBack = onBackFromTechnical
                )
            }

            else -> AlarmsScreen(
                alarms = uiState.alarms,
                innerPadding = innerPadding,
                digitType = userSettings.digitType,
                onDeleteAlarm = onDeleteAlarm,
                onEditAlarm = onEditAlarm,
                onOpenTechnicalChart = onOpenTechnicalChart
            )
        }
    }
}

internal fun showTriggeredAlarmNotification(
    context: Context,
    resources: Resources,
    alarm: AlarmEntity,
    currentPrice: Double
) {
    val directionText = resources.getString(
        if (alarm.isAbove) R.string.alarm_direction_above else R.string.alarm_direction_below
    )
    val digitType = if (resources.configuration.locales[0]?.language == "en") "en" else "fa"
    val targetStr = formatPriceWithUnit(context, alarm.targetPrice, alarm.symbol, digitType)
    val currentStr = formatPriceWithUnit(context, currentPrice, alarm.symbol, digitType)
    val message = resources.getString(
        R.string.alarm_triggered_message,
        getLocalizedTitle(alarm.symbol, alarm.title),
        alarm.symbol,
        directionText,
        targetStr,
        currentStr
    )

    val canNotify = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

    if (canNotify) {
        try {
            val channelId = "price_alerts_channel"
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId,
                    resources.getString(R.string.nav_portfolio),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = resources.getString(R.string.alerts_subtitle)
                }
                notificationManager.createNotificationChannel(channel)
            }

            val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(resources.getString(R.string.alarm_triggered_title))
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            notificationManager.notify(alarm.id.toInt(), notification)
        } catch (_: Exception) {
        }
    }

    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
}
