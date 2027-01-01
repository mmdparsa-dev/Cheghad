package com.mmdparsadev.cheghad.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mmdparsadev.cheghad.data.api.NetworkProxyManager
import com.mmdparsadev.cheghad.data.api.ProxyConfig
import com.mmdparsadev.cheghad.data.api.ProxyProtocol
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(val context: Context) {
    private object PreferencesKeys {
        val APP_THEME_MODE = stringPreferencesKey("app_theme_mode")
        val COLOR_SEED = stringPreferencesKey("color_seed")
        val CALENDAR_TYPE = stringPreferencesKey("calendar_type")
        val DIGIT_TYPE = stringPreferencesKey("digit_type")
        val COLOR_SCHEME_MODE = stringPreferencesKey("color_scheme_mode")
        val LOCKSCREEN_WIDGET_CURRENCY_ID = stringPreferencesKey("lockscreen_widget_currency_id")
        val LOCKSCREEN_WIDGET_THEME = stringPreferencesKey("lockscreen_widget_theme")
        val DOWNLOAD_BETA_VERSIONS = booleanPreferencesKey("download_beta_versions")
        val NEWS_ENABLED = booleanPreferencesKey("news_enabled")
        val CANDLE_BULLISH_COLOR = stringPreferencesKey("candle_bullish_color")
        val CANDLE_BEARISH_COLOR = stringPreferencesKey("candle_bearish_color")
        val ASSET_CLICK_ACTION = stringPreferencesKey("asset_click_action")
        val LIVE_NOTIFICATION_ENABLED = booleanPreferencesKey("live_notification_enabled")
        val LIVE_NOTIFICATION_CURRENCY_SYMBOL =
            stringPreferencesKey("live_notification_currency_symbol")
        val LIVE_NOTIFICATION_SHOW_ON_LOCKSCREEN =
            booleanPreferencesKey("live_notification_show_on_lockscreen")
        val AUTO_REFRESH_ENABLED = booleanPreferencesKey("auto_refresh_enabled")
        val AUTO_REFRESH_FOREGROUND_SECONDS =
            intPreferencesKey("auto_refresh_foreground_seconds")
        val AUTO_REFRESH_BACKGROUND_MINUTES =
            intPreferencesKey("auto_refresh_background_minutes")
        val PROXY_ENABLED = booleanPreferencesKey("proxy_enabled")
        val PROXY_TYPE = stringPreferencesKey("proxy_type")
        val PROXY_HOST = stringPreferencesKey("proxy_host")
        val PROXY_PORT = intPreferencesKey("proxy_port")
        val PROXY_USERNAME = stringPreferencesKey("proxy_username")
        val PROXY_PASSWORD = stringPreferencesKey("proxy_password")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val themeMode = preferences[PreferencesKeys.APP_THEME_MODE] ?: "system"
            val colorSeed = preferences[PreferencesKeys.COLOR_SEED] ?: "DEFAULT"
            val calendarType = preferences[PreferencesKeys.CALENDAR_TYPE] ?: "jalali"
            val digitType = preferences[PreferencesKeys.DIGIT_TYPE] ?: "fa"
            val colorSchemeMode = preferences[PreferencesKeys.COLOR_SCHEME_MODE] ?: "standard"
            val lockscreenWidgetCurrencyId =
                preferences[PreferencesKeys.LOCKSCREEN_WIDGET_CURRENCY_ID] ?: "USD"
            val lockscreenWidgetTheme =
                preferences[PreferencesKeys.LOCKSCREEN_WIDGET_THEME] ?: "glassy"
            val downloadBetaVersions = preferences[PreferencesKeys.DOWNLOAD_BETA_VERSIONS] ?: false
            val newsEnabled = preferences[PreferencesKeys.NEWS_ENABLED] ?: false
            val candleBullishColor = preferences[PreferencesKeys.CANDLE_BULLISH_COLOR] ?: "#00C853"
            val candleBearishColor = preferences[PreferencesKeys.CANDLE_BEARISH_COLOR] ?: "#FF3D00"
            val assetClickAction = preferences[PreferencesKeys.ASSET_CLICK_ACTION] ?: "simple"
            val liveNotificationEnabled =
                preferences[PreferencesKeys.LIVE_NOTIFICATION_ENABLED] ?: false
            val liveNotificationCurrencySymbol =
                preferences[PreferencesKeys.LIVE_NOTIFICATION_CURRENCY_SYMBOL] ?: "USD"
            val liveNotificationShowOnLockscreen =
                preferences[PreferencesKeys.LIVE_NOTIFICATION_SHOW_ON_LOCKSCREEN] ?: true
            val autoRefreshEnabled =
                preferences[PreferencesKeys.AUTO_REFRESH_ENABLED] ?: true
            val autoRefreshForegroundSeconds =
                (preferences[PreferencesKeys.AUTO_REFRESH_FOREGROUND_SECONDS] ?: 180)
                    .coerceAtLeast(30)
            val autoRefreshBackgroundMinutes =
                (preferences[PreferencesKeys.AUTO_REFRESH_BACKGROUND_MINUTES] ?: 15)
                    .coerceAtLeast(15)
            val proxyConfig = ProxyConfig(
                enabled = preferences[PreferencesKeys.PROXY_ENABLED] ?: false,
                type = ProxyProtocol.fromId(preferences[PreferencesKeys.PROXY_TYPE]),
                host = preferences[PreferencesKeys.PROXY_HOST] ?: ProxyConfig.DEFAULT_HOST,
                port = (preferences[PreferencesKeys.PROXY_PORT] ?: ProxyConfig.DEFAULT_PORT)
                    .coerceIn(1, 65535),
                username = preferences[PreferencesKeys.PROXY_USERNAME] ?: "",
                password = preferences[PreferencesKeys.PROXY_PASSWORD] ?: ""
            )

            UserSettings(
                themeMode = themeMode,
                colorSeed = colorSeed,
                calendarType = calendarType,
                digitType = digitType,
                colorSchemeMode = colorSchemeMode,
                lockscreenWidgetCurrencyId = lockscreenWidgetCurrencyId,
                lockscreenWidgetTheme = lockscreenWidgetTheme,
                downloadBetaVersions = downloadBetaVersions,
                newsEnabled = newsEnabled,
                candleBullishColor = candleBullishColor,
                candleBearishColor = candleBearishColor,
                assetClickAction = assetClickAction,
                liveNotificationEnabled = liveNotificationEnabled,
                liveNotificationCurrencySymbol = liveNotificationCurrencySymbol,
                liveNotificationShowOnLockscreen = liveNotificationShowOnLockscreen,
                autoRefreshEnabled = autoRefreshEnabled,
                autoRefreshForegroundSeconds = autoRefreshForegroundSeconds,
                autoRefreshBackgroundMinutes = autoRefreshBackgroundMinutes,
                proxyConfig = proxyConfig,
                isLoaded = true,
            )
        }

    suspend fun updateThemeMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.APP_THEME_MODE] = mode
        }
    }

    suspend fun updateColorSeed(seedName: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.COLOR_SEED] = seedName
        }
    }

    suspend fun updateCalendarType(type: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CALENDAR_TYPE] = type
        }
    }

    suspend fun updateDigitType(type: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DIGIT_TYPE] = type
        }
    }

    suspend fun updateColorSchemeMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.COLOR_SCHEME_MODE] = mode
        }
    }

    suspend fun updateLockscreenWidgetCurrencyId(id: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LOCKSCREEN_WIDGET_CURRENCY_ID] = id
        }
    }

    suspend fun updateLockscreenWidgetTheme(theme: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LOCKSCREEN_WIDGET_THEME] = theme
        }
    }

    suspend fun updateDownloadBetaVersions(download: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DOWNLOAD_BETA_VERSIONS] = download
        }
    }

    suspend fun updateNewsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.NEWS_ENABLED] = enabled
        }
    }

    suspend fun updateCandleBullishColor(color: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CANDLE_BULLISH_COLOR] = color
        }
    }

    suspend fun updateCandleBearishColor(color: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CANDLE_BEARISH_COLOR] = color
        }
    }

    suspend fun updateAssetClickAction(action: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ASSET_CLICK_ACTION] = action
        }
    }

    suspend fun updateLiveNotificationEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LIVE_NOTIFICATION_ENABLED] = enabled
        }
    }

    suspend fun updateLiveNotificationCurrencySymbol(symbol: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LIVE_NOTIFICATION_CURRENCY_SYMBOL] = symbol
        }
    }

    suspend fun updateLiveNotificationShowOnLockscreen(show: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LIVE_NOTIFICATION_SHOW_ON_LOCKSCREEN] = show
        }
    }

    suspend fun updateAutoRefreshEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_REFRESH_ENABLED] = enabled
        }
    }

    suspend fun updateAutoRefreshForegroundSeconds(seconds: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_REFRESH_FOREGROUND_SECONDS] = seconds.coerceAtLeast(30)
        }
    }

    suspend fun updateAutoRefreshBackgroundMinutes(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_REFRESH_BACKGROUND_MINUTES] = minutes.coerceAtLeast(15)
        }
    }

    suspend fun updateProxyConfig(config: ProxyConfig) {
        val sanitized = config.copy(
            host = config.trimmedHost,
            port = config.port.coerceIn(1, 65535)
        )
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PROXY_ENABLED] = sanitized.enabled
            preferences[PreferencesKeys.PROXY_TYPE] = sanitized.type.id
            preferences[PreferencesKeys.PROXY_HOST] = sanitized.host
            preferences[PreferencesKeys.PROXY_PORT] = sanitized.port
            preferences[PreferencesKeys.PROXY_USERNAME] = sanitized.username
            preferences[PreferencesKeys.PROXY_PASSWORD] = sanitized.password
        }
        NetworkProxyManager.updateConfig(sanitized, context)
    }
}

data class UserSettings(
    val themeMode: String,
    val colorSeed: String,
    val calendarType: String,
    val digitType: String,
    val colorSchemeMode: String,
    val lockscreenWidgetCurrencyId: String = "USD",
    val lockscreenWidgetTheme: String = "glassy",
    val downloadBetaVersions: Boolean = false,
    val newsEnabled: Boolean = false,
    val candleBullishColor: String = "#00C853",
    val candleBearishColor: String = "#FF3D00",
    val assetClickAction: String = "simple",
    val liveNotificationEnabled: Boolean = false,
    val liveNotificationCurrencySymbol: String = "USD",
    val liveNotificationShowOnLockscreen: Boolean = true,
    val autoRefreshEnabled: Boolean = true,
    val autoRefreshForegroundSeconds: Int = 180,
    val autoRefreshBackgroundMinutes: Int = 15,
    val proxyConfig: ProxyConfig = ProxyConfig(),
    val isLoaded: Boolean = false
)
