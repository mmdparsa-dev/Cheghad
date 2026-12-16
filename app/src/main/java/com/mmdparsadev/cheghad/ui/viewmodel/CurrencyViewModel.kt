package com.mmdparsadev.cheghad.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mmdparsadev.cheghad.R
import com.mmdparsadev.cheghad.data.models.AlarmEntity
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.NewsArticle
import com.mmdparsadev.cheghad.data.repository.AlarmRepository
import com.mmdparsadev.cheghad.data.repository.CurrencyRepository
import com.mmdparsadev.cheghad.data.repository.NetworkResult
import com.mmdparsadev.cheghad.data.repository.NewsRepository
import com.mmdparsadev.cheghad.data.repository.SettingsRepository
import com.mmdparsadev.cheghad.notifications.LivePriceNotificationManager
import com.mmdparsadev.cheghad.utils.ConnectivityStatus
import com.mmdparsadev.cheghad.utils.NetworkConnectivityObserver
import com.mmdparsadev.cheghad.widget.updateAllWidgets
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

data class CurrencyUiState(
    val isLoading: Boolean = false,
    val items: List<CurrencyItem> = emptyList(),
    val errorMessageResId: Int? = null,
    val lastUpdatedTime: String = "",
    val lastUpdatedTimestampMs: Long = 0L,
    val showSuccessMessage: Boolean = false,
    val selectedCategory: String = "all",
    val alarms: List<AlarmEntity> = emptyList(),
    val historyPoints: Map<String, List<Double>> = emptyMap(),
    val historyTimestamps: Map<String, List<Long>> = emptyMap(),
    val isHistoryLoading: Boolean = false,
    val newsArticles: List<NewsArticle> = emptyList(),
    val isNewsLoading: Boolean = false,
    val isOffline: Boolean = false
)

