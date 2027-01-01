package com.mmdparsadev.cheghad.ui.viewmodel

import androidx.glance.appwidget.updateAll
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mmdparsadev.cheghad.data.api.NetworkProxyManager
import com.mmdparsadev.cheghad.data.api.ProxyConfig
import com.mmdparsadev.cheghad.data.repository.SettingsRepository
import com.mmdparsadev.cheghad.data.repository.UserSettings
import com.mmdparsadev.cheghad.notifications.LivePriceNotificationManager
import com.mmdparsadev.cheghad.widget.MinimalBadgeWidget
import com.mmdparsadev.cheghad.widget.PriceDeltaWidget
import com.mmdparsadev.cheghad.worker.BackgroundSyncScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {

    val settings: StateFlow<UserSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSettings(
            "system",
            "DEFAULT",
            "jalali",
            "fa",
            "standard",
            "USD",
            "glassy",
            candleBullishColor = "#00C853",
            candleBearishColor = "#FF3D00",
            assetClickAction = "simple",
            isLoaded = false
        )
    )

    fun setAssetClickAction(action: String) {
        viewModelScope.launch {
            repository.updateAssetClickAction(action)
        }
    }

    fun setCandleBullishColor(color: String) {
        viewModelScope.launch {
            repository.updateCandleBullishColor(color)
        }
    }

    fun setCandleBearishColor(color: String) {
        viewModelScope.launch {
            repository.updateCandleBearishColor(color)
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            repository.updateThemeMode(mode)
        }
    }

    fun setColorSeed(seedName: String) {
        viewModelScope.launch {
            repository.updateColorSeed(seedName)
        }
    }

    fun setCalendarType(type: String) {
        viewModelScope.launch {
            repository.updateCalendarType(type)
        }
    }

    fun setDigitType(type: String) {
        viewModelScope.launch {
            repository.updateDigitType(type)
            LivePriceNotificationManager.refreshFromCacheOrScheduleFetch(repository.context)
        }
    }

    fun setColorSchemeMode(mode: String) {
        viewModelScope.launch {
            repository.updateColorSchemeMode(mode)
        }
    }

    fun setLockscreenWidgetCurrencyId(id: String) {
        viewModelScope.launch {
            repository.updateLockscreenWidgetCurrencyId(id)
            MinimalBadgeWidget().updateAll(repository.context)
            PriceDeltaWidget().updateAll(repository.context)
        }
    }

    fun setLockscreenWidgetTheme(theme: String) {
        viewModelScope.launch {
            repository.updateLockscreenWidgetTheme(theme)
            MinimalBadgeWidget().updateAll(repository.context)
            PriceDeltaWidget().updateAll(repository.context)
        }
    }

    fun setDownloadBetaVersions(download: Boolean) {
        viewModelScope.launch {
            repository.updateDownloadBetaVersions(download)
        }
    }

    fun setNewsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateNewsEnabled(enabled)
        }
    }

    fun setLiveNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateLiveNotificationEnabled(enabled)
            val updated = repository.settingsFlow.first()
            LivePriceNotificationManager.syncSchedule(
                repository.context,
                updated,
                replaceExisting = true
            )
            if (enabled) {
                LivePriceNotificationManager.refreshFromCacheOrScheduleFetch(repository.context)
            } else {
                LivePriceNotificationManager.cancel(repository.context)
            }
        }
    }

    fun setLiveNotificationCurrencySymbol(symbol: String) {
        viewModelScope.launch {
            repository.updateLiveNotificationCurrencySymbol(symbol)
            LivePriceNotificationManager.refreshFromCacheOrScheduleFetch(repository.context)
        }
    }

    fun setLiveNotificationShowOnLockscreen(show: Boolean) {
        viewModelScope.launch {
            repository.updateLiveNotificationShowOnLockscreen(show)
            LivePriceNotificationManager.refreshFromCacheOrScheduleFetch(repository.context)
        }
    }

    fun refreshLiveNotification() {
        viewModelScope.launch {
            LivePriceNotificationManager.refreshFromCacheOrScheduleFetch(repository.context)
        }
    }

    fun setAutoRefreshEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateAutoRefreshEnabled(enabled)
            (val autoRefreshEnabled, val autoRefreshBackgroundMinutes) = repository.settingsFlow.first()
            BackgroundSyncScheduler.syncSchedule(
                repository.context,
                autoRefreshEnabled,
                autoRefreshBackgroundMinutes,
                replaceExisting = true
            )
        }
    }

    fun setAutoRefreshForegroundSeconds(seconds: Int) {
        viewModelScope.launch {
            repository.updateAutoRefreshForegroundSeconds(seconds)
        }
    }

    fun setAutoRefreshBackgroundMinutes(minutes: Int) {
        viewModelScope.launch {
            repository.updateAutoRefreshBackgroundMinutes(minutes)
            val updated = repository.settingsFlow.first()
            BackgroundSyncScheduler.syncSchedule(
                repository.context,
                updated.autoRefreshEnabled,
                updated.autoRefreshBackgroundMinutes,
                replaceExisting = true
            )
            LivePriceNotificationManager.syncSchedule(
                repository.context,
                updated,
                replaceExisting = true
            )
        }
    }

    fun setProxyConfig(config: ProxyConfig) {
        // Apply synchronously so the very next request uses the new route without waiting for DataStore I/O.
        NetworkProxyManager.updateConfig(config, repository.context)
        viewModelScope.launch {
            repository.updateProxyConfig(config)
        }
    }

    class Factory(private val repository: SettingsRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(repository) as T
        }
    }

    companion object {
        fun provideFactory(repository: SettingsRepository): ViewModelProvider.Factory =
            Factory(repository)
    }
}
