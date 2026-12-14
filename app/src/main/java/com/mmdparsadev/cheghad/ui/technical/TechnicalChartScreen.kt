package com.mmdparsadev.cheghad.ui.technical

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.CandleData
import com.mmdparsadev.cheghad.data.models.ChartDrawing
import com.mmdparsadev.cheghad.data.models.ChartPoint
import com.mmdparsadev.cheghad.data.models.ChartTimeframe
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.CurrencyType
import com.mmdparsadev.cheghad.data.models.DrawingToolType
import com.mmdparsadev.cheghad.data.models.EmaAssetAnalysis
import com.mmdparsadev.cheghad.data.models.EmaPeriod
import com.mmdparsadev.cheghad.data.repository.TechnicalRepository
import com.mmdparsadev.cheghad.ui.components.isTvDevice
import com.mmdparsadev.cheghad.ui.rememberTvFocusState
import com.mmdparsadev.cheghad.ui.theme.getFontFamilyForText
import com.mmdparsadev.cheghad.utils.getAssetUnitLabel
import java.util.UUID

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechnicalChartScreen(
    initialCurrency: CurrencyItem,
    allCurrencies: List<CurrencyItem>,
    digitType: String = "fa",
    calendarType: String = "jalali",
    bullishColor: Color = Color(0xFF00C853),
    bearishColor: Color = Color(0xFFFF3D00),
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val coroutineScope = rememberCoroutineScope()
    val repository = remember { TechnicalRepository() }

    var currentCurrency by remember(initialCurrency.symbol) { mutableStateOf(initialCurrency) }
    var selectedTimeframeName by rememberSaveable { mutableStateOf<String?>(ChartTimeframe.D1.name) }
    var activeExportTimeframeName by rememberSaveable { mutableStateOf(ChartTimeframe.D1.name) }
    val selectedTimeframe = selectedTimeframeName?.let { tfName ->
        ChartTimeframe.entries.find { it.name == tfName }
    }
    val activeExportTimeframe = ChartTimeframe.entries.find { it.name == activeExportTimeframeName }
        ?: ChartTimeframe.D1
    var enabledEmas by remember { mutableStateOf(setOf(EmaPeriod.EMA_200)) }
    var lastNonEmptyEmas by remember { mutableStateOf(setOf(EmaPeriod.EMA_200)) }
    var showEmaMenu by remember { mutableStateOf(false) }
    var showRsi by rememberSaveable { mutableStateOf(true) }

    var candles by remember { mutableStateOf<List<CandleData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var hoveredCandle by remember { mutableStateOf<CandleData?>(null) }
    var showExportSheet by remember { mutableStateOf(false) }
    var selectedExportFormat by remember { mutableStateOf<ExportFormat?>(null) }

    var drawings by remember { mutableStateOf<List<ChartDrawing>>(emptyList()) }
    var undoStack by remember { mutableStateOf<List<List<ChartDrawing>>>(emptyList()) }
    val drawingsAlpha = remember { Animatable(1f) }
    var activeTool by remember { mutableStateOf(DrawingToolType.NONE) }
    var activeColor by remember { mutableStateOf(Color(0xFFFFEB3B)) }
    var showTextDialog by remember { mutableStateOf(false) }
    var textTargetPoint by remember { mutableStateOf<ChartPoint?>(null) }
    var inputNoteText by remember { mutableStateOf("") }
    var isFullScreen by rememberSaveable { mutableStateOf(false) }
    var isLandscape by rememberSaveable { mutableStateOf(false) }
    var showDrawToolsInLandscape by rememberSaveable { mutableStateOf(false) }
    var selectedCarouselTab by rememberSaveable { mutableIntStateOf(0) }

    val isTv = isTvDevice()
    val configuration = LocalConfiguration.current
    val isSystemLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isEffectiveLandscape = !isTv && (isLandscape || isSystemLandscape)
    val hideSecondaryPanels = isFullScreen || isEffectiveLandscape
    val view = LocalView.current

    fun setOrientationSafely(orientation: Int) {
        try {
            activity?.requestedOrientation = orientation
        } catch (_: Throwable) {
        }
    }

    // Keep orientation untouched across mid-session config changes; only reset when leaving.
    DisposableEffect(activity) {
        onDispose {
            if (activity != null && !activity.isChangingConfigurations) {
                setOrientationSafely(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)
            }
        }
    }

    DisposableEffect(activity, view, isEffectiveLandscape, isTv) {
        val window = activity?.window
        val insetsController = window?.let { WindowCompat.getInsetsController(it, view) }
        if (isEffectiveLandscape && insetsController != null) {
            insetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
        } else if (!isTv && insetsController != null) {
            insetsController.show(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            if (!isTv && activity != null && !activity.isChangingConfigurations && insetsController != null) {
                insetsController.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    fun toggleLandscape(enable: Boolean) {
        isLandscape = enable
        if (enable) {
            isFullScreen = true
            setOrientationSafely(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE)
        } else {
            showDrawToolsInLandscape = false
            activeTool = DrawingToolType.NONE
            isFullScreen = false
            setOrientationSafely(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)
        }
    }

    fun toggleEmaPeriod(period: EmaPeriod) {
        val next = if (period in enabledEmas) enabledEmas - period else enabledEmas + period
        enabledEmas = next
        if (next.isNotEmpty()) lastNonEmptyEmas = next
    }

    fun toggleHeaderEma() {
        if (enabledEmas.isNotEmpty()) {
            lastNonEmptyEmas = enabledEmas
            enabledEmas = emptySet()
        } else {
            enabledEmas = lastNonEmptyEmas.ifEmpty { setOf(EmaPeriod.EMA_200) }
        }
    }

    LaunchedEffect(currentCurrency.symbol) {
        drawings = emptyList()
        undoStack = emptyList()
    }

    var recentCandlesMap by remember { mutableStateOf<Map<String, List<CandleData>>>(emptyMap()) }
    var emaAnalyses by remember { mutableStateOf<List<EmaAssetAnalysis>>(emptyList()) }

    LaunchedEffect(currentCurrency.symbol, selectedTimeframe, reloadNonce) {
        val tf = selectedTimeframe ?: activeExportTimeframe
        activeExportTimeframeName = tf.name
        isLoading = true
        candles = repository.getCandles(currentCurrency, tf)
        isLoading = false

        val updatedMap = recentCandlesMap.toMutableMap()
        updatedMap[currentCurrency.symbol] = candles
        recentCandlesMap = updatedMap
        emaAnalyses = repository.evaluateEmaStatus(allCurrencies, updatedMap)
    }

    LaunchedEffect(selectedCarouselTab, allCurrencies) {
        if (allCurrencies.isNotEmpty()) {
            emaAnalyses = if (selectedCarouselTab == 4) {
                repository.evaluateMarketEmaStatuses(allCurrencies, recentCandlesMap)
            } else {
                repository.evaluateEmaStatus(allCurrencies, recentCandlesMap)
            }
        }
    }

    val latestCandle = hoveredCandle ?: candles.lastOrNull()
    val isDarkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val isEnglish = stringResource(R.string.tech_lang_code) == "en"
    val currentUnitLabel = getAssetUnitLabel(context, currentCurrency.symbol)

    val chartMarginH by animateDpAsState(
        targetValue = if (hideSecondaryPanels || isTv) 0.dp else 10.dp,
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "chartMarginH"
    )
    val chartMarginV by animateDpAsState(
        targetValue = if (hideSecondaryPanels || isTv) 0.dp else 4.dp,
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "chartMarginV"
    )
    val chartCornerRadius by animateDpAsState(
        targetValue = if (hideSecondaryPanels) 0.dp else (if (isTv) 12.dp else 16.dp),
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "chartCornerRadius"
    )

    BackHandler(isFullScreen || isLandscape || showDrawToolsInLandscape) {
        if (isLandscape) {
            toggleLandscape(false)
        } else {
            isFullScreen = false
            showDrawToolsInLandscape = false
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(
                    if (isTv) Modifier.padding(
                        horizontal = 32.dp,
                        vertical = 10.dp
                    ) else Modifier
                )
                .background(MaterialTheme.colorScheme.background)
        ) {
            TechnicalTopHeaderSection(
                currentCurrency = currentCurrency,
                displayPrice = latestCandle?.close ?: currentCurrency.currentPrice,
                currentUnitLabel = currentUnitLabel,
                selectedTimeframe = selectedTimeframe,
                enabledEmas = enabledEmas,
                showEmaMenu = showEmaMenu,
                showRsi = showRsi,
                showDrawToolsInLandscape = showDrawToolsInLandscape,
                activeTool = activeTool,
                isFullScreen = isFullScreen,
                isLandscape = isLandscape,
                isEffectiveLandscape = isEffectiveLandscape,
                hideSecondaryPanels = hideSecondaryPanels,
                isDarkTheme = isDarkTheme,
                isTv = isTv,
                isEnglish = isEnglish,
                digitType = digitType,
                onSelectTimeframe = { selectedTimeframeName = it.name },
                onToggleEmaPeriod = ::toggleEmaPeriod,
                onApplyEmaPreset = { preset ->
                    enabledEmas = preset
                    if (preset.isNotEmpty()) lastNonEmptyEmas = preset
                },
                onToggleHeaderEma = ::toggleHeaderEma,
                onShowEmaMenu = { showEmaMenu = it },
                onToggleRsi = { showRsi = !showRsi },
                onToggleDrawToolsInLandscape = {
                    showDrawToolsInLandscape = !showDrawToolsInLandscape
                },
                onToggleFullScreen = { isFullScreen = it },
                onToggleLandscape = ::toggleLandscape,
                onShowExportSheet = { showExportSheet = true },
                onBack = onBack
            )

            if (!isTv && (!isEffectiveLandscape || showDrawToolsInLandscape)) {
                DrawingToolbar(
                    activeTool = activeTool,
                    onToolSelected = { activeTool = it },
                    activeColor = activeColor,
                    onColorSelected = { activeColor = it },
                    canUndo = undoStack.isNotEmpty(),
                    onUndo = {
                        if (undoStack.isNotEmpty()) {
                            drawings = undoStack.last()
                            undoStack = undoStack.dropLast(1)
                        }
                    },
                    canClear = drawings.isNotEmpty(),
                    onClear = {
                        if (drawings.isNotEmpty()) {
                            undoStack = undoStack + listOf(drawings)
                            drawings = emptyList()
                        }
                    },
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = chartMarginH, vertical = chartMarginV),
                contentAlignment = Alignment.Center
            ) {
                TechnicalCandlestickChart(
                    candles = candles,
                    currency = currentCurrency,
                    timeframe = selectedTimeframe,
                    enabledEmas = enabledEmas,
                    showRsi = showRsi,
                    digitType = digitType,
                    calendarType = calendarType,
                    activeTool = activeTool,
                    activeColor = activeColor,
                    drawings = drawings,
                    drawingsAlpha = drawingsAlpha.value,
                    cornerRadius = chartCornerRadius,
                    isTvMode = isTv,
                    isLandscapeMode = isEffectiveLandscape,
                    bullishColor = bullishColor,
                    bearishColor = bearishColor,
                    modifier = Modifier.fillMaxSize(),
                    onHoverCandleChanged = { hoveredCandle = it },
                    onZoomChanged = { selectedTimeframeName = null },
                    onDrawingCreated = { newD ->
                        undoStack = undoStack + listOf(drawings)
                        drawings = drawings + newD
                    },
                    onRequestTextInput = { pt ->
                        textTargetPoint = pt
                        inputNoteText = ""
                        showTextDialog = true
                    }
                )

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(36.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 3.dp
                        )
                    }
                } else if (candles.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        ),
                        tonalElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val errText = stringResource(R.string.tech_chart_error)
                            Text(
                                text = errText,
                                fontSize = if (isTv) 14.sp else 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                fontFamily = getFontFamilyForText(errText)
                            )
                            val retryFocus = rememberTvFocusState(
                                isTv = isTv,
                                focusedScale = 1.06f,
                                focusedBorderWidth = 2.dp,
                                unfocusedBorderWidth = 0.dp,
                                unfocusedBorderColor = Color.Transparent
                            )
                            FilledTonalButton(
                                onClick = { reloadNonce++ },
                                interactionSource = retryFocus.interactionSource,
                                border = if (retryFocus.isFocused) BorderStroke(
                                    retryFocus.borderWidth,
                                    retryFocus.borderColor
                                ) else null,
                                modifier = Modifier.scale(retryFocus.scale)
                            ) {
                                val retryLabel = stringResource(R.string.tech_chart_retry)
                                Text(
                                    text = retryLabel,
                                    fontFamily = getFontFamilyForText(retryLabel),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            TechnicalHudBar(
                visible = !isEffectiveLandscape && !hideSecondaryPanels,
                latestCandle = latestCandle,
                hoveredCandle = hoveredCandle,
                currentCurrency = currentCurrency,
                currentUnitLabel = currentUnitLabel,
                digitType = digitType,
                calendarType = calendarType,
                isTv = isTv
            )

            val currenciesList =
                remember(allCurrencies) { allCurrencies.filter { it.category == CurrencyType.Currency } }
            val goldList =
                remember(allCurrencies) { allCurrencies.filter { it.category == CurrencyType.GoldAndCoin } }
            val cryptoList =
                remember(allCurrencies) { allCurrencies.filter { it.category == CurrencyType.Crypto } }
            val commoditiesList = remember(allCurrencies) {
                allCurrencies.filter {
                    it.symbol in listOf(
                        "BRENT",
                        "BOURSE",
                        "XAU",
                        "MESGHAL",
                        "USOON"
                    )
                }
            }

            TechnicalCarouselsPanel(
                visible = !isEffectiveLandscape && !hideSecondaryPanels,
                selectedCarouselTab = selectedCarouselTab,
                onTabSelected = { selectedCarouselTab = it },
                currenciesList = currenciesList,
                goldList = goldList,
                cryptoList = cryptoList,
                commoditiesList = commoditiesList,
                emaAnalyses = emaAnalyses,
                selectedSymbol = currentCurrency.symbol,
                digitType = digitType,
                isTv = isTv,
                onSelectCurrency = { currentCurrency = it }
            )
        }
    }

    if (showExportSheet) {
        TechnicalExportModalSheet(
            context = context,
            coroutineScope = coroutineScope,
            selectedExportFormat = selectedExportFormat,
            onSelectFormat = { selectedExportFormat = it },
            onDismiss = {
                showExportSheet = false
                selectedExportFormat = null
            },
            currentCurrency = currentCurrency,
            selectedTimeframe = selectedTimeframe,
            activeExportTimeframe = activeExportTimeframe,
            candles = candles,
            enabledEmas = enabledEmas,
            showRsi = showRsi,
            isDarkTheme = isDarkTheme,
            drawings = drawings,
            bullishColor = bullishColor,
            bearishColor = bearishColor,
            digitType = digitType,
            isEnglish = isEnglish,
            isTv = isTv
        )
    }

    if (showTextDialog && textTargetPoint != null) {
        TechnicalNoteInputDialog(
            inputNoteText = inputNoteText,
            onInputChanged = { inputNoteText = it },
            onConfirm = {
                if (inputNoteText.isNotBlank() && textTargetPoint != null) {
                    val newTextDrawing = ChartDrawing.Text(
                        id = UUID.randomUUID().toString(),
                        position = textTargetPoint!!,
                        text = inputNoteText.trim(),
                        color = activeColor.toArgb().toLong() and 0xFFFFFFFFL
                    )
                    undoStack = undoStack + listOf(drawings)
                    drawings = drawings + newTextDrawing
                }
                showTextDialog = false
                textTargetPoint = null
                inputNoteText = ""
            },
            onDismiss = {
                showTextDialog = false
                textTargetPoint = null
                inputNoteText = ""
            }
        )
    }
}