class CurrencyViewModel(
    private val repository: CurrencyRepository,
    private val alarmRepository: AlarmRepository,
    context: Context? = null,
    private val newsRepository: NewsRepository = NewsRepository()
) : ViewModel() {
    private val application: Application? =
        (context?.applicationContext as? Application) ?: (context as? Application)
    private val prefs: SharedPreferences? =
        (application ?: context?.applicationContext
        ?: context)?.getSharedPreferences("currency_cache_prefs", Context.MODE_PRIVATE)

    private val jsonFormat = Json { ignoreUnknownKeys = true }

    private val _uiState = MutableStateFlow(
        CurrencyUiState(
            items = filterVisible(loadCachedItemsFromPrefs()),
            newsArticles = emptyList()
        )
    )
    val uiState: StateFlow<CurrencyUiState> = _uiState.asStateFlow()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.e("CurrencyViewModel", "Unhandled exception in ViewModel coroutine", throwable)
    }

    private val _triggeredAlarmFlow =
        MutableSharedFlow<Pair<AlarmEntity, Double>>(extraBufferCapacity = 16)
    val triggeredAlarmFlow = _triggeredAlarmFlow.asSharedFlow()

    private var historyFetchJob: Job? = null
    private var periodicUpdateJob: Job? = null
    private var lastObservedAutoRefreshEnabled: Boolean? = null
    private var hasPerformedInitialFetch = false

    init {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val roomCurrencies = repository.getCachedCurrencies()
                if (roomCurrencies.isEmpty()) {
                    val prefCurrencies = loadCachedItemsFromPrefs()
                    if (prefCurrencies.isNotEmpty()) {
                        repository.saveCurrenciesToCache(prefCurrencies)
                    }
                }
            } catch (e: Exception) {
                Log.e("CurrencyViewModel", "Failed to sync cache to Room", e)
            }
        }
        observeCurrencies()
        observeAutoRefreshSettings()
        observeAlarms()
        observeConnectivity()
    }

    private fun filterVisible(
        items: List<CurrencyItem>,
        nowMs: Long = System.currentTimeMillis()
    ): List<CurrencyItem> =
        items.filter { it.hiddenUntil < nowMs }

    private fun loadCachedItemsFromPrefs(): List<CurrencyItem> {
        return try {
            val json = prefs?.getString("cached_items_json", null)
            if (!json.isNullOrEmpty()) jsonFormat.decodeFromString<List<CurrencyItem>>(json) else emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveCachedItemsToPrefs(items: List<CurrencyItem>) {
        try {
            if (items.isNotEmpty()) {
                prefs?.edit { putString("cached_items_json", jsonFormat.encodeToString(items)) }
            }
        } catch (_: Exception) {
        }
    }

    private fun observeConnectivity() {
        application?.let { ctx ->
            viewModelScope.launch(exceptionHandler) {
                NetworkConnectivityObserver(ctx).observe()
                    .catch { }
                    .collect { status ->
                        _uiState.update { it.copy(isOffline = status != ConnectivityStatus.Available) }
                    }
            }
        }
    }

    private fun observeCurrencies() {
        viewModelScope.launch(exceptionHandler) {
            val initialCurrencies = repository.getCachedCurrencies()
            if (initialCurrencies.isNotEmpty()) {
                saveCachedItemsToPrefs(initialCurrencies)
                val cachedTime = prefs?.getString("cached_time", "") ?: ""
                val cachedTs = prefs?.getLong("cached_timestamp_ms", 0L) ?: 0L
                val itemTs = initialCurrencies.maxOfOrNull { it.lastUpdatedTimestamp } ?: 0L
                val resolvedTs = maxOf(cachedTs, itemTs)
                val resolvedTime = if (resolvedTs > 0L && itemTs > cachedTs) {
                    SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(resolvedTs))
                } else {
                    cachedTime
                }
                _uiState.update {
                    it.copy(
                        items = filterVisible(initialCurrencies),
                        lastUpdatedTime = resolvedTime,
                        lastUpdatedTimestampMs = resolvedTs
                    )
                }
            }

            repository.allCurrenciesFlow
                .catch { }
                .collect { currencies ->
                    if (currencies.isNotEmpty()) {
                        saveCachedItemsToPrefs(currencies)
                        val cachedTime = prefs?.getString("cached_time", "") ?: ""
                        val cachedTs = prefs?.getLong("cached_timestamp_ms", 0L) ?: 0L
                        val itemTs = currencies.maxOfOrNull { it.lastUpdatedTimestamp } ?: 0L
                        val resolvedTs = maxOf(cachedTs, itemTs)
                        val resolvedTime = if (resolvedTs > 0L && itemTs > cachedTs) {
                            SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(resolvedTs))
                        } else {
                            cachedTime
                        }
                        _uiState.update {
                            it.copy(
                                items = filterVisible(currencies),
                                lastUpdatedTime = it.lastUpdatedTime.ifEmpty { resolvedTime },
                                lastUpdatedTimestampMs = maxOf(
                                    it.lastUpdatedTimestampMs,
                                    resolvedTs
                                )
                            )
                        }
                    }
                }
        }
    }

    fun hideCurrencyForItem(id: String) {
        viewModelScope.launch(exceptionHandler) {
            repository.hideCurrency(id, 3_600_000L)
        }
    }

    fun fetchNews(disabledAgencies: Set<String> = emptySet(), isNewsEnabled: Boolean = true) {
        viewModelScope.launch(exceptionHandler) {
            _uiState.update { it.copy(isNewsLoading = true) }
            val news = newsRepository.fetchLiveNews(disabledAgencies, isNewsEnabled)
            _uiState.update { it.copy(newsArticles = news, isNewsLoading = false) }
        }
    }

    fun fetchHistory(
        symbol: String,
        range: String,
        currentPrice: Double? = null,
        @Suppress("UNUSED_PARAMETER") changePercentage: Double? = null
    ) {
        historyFetchJob?.cancel()
        historyFetchJob = viewModelScope.launch(exceptionHandler) {
            _uiState.update { it.copy(isHistoryLoading = true) }
            (val prices, val timestamps) = repository.fetchHistorySeries(
                symbol,
                range,
                currentPrice
            )
            _uiState.update {
                it.copy(
                    isHistoryLoading = false,
                    historyPoints = it.historyPoints + (symbol to prices),
                    historyTimestamps = it.historyTimestamps + (symbol to timestamps)
                )
            }
        }
    }

    private fun observeAlarms() {
        viewModelScope.launch(exceptionHandler) {
            alarmRepository.allAlarmsFlow
                .catch { }
                .collect { alarmsList ->
                    _uiState.update { it.copy(alarms = alarmsList) }
                }
        }
    }

    private fun observeAutoRefreshSettings() {
        val ctx = application
        if (ctx == null) {
            updateAutoRefreshConfig(enabled = true, foregroundSeconds = 180)
            return
        }
        viewModelScope.launch(exceptionHandler) {
            SettingsRepository(ctx).settingsFlow
                .map { (val autoRefreshEnabled, val autoRefreshForegroundSeconds) ->
                    autoRefreshEnabled to autoRefreshForegroundSeconds.coerceAtLeast(
                        30
                    )
                }
                .distinctUntilChanged()
                .catch {
                    updateAutoRefreshConfig(enabled = true, foregroundSeconds = 180)
                }
                .collect { [enabled, seconds] ->
                    updateAutoRefreshConfig(enabled, seconds)
                }
        }
    }

    fun updateAutoRefreshConfig(enabled: Boolean, foregroundSeconds: Int) {
        val clampedSeconds = foregroundSeconds.coerceAtLeast(30)
        val wasEnabled = lastObservedAutoRefreshEnabled
        lastObservedAutoRefreshEnabled = enabled
        periodicUpdateJob?.cancel()
        periodicUpdateJob = viewModelScope.launch(exceptionHandler) {
            if (!enabled) {
                if (!hasPerformedInitialFetch && _uiState.value.items.isEmpty()) {
                    hasPerformedInitialFetch = true
                    delay(1000L.milliseconds)
                    fetchData(isManualRefresh = false)
                } else {
                    hasPerformedInitialFetch = true
                }
                return@launch
            }

            if (!hasPerformedInitialFetch) {
                hasPerformedInitialFetch = true
                delay(1000L.milliseconds)
                fetchData(isManualRefresh = false)
            } else if (wasEnabled == false) {
                fetchData(isManualRefresh = false)
            }

            while (isActive) {
                delay((clampedSeconds * 1000L).milliseconds)
                fetchData(isManualRefresh = false)
            }
        }
    }

    fun refreshData() {
        fetchData(isManualRefresh = true)
    }

    fun clearSuccessMessage() {
        _uiState.update { it.copy(showSuccessMessage = false) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessageResId = null) }
    }

    fun setCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun addAlarm(symbol: String, title: String, targetPrice: Double, isAbove: Boolean) {
        viewModelScope.launch(exceptionHandler) {
            alarmRepository.insertAlarm(
                AlarmEntity(
                    symbol = symbol,
                    title = title,
                    targetPrice = targetPrice,
                    isAbove = isAbove,
                    isActive = true
                )
            )
        }
    }

    fun updateAlarm(alarm: AlarmEntity) {
        viewModelScope.launch(exceptionHandler) {
            alarmRepository.updateAlarm(alarm)
        }
    }

    fun deleteAlarm(alarm: AlarmEntity) {
        viewModelScope.launch(exceptionHandler) {
            alarmRepository.deleteAlarm(alarm)
        }
    }

    private suspend fun checkTriggeredAlarms(items: List<CurrencyItem>) {
        val activeAlarms = alarmRepository.getActiveAlarms()
        for (alarm in activeAlarms) {
            val currentItem = items.find { it.symbol == alarm.symbol } ?: continue
            val currentPrice = currentItem.currentPrice
            if (currentPrice <= 0.0) continue

            val isTriggered = if (alarm.isAbove) {
                currentPrice >= alarm.targetPrice
            } else {
                currentPrice <= alarm.targetPrice
            }

            if (isTriggered) {
                alarmRepository.updateAlarm(alarm.copy(isActive = false))
                _triggeredAlarmFlow.emit(alarm to currentPrice)
            }
        }
    }

    private fun fetchData(isManualRefresh: Boolean) {
        if (_uiState.value.isLoading) return
        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessageResId = if (isManualRefresh) null else it.errorMessageResId
            )
        }
        viewModelScope.launch(exceptionHandler) {
            try {
                when (val result = repository.fetchLivePrices()) {
                    is NetworkResult.Success -> {
                        val updatedMs = if (result.isFresh) {
                            System.currentTimeMillis()
                        } else {
                            val cachedTs = prefs?.getLong("cached_timestamp_ms", 0L) ?: 0L
                            val itemTs = result.data.maxOfOrNull { it.lastUpdatedTimestamp } ?: 0L
                            maxOf(cachedTs, itemTs)
                        }
                        val currentTime = if (result.isFresh) {
                            SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(updatedMs))
                        } else {
                            prefs?.getString("cached_time", "")?.ifEmpty {
                                if (updatedMs > 0L) {
                                    SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(updatedMs))
                                } else {
                                    ""
                                }
                            } ?: ""
                        }

                        if (result.isFresh) {
                            saveCachedItemsToPrefs(result.data)
                            prefs?.edit {
                                putString("cached_time", currentTime)
                                putLong("cached_timestamp_ms", updatedMs)
                            }
                        }

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                items = filterVisible(result.data),
                                lastUpdatedTime = currentTime,
                                lastUpdatedTimestampMs = updatedMs,
                                showSuccessMessage = isManualRefresh && result.isFresh,
                                errorMessageResId = if (!result.isFresh && isManualRefresh) R.string.error_showing_cache else null
                            )
                        }
                        if (result.isFresh) {
                            try {
                                application?.let { updateAllWidgets(it) }
                            } catch (e: Exception) {
                                Log.e("CurrencyViewModel", "Widget update error", e)
                            }
                            try {
                                application?.let {
                                    LivePriceNotificationManager.refreshIfEnabled(it, result.data)
                                }
                            } catch (e: Exception) {
                                Log.e("CurrencyViewModel", "Live notification update error", e)
                            }
                            try {
                                checkTriggeredAlarms(result.data)
                            } catch (e: Exception) {
                                Log.e("CurrencyViewModel", "Check alarms error", e)
                            }
                        }
                    }

                    is NetworkResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessageResId = if (isManualRefresh) result.messageResId else null
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("CurrencyViewModel", "fetchData error", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageResId = if (isManualRefresh) R.string.error_server else null
                    )
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: CurrencyRepository,
            alarmRepository: AlarmRepository,
            context: Context? = null
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CurrencyViewModel(repository, alarmRepository, context) as T
                }
            }
    }
}
