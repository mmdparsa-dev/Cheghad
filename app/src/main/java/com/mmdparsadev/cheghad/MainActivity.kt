package com.mmdparsadev.cheghad

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.os.LocaleListCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.mmdparsadev.cheghad.data.api.ApiClient
import com.mmdparsadev.cheghad.data.database.AppDatabase
import com.mmdparsadev.cheghad.data.models.AlarmEntity
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.CurrencyType
import com.mmdparsadev.cheghad.data.models.NewsCategory
import com.mmdparsadev.cheghad.data.models.PriceDirection
import com.mmdparsadev.cheghad.data.models.TimeRange
import com.mmdparsadev.cheghad.data.repository.AlarmRepository
import com.mmdparsadev.cheghad.data.repository.CurrencyRepository
import com.mmdparsadev.cheghad.data.repository.NewsRepository
import com.mmdparsadev.cheghad.data.repository.SettingsRepository
import com.mmdparsadev.cheghad.data.update.UpdateManager
import com.mmdparsadev.cheghad.data.update.UpdateWorker
import com.mmdparsadev.cheghad.ui.ConnectivityStatusBanner
import com.mmdparsadev.cheghad.ui.ExpressiveLoadingIndicator
import com.mmdparsadev.cheghad.ui.NewsScreen
import com.mmdparsadev.cheghad.ui.UpdateDialog
import com.mmdparsadev.cheghad.ui.alarms.AlarmsScreen
import com.mmdparsadev.cheghad.ui.alarms.EditAlarmDialog
import com.mmdparsadev.cheghad.ui.calculator.CurrencyCalculatorScreen
import com.mmdparsadev.cheghad.ui.components.LocalAdaptiveDpScale
import com.mmdparsadev.cheghad.ui.components.LocalAdaptiveSpScale
import com.mmdparsadev.cheghad.ui.components.computeAdaptiveScales
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.detail.AssetDetailDialog
import com.mmdparsadev.cheghad.ui.home.MarketHomeScreen
import com.mmdparsadev.cheghad.ui.navigation.BottomNavigationBar
import com.mmdparsadev.cheghad.ui.navigation.CheghadDestination
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.settings.SettingsScreen
import com.mmdparsadev.cheghad.ui.technical.TechnicalChartScreen
import com.mmdparsadev.cheghad.ui.theme.AppThemeColor
import com.mmdparsadev.cheghad.ui.theme.MyApplicationTheme
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.ui.viewmodel.CurrencyViewModel
import com.mmdparsadev.cheghad.ui.viewmodel.SettingsViewModel
import com.mmdparsadev.cheghad.ui.welcome.WelcomeScreen
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import com.mmdparsadev.cheghad.utils.parseHexColor
import com.mmdparsadev.cheghad.worker.CurrencySyncWorker
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    companion object {
        var isAppInForeground: Boolean = false
            private set
    }

    override fun onStart() {
        super.onStart()
        isAppInForeground = true
    }

    override fun onStop() {
        super.onStop()
        isAppInForeground = false
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleUpdateIntent(intent)
    }

    private fun handleUpdateIntent(intent: Intent?) {
        if (!BuildConfig.ENABLE_SELF_UPDATE) return
        if (intent?.getBooleanExtra("SHOW_UPDATE_DIALOG", false) == true) {
            val releaseData = intent.getStringExtra("RELEASE_DATA")
            val release = if (!releaseData.isNullOrBlank()) {
                UpdateManager.decodeRelease(releaseData)
            } else {
                UpdateManager.pendingUpdateRelease
            }
            if (release != null) {
                UpdateManager.pendingUpdateRelease = release
            }
        }
    }

    private val viewModel: CurrencyViewModel by viewModels {
        val database = AppDatabase.getDatabase(applicationContext)
        CurrencyViewModel.provideFactory(
            CurrencyRepository(ApiClient.CheghadApiService, database.currencyDao()),
            AlarmRepository(database.alarmDao()),
            applicationContext
        )
    }

    private val settingsViewModel: SettingsViewModel by viewModels {
        SettingsViewModel.provideFactory(SettingsRepository(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setupBackgroundSync()
        handleUpdateIntent(intent)

        splashScreen.setKeepOnScreenCondition {
            !settingsViewModel.settings.value.isLoaded
        }

        val sharedPrefs = getSharedPreferences("app_prefs", MODE_PRIVATE)

        setContent {
            val userSettings by settingsViewModel.settings.collectAsStateWithLifecycle()
            if (!userSettings.isLoaded) return@setContent

            val density = LocalDensity.current
            val containerWidthPx = LocalWindowInfo.current.containerSize.width
            val screenWidthDp = remember(containerWidthPx, density) {
                with(density) { containerWidthPx.toDp().value.toInt() }
            }
            val isTv = isTvDevice()
            val (dpScale, spScale) = remember(screenWidthDp, isTv) {
                computeAdaptiveScales(screenWidthDp, isTv)
            }

            CompositionLocalProvider(
                LocalAdaptiveDpScale provides dpScale,
                LocalAdaptiveSpScale provides spScale
            ) {
                val appThemeMode = userSettings.themeMode
                val calendarType = userSettings.calendarType
                val colorSchemeMode = userSettings.colorSchemeMode
                val digitType = userSettings.digitType
                val colorSeedName = userSettings.colorSeed
                val selectedAppColor = AppThemeColor.entries.find { it.name == colorSeedName } ?: AppThemeColor.DEFAULT

                var isFirstLaunch by rememberSaveable { mutableStateOf(sharedPrefs.getBoolean("first_launch", true)) }
                var currentScreen by rememberSaveable { mutableStateOf("home") }

                val uiState by viewModel.uiState.collectAsState()
                val context = LocalContext.current
                val resources = LocalResources.current
                val latestResources by rememberUpdatedState(resources)
                var isEditingHome by remember { mutableStateOf(false) }
                var isEditingCustomSort by remember { mutableStateOf(false) }
                var marketCustomOrder by remember {
                    mutableStateOf(
                        sharedPrefs.getString("market_custom_order", "")?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()
                    )
                }
                var bottomListSortOrder by remember { mutableStateOf("default") }

                var selectedItemForDetail by remember { mutableStateOf<CurrencyItem?>(null) }
                var selectedAlarmForEdit by remember { mutableStateOf<AlarmEntity?>(null) }
                var selectedTechnicalAsset by remember { mutableStateOf<CurrencyItem?>(null) }
                var selectedTechnicalSymbol by rememberSaveable { mutableStateOf<String?>(null) }

                val openTechnicalChart: (CurrencyItem?) -> Unit = { item ->
                    selectedTechnicalAsset = item
                    selectedTechnicalSymbol = item?.symbol
                    currentScreen = "technical_chart"
                }

                BackHandler(currentScreen == "technical_chart") {
                    currentScreen = "home"
                }

                LaunchedEffect(Unit) {
                    viewModel.triggeredAlarmFlow.collect { (alarm, currentPrice) ->
                        showTriggeredAlarmNotification(context, latestResources, alarm, currentPrice)
                    }
                }

                var homeItemSymbols by remember {
                    mutableStateOf(
                        (sharedPrefs.getString("home_items", "USD,EUR,GOLD,BTC,ETH") ?: "USD,EUR,GOLD,BTC,ETH").split(",")
                    )
                }

                var timeRangeOrder by remember {
                    mutableStateOf(
                        (sharedPrefs.getString("time_range_order", "DAY,WEEK,MONTH,YEAR") ?: "DAY,WEEK,MONTH,YEAR")
                            .split(",")
                            .mapNotNull { id -> TimeRange.entries.find { it.id == id } }
                            .ifEmpty { listOf(TimeRange.DAY, TimeRange.WEEK, TimeRange.MONTH, TimeRange.YEAR) }
                    )
                }

                val defaultDisabledCategories = remember {
                    NewsCategory.entries.filter { it != NewsCategory.All }.map { it.name }.toSet()
                }
                val defaultDisabledAgencies = remember {
                    NewsRepository.AGENCIES.map { it.id }.toSet()
                }

                var disabledNewsCategories by remember {
                    mutableStateOf(
                        (sharedPrefs.getStringSet("disabled_news_categories", defaultDisabledCategories)
                            ?: defaultDisabledCategories).toSet()
                    )
                }

                var disabledNewsAgencies by remember {
                    mutableStateOf(
                        (sharedPrefs.getStringSet("disabled_news_agencies", defaultDisabledAgencies)
                            ?: defaultDisabledAgencies).toSet()
                    )
                }

                var showAgenciesSheet by remember { mutableStateOf(false) }
                val availableUpdateRelease = UpdateManager.pendingUpdateRelease
                var isCheckingUpdatesManually by remember { mutableStateOf(false) }

                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) {}

                LaunchedEffect(Unit) {
                    delay(1500)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    if (BuildConfig.ENABLE_SELF_UPDATE) {
                        UpdateWorker.schedulePeriodicCheck(context)
                        UpdateManager.checkForUpdate(BuildConfig.VERSION_NAME, userSettings.downloadBetaVersions).onSuccess { release ->
                            if (release != null) {
                                UpdateManager.pendingUpdateRelease = release
                            }
                        }
                    }
                }

                LaunchedEffect(currentScreen, userSettings.newsEnabled, disabledNewsAgencies) {
                    if (currentScreen == "news" && userSettings.newsEnabled) {
                        viewModel.fetchNews(disabledNewsAgencies, userSettings.newsEnabled)
                    }
                }

                LaunchedEffect(uiState.showSuccessMessage) {
                    if (uiState.showSuccessMessage) {
                        Toast.makeText(context, resources.getString(R.string.success_updated), Toast.LENGTH_SHORT).show()
                        viewModel.clearSuccessMessage()
                    }
                }

                LaunchedEffect(uiState.errorMessageResId) {
                    uiState.errorMessageResId?.let { errorId ->
                        Toast.makeText(context, resources.getString(errorId), Toast.LENGTH_LONG).show()
                        viewModel.clearErrorMessage()
                    }
                }

                val homeScrollState = rememberLazyListState()
                val coroutineScope = rememberCoroutineScope()

                val handleAssetClick: (CurrencyItem) -> Unit = { item ->
                    if (userSettings.assetClickAction == "technical") {
                        openTechnicalChart(item)
                    } else {
                        selectedItemForDetail = item
                    }
                }

                MyApplicationTheme(
                    themeMode = appThemeMode,
                    seedColor = if (selectedAppColor == AppThemeColor.DEFAULT) null else selectedAppColor.seedColor,
                    animate = false
                ) {
                    if (isFirstLaunch) {
                        WelcomeScreen(
                            onComplete = { langCode, theme ->
                                settingsViewModel.setDigitType(if (langCode == "en") "en" else "fa")
                                settingsViewModel.setThemeMode(theme)
                                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(langCode))
                                sharedPrefs.edit { putBoolean("first_launch", false) }
                                isFirstLaunch = false
                            }
                        )
                    } else {
                        @Composable
                        fun CheghadAppContent(innerPadding: PaddingValues) {
                            AnimatedContent(
                                targetState = currentScreen,
                                transitionSpec = {
                                    val screenOrder = listOf("home", "calculator", "news", "portfolio", "settings", "technical_chart")
                                    val initialIndex = screenOrder.indexOf(initialState)
                                    val targetIndex = screenOrder.indexOf(targetState)
                                    val emphasizedEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

                                    if (targetIndex > initialIndex) {
                                        (slideInHorizontally(tween(300, easing = emphasizedEasing)) { (it * 0.1f).toInt() } + fadeIn(tween(300)))
                                            .togetherWith(slideOutHorizontally(tween(300, easing = emphasizedEasing)) { -(it * 0.1f).toInt() } + fadeOut(tween(150)))
                                    } else {
                                        (slideInHorizontally(tween(300, easing = emphasizedEasing)) { -(it * 0.1f).toInt() } + fadeIn(tween(300)))
                                            .togetherWith(slideOutHorizontally(tween(300, easing = emphasizedEasing)) { (it * 0.1f).toInt() } + fadeOut(tween(150)))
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
                                        onToggleEditHome = { isEditingHome = !isEditingHome },
                                        calendarType = calendarType,
                                        colorSchemeMode = colorSchemeMode,
                                        digitType = digitType,
                                        bottomListSortOrder = bottomListSortOrder,
                                        onSortOrderSelected = { bottomListSortOrder = it },
                                        isEditingCustomSort = isEditingCustomSort,
                                        onToggleEditCustomSort = { isEditingCustomSort = !isEditingCustomSort },
                                        marketCustomOrder = marketCustomOrder,
                                        onMarketCustomOrderChanged = { marketCustomOrder = it },
                                        onPersistCustomOrder = { order ->
                                            sharedPrefs.edit { putString("market_custom_order", order.joinToString(",")) }
                                        },
                                        onHomeSymbolsChanged = { newSymbols ->
                                            homeItemSymbols = newSymbols
                                            sharedPrefs.edit { putString("home_items", newSymbols.joinToString(",")) }
                                        },
                                        onRefresh = { viewModel.refreshData() },
                                        onCategorySelected = { viewModel.setCategory(it) },
                                        onAssetClick = handleAssetClick,
                                        onAssetHide = { viewModel.hideCurrencyForItem(it) }
                                    )
                                    "news" -> NewsScreen(
                                        innerPadding = innerPadding,
                                        digitType = digitType,
                                        newsArticles = uiState.newsArticles,
                                        isRefreshing = uiState.isNewsLoading,
                                        onRefresh = { viewModel.fetchNews(disabledNewsAgencies, userSettings.newsEnabled) },
                                        disabledCategories = disabledNewsCategories,
                                        disabledAgencies = disabledNewsAgencies,
                                        newsEnabled = userSettings.newsEnabled,
                                        onOpenAgenciesSettings = {
                                            settingsViewModel.setNewsEnabled(true)
                                            showAgenciesSheet = true
                                            currentScreen = "settings"
                                        }
                                    )
                                    "calculator" -> CurrencyCalculatorScreen(
                                        items = uiState.items,
                                        digitType = digitType,
                                        innerPadding = innerPadding
                                    )
                                    "settings" -> SettingsScreen(
                                        innerPadding = innerPadding,
                                        onLanguageSelected = { langCode ->
                                            settingsViewModel.setDigitType(if (langCode == "en") "en" else "fa")
                                            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(langCode))
                                        },
                                        appThemeMode = appThemeMode,
                                        onThemeSelected = { settingsViewModel.setThemeMode(it) },
                                        calendarType = calendarType,
                                        onCalendarSelected = { settingsViewModel.setCalendarType(it) },
                                        colorSchemeMode = colorSchemeMode,
                                        onColorSchemeSelected = { settingsViewModel.setColorSchemeMode(it) },
                                        colorSeedName = colorSeedName,
                                        onColorSeedSelected = { settingsViewModel.setColorSeed(it) },
                                        digitType = digitType,
                                        onDigitTypeSelected = { settingsViewModel.setDigitType(it) },
                                        timeRangeOrder = timeRangeOrder,
                                        onTimeRangeOrderChanged = { newOrder ->
                                            timeRangeOrder = newOrder
                                            sharedPrefs.edit { putString("time_range_order", newOrder.joinToString(",") { it.id }) }
                                        },
                                        disabledNewsCategories = disabledNewsCategories,
                                        onDisabledNewsCategoriesChanged = { newSet ->
                                            disabledNewsCategories = newSet
                                            sharedPrefs.edit { putStringSet("disabled_news_categories", newSet) }
                                        },
                                        disabledNewsAgencies = disabledNewsAgencies,
                                        onDisabledNewsAgenciesChanged = { newSet ->
                                            disabledNewsAgencies = newSet
                                            sharedPrefs.edit { putStringSet("disabled_news_agencies", newSet) }
                                            settingsViewModel.setNewsEnabled(newSet.size < NewsRepository.AGENCIES.size)
                                        },
                                        showAgenciesSheet = showAgenciesSheet,
                                        onShowAgenciesSheetChanged = { showAgenciesSheet = it },
                                        isCheckingUpdates = isCheckingUpdatesManually,
                                        onCheckForUpdates = {
                                            if (BuildConfig.ENABLE_SELF_UPDATE) {
                                                isCheckingUpdatesManually = true
                                                coroutineScope.launch {
                                                    val currentVersion = BuildConfig.VERSION_NAME
                                                    val result = UpdateManager.checkForUpdate(currentVersion, userSettings.downloadBetaVersions)
                                                    isCheckingUpdatesManually = false
                                                    result.fold(
                                                        onSuccess = { release ->
                                                            if (release != null) {
                                                                UpdateManager.pendingUpdateRelease = release
                                                            } else {
                                                                Toast.makeText(context, "شما از آخرین نسخه برنامه ($currentVersion) استفاده می‌کنید.", Toast.LENGTH_LONG).show()
                                                            }
                                                        },
                                                        onFailure = {
                                                            Toast.makeText(context, "خطا در برقراری ارتباط با گیت‌هاب", Toast.LENGTH_SHORT).show()
                                                        }
                                                    )
                                                }
                                            }
                                        },
                                        downloadBetaVersions = userSettings.downloadBetaVersions,
                                        onDownloadBetaVersionsChanged = { settingsViewModel.setDownloadBetaVersions(it) },
                                        lockscreenWidgetCurrencyId = userSettings.lockscreenWidgetCurrencyId,
                                        onLockscreenWidgetCurrencySelected = { settingsViewModel.setLockscreenWidgetCurrencyId(it) },
                                        lockscreenWidgetTheme = userSettings.lockscreenWidgetTheme,
                                        onLockscreenWidgetThemeSelected = { settingsViewModel.setLockscreenWidgetTheme(it) },
                                        candleBullishColor = userSettings.candleBullishColor,
                                        onCandleBullishColorSelected = { settingsViewModel.setCandleBullishColor(it) },
                                        candleBearishColor = userSettings.candleBearishColor,
                                        onCandleBearishColorSelected = { settingsViewModel.setCandleBearishColor(it) },
                                        assetClickAction = userSettings.assetClickAction,
                                        onAssetClickActionSelected = { settingsViewModel.setAssetClickAction(it) },
                                        allCurrencies = uiState.items
                                    )
                                    "technical_chart" -> {
                                        val fallback = uiState.items.firstOrNull() ?: CurrencyItem(
                                            id = "1", symbol = "USD", title = "US Dollar", currentPrice = 62000.0,
                                            previousPrice = 61500.0, changeAmount = 500.0, changePercentage = 0.8,
                                            priceDirection = PriceDirection.Up, lastUpdatedTimestamp = System.currentTimeMillis(),
                                            iconUrl = "", category = CurrencyType.Currency
                                        )
                                        val resolvedTechnicalAsset = selectedTechnicalAsset
                                            ?: selectedTechnicalSymbol?.let { sym -> uiState.items.find { it.symbol == sym } }
                                            ?: fallback
                                        TechnicalChartScreen(
                                            initialCurrency = resolvedTechnicalAsset,
                                            allCurrencies = uiState.items,
                                            digitType = digitType,
                                            calendarType = userSettings.calendarType,
                                            bullishColor = parseHexColor(userSettings.candleBullishColor, Color(0xFF00C853)),
                                            bearishColor = parseHexColor(userSettings.candleBearishColor, Color(0xFFFF3D00)),
                                            onBack = { currentScreen = "home" }
                                        )
                                    }
                                    else -> AlarmsScreen(
                                        alarms = uiState.alarms,
                                        innerPadding = innerPadding,
                                        digitType = digitType,
                                        onDeleteAlarm = { viewModel.deleteAlarm(it) },
                                        onEditAlarm = { selectedAlarmForEdit = it },
                                        onOpenTechnicalChart = { openTechnicalChart(uiState.items.firstOrNull()) }
                                    )
                                }
                            }
                        }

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
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(modifier = Modifier.weight(1f)) {
                                                    BottomNavigationBar(currentScreen = currentScreen, onScreenSelected = { currentScreen = it })
                                                }
                                                val tvRefreshFocus = rememberTvFocusState(
                                                    isTv = true,
                                                    focusedScale = 1.06f,
                                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                )
                                                Surface(
                                                    onClick = { viewModel.refreshData() },
                                                    interactionSource = tvRefreshFocus.interactionSource,
                                                    shape = RoundedCornerShape(24.dp),
                                                    color = if (tvRefreshFocus.isFocused) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                                    tonalElevation = 4.dp,
                                                    border = BorderStroke(tvRefreshFocus.borderWidth, tvRefreshFocus.borderColor),
                                                    modifier = Modifier
                                                        .padding(horizontal = 16.dp)
                                                        .height(44.dp)
                                                        .scale(tvRefreshFocus.scale)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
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
                                CheghadAppContent(innerPadding)
                            }
                        } else {
                            NavigationSuiteScaffold(
                                navigationSuiteItems = {
                                    CheghadDestination.entries.forEach { destination ->
                                        item(
                                            icon = { Icon(destination.icon, contentDescription = stringResource(destination.labelRes)) },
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
                                                currentScreen = destination.id
                                            }
                                        )
                                    }
                                },
                                layoutType = if (currentScreen == "technical_chart") NavigationSuiteType.None else NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfo()),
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
                                    CheghadAppContent(innerPadding)
                                }
                            }
                        }
                    }

                    selectedItemForDetail?.let { item ->
                        AssetDetailDialog(
                            item = item,
                            timeRangeOrder = timeRangeOrder,
                            historyPoints = uiState.historyPoints[item.symbol] ?: emptyList(),
                            isHistoryLoading = uiState.isHistoryLoading,
                            calendarType = calendarType,
                            colorSchemeMode = colorSchemeMode,
                            digitType = digitType,
                            onFetchHistory = { range -> viewModel.fetchHistory(item.symbol, range.id, item.currentPrice, item.changePercentage) },
                            onDismiss = { selectedItemForDetail = null },
                            onOpenTechnicalChart = {
                                selectedItemForDetail = null
                                openTechnicalChart(item)
                            },
                            onSaveAlarm = { price, isAbove ->
                                viewModel.addAlarm(
                                    symbol = item.symbol,
                                    title = item.title,
                                    targetPrice = price,
                                    isAbove = isAbove
                                )
                                selectedItemForDetail = null
                                Toast.makeText(context, resources.getString(R.string.alarm_created_success), Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    selectedAlarmForEdit?.let { alarm ->
                        EditAlarmDialog(
                            alarm = alarm,
                            digitType = digitType,
                            onDismiss = { selectedAlarmForEdit = null },
                            onSaveAlarm = { updatedAlarm ->
                                viewModel.updateAlarm(updatedAlarm)
                                selectedAlarmForEdit = null
                                Toast.makeText(context, resources.getString(R.string.toast_settings_saved), Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    if (BuildConfig.ENABLE_SELF_UPDATE) {
                        availableUpdateRelease?.let { release ->
                            UpdateDialog(
                                release = release,
                                digitType = digitType,
                                onDismiss = { UpdateManager.pendingUpdateRelease = null }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun setupBackgroundSync() {
        try {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncRequest = PeriodicWorkRequestBuilder<CurrencySyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
                "CurrencySync",
                ExistingPeriodicWorkPolicy.KEEP,
                syncRequest
            )
        } catch (_: Exception) {
        }
    }
}

private fun showTriggeredAlarmNotification(
    context: Context,
    resources: Resources,
    alarm: AlarmEntity,
    currentPrice: Double
) {
    val directionText = resources.getString(
        if (alarm.isAbove) R.string.alarm_direction_above else R.string.alarm_direction_below
    )
    val message = "قیمت ${alarm.title} (${alarm.symbol}) به $directionText ${alarm.targetPrice} تومان رسید (قیمت فعلی: $currentPrice)"

    try {
        val channelId = "price_alerts_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Price Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for asset price alerts"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(resources.getString(R.string.alarm_triggered_title))
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(alarm.id.toInt(), notification)
    } catch (_: Exception) {
    }

    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
}
