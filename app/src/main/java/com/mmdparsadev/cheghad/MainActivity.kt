package com.mmdparsadev.cheghad

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.os.LocaleListCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mmdparsadev.cheghad.data.api.ApiClient
import com.mmdparsadev.cheghad.data.api.NetworkProxyManager
import com.mmdparsadev.cheghad.data.database.AppDatabase
import com.mmdparsadev.cheghad.data.models.AlarmEntity
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.NewsCategory
import com.mmdparsadev.cheghad.data.models.TimeRange
import com.mmdparsadev.cheghad.data.repository.AlarmRepository
import com.mmdparsadev.cheghad.data.repository.CurrencyRepository
import com.mmdparsadev.cheghad.data.repository.NewsRepository
import com.mmdparsadev.cheghad.data.repository.SettingsRepository
import com.mmdparsadev.cheghad.data.update.UpdateManager
import com.mmdparsadev.cheghad.data.update.UpdateWorker
import com.mmdparsadev.cheghad.notifications.LivePriceNotificationManager
import com.mmdparsadev.cheghad.ui.components.LocalAdaptiveDpScale
import com.mmdparsadev.cheghad.ui.components.LocalAdaptiveSpScale
import com.mmdparsadev.cheghad.ui.components.computeAdaptiveScales
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.theme.AppThemeColor
import com.mmdparsadev.cheghad.ui.theme.MyApplicationTheme
import com.mmdparsadev.cheghad.ui.viewmodel.CurrencyViewModel
import com.mmdparsadev.cheghad.ui.viewmodel.SettingsViewModel
import com.mmdparsadev.cheghad.ui.welcome.WelcomeScreen
import com.mmdparsadev.cheghad.utils.getLocalizedTitle
import com.mmdparsadev.cheghad.worker.BackgroundSyncScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : AppCompatActivity() {

    companion object {
        @Volatile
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
                UpdateManager.pendingUpdateRelease.value
            }
            if (release != null) {
                UpdateManager.setPendingUpdate(release)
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
        // Load persisted proxy settings before ViewModels kick off initial network requests.
        NetworkProxyManager.ensureInitialized(applicationContext)
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleUpdateIntent(intent)

        splashScreen.setKeepOnScreenCondition {
            !settingsViewModel.settings.value.isLoaded
        }

        val sharedPrefs = getSharedPreferences("app_prefs", MODE_PRIVATE)

        setContent {
            val userSettings by settingsViewModel.settings.collectAsStateWithLifecycle()
            if (!userSettings.isLoaded) return@setContent

            LaunchedEffect(userSettings.proxyConfig) {
                NetworkProxyManager.updateConfig(userSettings.proxyConfig, applicationContext)
            }

            LaunchedEffect(true) {
                BackgroundSyncScheduler.syncSchedule(
                    applicationContext,
                    userSettings.autoRefreshEnabled,
                    userSettings.autoRefreshBackgroundMinutes,
                    replaceExisting = false
                )
                LivePriceNotificationManager.syncSchedule(
                    applicationContext,
                    userSettings,
                    replaceExisting = false
                )
                if (userSettings.liveNotificationEnabled) {
                    LivePriceNotificationManager.refreshFromCacheOrScheduleFetch(applicationContext)
                }
            }

            val density = LocalDensity.current
            val containerWidthPx = LocalWindowInfo.current.containerSize.width
            val screenWidthDp = remember(containerWidthPx, density) {
                with(density) { containerWidthPx.toDp().value.toInt() }
            }
            val isTv = isTvDevice()
            val [dpScale, spScale] = remember(screenWidthDp, isTv) {
                computeAdaptiveScales(screenWidthDp, isTv)
            }

            CompositionLocalProvider(
                LocalAdaptiveDpScale provides dpScale,
                LocalAdaptiveSpScale provides spScale
            ) {
                val selectedAppColor =
                    AppThemeColor.entries.find { it.name == userSettings.colorSeed }
                        ?: AppThemeColor.DEFAULT

                var isFirstLaunch by rememberSaveable {
                    mutableStateOf(
                        sharedPrefs.getBoolean(
                            "first_launch",
                            true
                        )
                    )
                }
                var currentScreen by rememberSaveable { mutableStateOf("home") }

                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val availableUpdateRelease by UpdateManager.pendingUpdateRelease.collectAsStateWithLifecycle()
                val context = LocalContext.current
                val resources = LocalResources.current
                val latestResources by rememberUpdatedState(resources)

                var isEditingHome by remember { mutableStateOf(false) }
                var isEditingCustomSort by remember { mutableStateOf(false) }
                var marketCustomOrder by remember {
                    mutableStateOf(
                        sharedPrefs.getString("market_custom_order", "")?.split(",")
                            ?.filter { it.isNotEmpty() } ?: emptyList()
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
                    viewModel.triggeredAlarmFlow.collect { [alarm, currentPrice] ->
                        showTriggeredAlarmNotification(
                            context,
                            latestResources,
                            alarm,
                            currentPrice
                        )
                    }
                }

                var homeItemSymbols by remember {
                    mutableStateOf(
                        (sharedPrefs.getString("home_items", "USD,EUR,GOLD,BTC,ETH")
                            ?: "USD,EUR,GOLD,BTC,ETH").split(",")
                    )
                }

                var timeRangeOrder by remember {
                    mutableStateOf(
                        (sharedPrefs.getString("time_range_order", "DAY,WEEK,MONTH,YEAR")
                            ?: "DAY,WEEK,MONTH,YEAR")
                            .split(",")
                            .mapNotNull { id -> TimeRange.entries.find { it.id == id } }
                            .ifEmpty {
                                listOf(
                                    TimeRange.DAY,
                                    TimeRange.WEEK,
                                    TimeRange.MONTH,
                                    TimeRange.YEAR
                                )
                            }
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
                        (sharedPrefs.getStringSet(
                            "disabled_news_categories",
                            defaultDisabledCategories
                        )
                            ?: defaultDisabledCategories).toSet()
                    )
                }

                var disabledNewsAgencies by remember {
                    mutableStateOf(
                        (sharedPrefs.getStringSet("disabled_news_agencies", defaultDisabledAgencies)
                            ?: defaultDisabledAgencies).toSet()
                    )
                }

                var bookmarkedNewsIds by remember {
                    mutableStateOf(
                        (sharedPrefs.getStringSet("bookmarked_news_ids", emptySet())
                            ?: emptySet()).toSet()
                    )
                }

                var showAgenciesSheet by remember { mutableStateOf(false) }
                var isCheckingUpdatesManually by remember { mutableStateOf(false) }

                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) {}

                LaunchedEffect(Unit) {
                    delay(1500.milliseconds)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    if (BuildConfig.ENABLE_SELF_UPDATE) {
                        UpdateWorker.schedulePeriodicCheck(context)
                        UpdateManager.checkForUpdate(
                            BuildConfig.VERSION_NAME,
                            userSettings.downloadBetaVersions
                        ).onSuccess { release ->
                            if (release != null) {
                                UpdateManager.setPendingUpdate(release)
                            }
                        }
                    }
                }

                LaunchedEffect(currentScreen, userSettings.newsEnabled, disabledNewsAgencies) {
                    if (currentScreen == "news" && userSettings.newsEnabled) {
                        viewModel.fetchNews(disabledNewsAgencies, true)
                    }
                }

                LaunchedEffect(uiState.showSuccessMessage) {
                    if (uiState.showSuccessMessage) {
                        Toast.makeText(
                            context,
                            resources.getString(R.string.success_updated),
                            Toast.LENGTH_SHORT
                        ).show()
                        viewModel.clearSuccessMessage()
                    }
                }

                LaunchedEffect(uiState.errorMessageResId) {
                    uiState.errorMessageResId?.let { errorId ->
                        Toast.makeText(context, resources.getString(errorId), Toast.LENGTH_LONG)
                            .show()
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
                    themeMode = userSettings.themeMode,
                    seedColor = if (selectedAppColor == AppThemeColor.DEFAULT) null else selectedAppColor.seedColor,
                    animate = false
                ) {
                    if (isFirstLaunch) {
                        WelcomeScreen(
                            onThemePreview = { theme ->
                                settingsViewModel.setThemeMode(theme)
                            },
                            onComplete = { langCode, theme, calendarType, newsEnabled ->
                                settingsViewModel.setDigitType(if (langCode == "en") "en" else "fa")
                                settingsViewModel.setThemeMode(theme)
                                settingsViewModel.setCalendarType(calendarType)
                                settingsViewModel.setNewsEnabled(newsEnabled)
                                AppCompatDelegate.setApplicationLocales(
                                    LocaleListCompat.forLanguageTags(
                                        langCode
                                    )
                                )
                                sharedPrefs.edit { putBoolean("first_launch", false) }
                                isFirstLaunch = false
                            }
                        )
                    } else {
                        val contentRenderer: @Composable (PaddingValues) -> Unit = { innerPadding ->
                            CheghadAppContent(
                                currentScreen = currentScreen,
                                innerPadding = innerPadding,
                                uiState = uiState,
                                userSettings = userSettings,
                                homeScrollState = homeScrollState,
                                homeItemSymbols = homeItemSymbols,
                                isEditingHome = isEditingHome,
                                onToggleEditHome = { isEditingHome = !isEditingHome },
                                bottomListSortOrder = bottomListSortOrder,
                                onSortOrderSelected = { bottomListSortOrder = it },
                                isEditingCustomSort = isEditingCustomSort,
                                onToggleEditCustomSort = {
                                    isEditingCustomSort = !isEditingCustomSort
                                },
                                marketCustomOrder = marketCustomOrder,
                                onMarketCustomOrderChanged = { marketCustomOrder = it },
                                onPersistCustomOrder = { order ->
                                    sharedPrefs.edit {
                                        putString(
                                            "market_custom_order",
                                            order.joinToString(",")
                                        )
                                    }
                                },
                                onHomeSymbolsChanged = { newSymbols ->
                                    homeItemSymbols = newSymbols
                                    sharedPrefs.edit {
                                        putString(
                                            "home_items",
                                            newSymbols.joinToString(",")
                                        )
                                    }
                                },
                                onRefresh = { viewModel.refreshData() },
                                onCategorySelected = { viewModel.setCategory(it) },
                                onAssetClick = handleAssetClick,
                                onAssetHide = { id ->
                                    val hiddenItem = uiState.items.find { it.id == id }
                                    viewModel.hideCurrencyForItem(id)
                                    val label =
                                        hiddenItem?.let { (val symbol, val title1 = title) ->
                                            getLocalizedTitle(
                                                symbol,
                                                title1
                                            )
                                        }
                                            ?: id
                                    Toast.makeText(
                                        context,
                                        resources.getString(R.string.asset_hidden_toast, label),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                onFetchNews = {
                                    viewModel.fetchNews(
                                        disabledNewsAgencies,
                                        userSettings.newsEnabled
                                    )
                                },
                                disabledNewsCategories = disabledNewsCategories,
                                disabledNewsAgencies = disabledNewsAgencies,
                                bookmarkedNewsIds = bookmarkedNewsIds,
                                onToggleNewsBookmark = { articleId ->
                                    val next =
                                        if (articleId in bookmarkedNewsIds) bookmarkedNewsIds - articleId else bookmarkedNewsIds + articleId
                                    bookmarkedNewsIds = next
                                    sharedPrefs.edit { putStringSet("bookmarked_news_ids", next) }
                                },
                                onOpenAgenciesSettings = {
                                    settingsViewModel.setNewsEnabled(true)
                                    if (disabledNewsCategories.size >= NewsCategory.entries.count { it != NewsCategory.All }) {
                                        disabledNewsCategories = emptySet()
                                        sharedPrefs.edit {
                                            putStringSet(
                                                "disabled_news_categories",
                                                emptySet()
                                            )
                                        }
                                    }
                                    showAgenciesSheet = true
                                    currentScreen = "settings"
                                },
                                onLanguageSelected = { langCode ->
                                    settingsViewModel.setDigitType(if (langCode == "en") "en" else "fa")
                                    AppCompatDelegate.setApplicationLocales(
                                        LocaleListCompat.forLanguageTags(
                                            langCode
                                        )
                                    )
                                },
                                onThemeSelected = { settingsViewModel.setThemeMode(it) },
                                onCalendarSelected = { settingsViewModel.setCalendarType(it) },
                                onColorSchemeSelected = { settingsViewModel.setColorSchemeMode(it) },
                                onColorSeedSelected = { settingsViewModel.setColorSeed(it) },
                                onDigitTypeSelected = { settingsViewModel.setDigitType(it) },
                                timeRangeOrder = timeRangeOrder,
                                onTimeRangeOrderChanged = { newOrder ->
                                    timeRangeOrder = newOrder
                                    sharedPrefs.edit {
                                        putString(
                                            "time_range_order",
                                            newOrder.joinToString(",") { it.id })
                                    }
                                },
                                onDisabledNewsCategoriesChanged = { newSet ->
                                    disabledNewsCategories = newSet
                                    sharedPrefs.edit {
                                        putStringSet(
                                            "disabled_news_categories",
                                            newSet
                                        )
                                    }
                                },
                                onDisabledNewsAgenciesChanged = { newSet ->
                                    disabledNewsAgencies = newSet
                                    sharedPrefs.edit {
                                        putStringSet(
                                            "disabled_news_agencies",
                                            newSet
                                        )
                                    }
                                    settingsViewModel.setNewsEnabled(newSet.size < NewsRepository.AGENCIES.size)
                                },
                                showAgenciesSheet = showAgenciesSheet,
                                onShowAgenciesSheetChanged = { showAgenciesSheet = it },
                                isCheckingUpdatesManually = isCheckingUpdatesManually,
                                onCheckForUpdates = {
                                    if (BuildConfig.ENABLE_SELF_UPDATE) {
                                        isCheckingUpdatesManually = true
                                        coroutineScope.launch {
                                            val currentVersion = BuildConfig.VERSION_NAME
                                            val result = UpdateManager.checkForUpdate(
                                                currentVersion,
                                                userSettings.downloadBetaVersions
                                            )
                                            isCheckingUpdatesManually = false
                                            result.fold(
                                                onSuccess = { release ->
                                                    if (release != null) {
                                                        UpdateManager.setPendingUpdate(release)
                                                    } else {
                                                        Toast.makeText(
                                                            context,
                                                            resources.getString(
                                                                R.string.update_already_latest,
                                                                currentVersion
                                                            ),
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                    }
                                                },
                                                onFailure = {
                                                    Toast.makeText(
                                                        context,
                                                        resources.getString(R.string.update_check_failed),
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            )
                                        }
                                    }
                                },
                                onDownloadBetaVersionsChanged = {
                                    settingsViewModel.setDownloadBetaVersions(
                                        it
                                    )
                                },
                                onLockscreenWidgetCurrencySelected = {
                                    settingsViewModel.setLockscreenWidgetCurrencyId(
                                        it
                                    )
                                },
                                onLockscreenWidgetThemeSelected = {
                                    settingsViewModel.setLockscreenWidgetTheme(
                                        it
                                    )
                                },
                                onCandleBullishColorSelected = {
                                    settingsViewModel.setCandleBullishColor(
                                        it
                                    )
                                },
                                onCandleBearishColorSelected = {
                                    settingsViewModel.setCandleBearishColor(
                                        it
                                    )
                                },
                                onAssetClickActionSelected = {
                                    settingsViewModel.setAssetClickAction(
                                        it
                                    )
                                },
                                onLiveNotificationEnabledChanged = {
                                    settingsViewModel.setLiveNotificationEnabled(it)
                                },
                                onLiveNotificationCurrencySelected = {
                                    settingsViewModel.setLiveNotificationCurrencySymbol(it)
                                },
                                onLiveNotificationShowOnLockscreenChanged = {
                                    settingsViewModel.setLiveNotificationShowOnLockscreen(it)
                                },
                                onRefreshLiveNotification = {
                                    settingsViewModel.refreshLiveNotification()
                                },
                                onAutoRefreshEnabledChanged = {
                                    settingsViewModel.setAutoRefreshEnabled(it)
                                },
                                onAutoRefreshForegroundSecondsChanged = {
                                    settingsViewModel.setAutoRefreshForegroundSeconds(it)
                                },
                                onAutoRefreshBackgroundMinutesChanged = {
                                    settingsViewModel.setAutoRefreshBackgroundMinutes(it)
                                },
                                onProxyConfigChanged = {
                                    settingsViewModel.setProxyConfig(it)
                                },
                                selectedTechnicalAsset = selectedTechnicalAsset,
                                selectedTechnicalSymbol = selectedTechnicalSymbol,
                                onBackFromTechnical = { currentScreen = "home" },
                                onDeleteAlarm = { viewModel.deleteAlarm(it) },
                                onEditAlarm = { selectedAlarmForEdit = it }
                            )
                        }

                        CheghadMainHost(
                            isTv = isTv,
                            currentScreen = currentScreen,
                            onScreenSelected = { currentScreen = it },
                            uiState = uiState,
                            userSettings = userSettings,
                            timeRangeOrder = timeRangeOrder,
                            selectedItemForDetail = selectedItemForDetail,
                            selectedAlarmForEdit = selectedAlarmForEdit,
                            availableUpdateRelease = availableUpdateRelease,
                            onRefreshData = { viewModel.refreshData() },
                            onFetchHistory = { (val symbol, val currentPrice), range ->
                                viewModel.fetchHistory(
                                    symbol,
                                    range.id,
                                    currentPrice
                                )
                            },
                            onDismissItemDetail = { selectedItemForDetail = null },
                            onOpenTechnicalChart = { item -> openTechnicalChart(item) },
                            onSaveNewAlarm = { (val symbol, val title1 = title), price, isAbove ->
                                viewModel.addAlarm(
                                    symbol = symbol,
                                    title = title1,
                                    targetPrice = price,
                                    isAbove = isAbove
                                )
                            },
                            onDismissAlarmEdit = { selectedAlarmForEdit = null },
                            onUpdateAlarm = { viewModel.updateAlarm(it) },
                            contentRenderer = contentRenderer
                        )
                    }
                }
            }
        }
    }
}
