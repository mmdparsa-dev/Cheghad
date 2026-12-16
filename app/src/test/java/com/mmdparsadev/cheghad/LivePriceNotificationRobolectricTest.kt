package com.mmdparsadev.cheghad

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.app.NotificationCompat
import androidx.test.core.app.ApplicationProvider
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.CurrencyType
import com.mmdparsadev.cheghad.data.models.PriceDirection
import com.mmdparsadev.cheghad.data.repository.SettingsRepository
import com.mmdparsadev.cheghad.data.repository.UserSettings
import com.mmdparsadev.cheghad.notifications.LivePriceNotificationManager
import com.mmdparsadev.cheghad.ui.settings.LiveNotificationSettingsCard
import com.mmdparsadev.cheghad.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "en")
class LivePriceNotificationRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var appContext: Application
    private lateinit var notificationManager: NotificationManager

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        notificationManager =
            appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        Shadows.shadowOf(appContext).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun sampleItem(
        symbol: String = "BTC",
        title: String = "Bitcoin",
        price: Double = 18_450_000_000.0
    ): CurrencyItem = CurrencyItem(
        id = symbol,
        symbol = symbol,
        title = title,
        currentPrice = price,
        previousPrice = price * 0.98,
        changeAmount = price * 0.02,
        changePercentage = 2.04,
        priceDirection = PriceDirection.Up,
        lastUpdatedTimestamp = System.currentTimeMillis(),
        iconUrl = "",
        category = CurrencyType.Crypto
    )

    private fun sampleSettings(
        enabled: Boolean = true,
        symbol: String = "BTC",
        intervalMinutes: Int = 15,
        showOnLockscreen: Boolean = true,
        digitType: String = "en"
    ): UserSettings = UserSettings(
        themeMode = "system",
        colorSeed = "DEFAULT",
        calendarType = "jalali",
        digitType = digitType,
        colorSchemeMode = "standard",
        liveNotificationEnabled = enabled,
        liveNotificationCurrencySymbol = symbol,
        liveNotificationIntervalMinutes = intervalMinutes,
        liveNotificationShowOnLockscreen = showOnLockscreen,
        isLoaded = true
    )

    @Test
    fun manifestDeclaresPostPromotedNotificationsPermission() {
        val packageInfo = appContext.packageManager.getPackageInfo(
            appContext.packageName,
            PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
        )
        val requested = packageInfo.requestedPermissions?.toSet().orEmpty()
        assertTrue(requested.contains(Manifest.permission.POST_PROMOTED_NOTIFICATIONS))
    }

    @Test
    fun buildAndShowLiveNotification_configuresOfficialAndroid16PromotionAndLockscreen() {
        val items = listOf(
            sampleItem("USD", "US Dollar", 142_800.0),
            sampleItem("BTC", "Bitcoin", 18_450_000_000.0)
        )

        val postedPublic = LivePriceNotificationManager.showOrUpdate(
            appContext,
            items,
            sampleSettings(
                enabled = true,
                symbol = "BTC",
                showOnLockscreen = true,
                digitType = "en"
            )
        )
        assertTrue(postedPublic)

        val shadowNm = Shadows.shadowOf(notificationManager)
        val notification = shadowNm.getNotification(LivePriceNotificationManager.NOTIFICATION_ID)
        assertNotNull(notification)
        assertTrue(NotificationCompat.isRequestPromotedOngoing(notification))
        assertTrue((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0)
        assertEquals("18.4b", NotificationCompat.getShortCriticalText(notification))
        assertEquals(Notification.VISIBILITY_PUBLIC, notification.visibility)
        val bigText =
            notification.extras.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT)?.toString()
                .orEmpty()
        assertFalse(bigText.contains("Every 15 min"))
        assertFalse(bigText.contains("15 min"))

        val channel =
            notificationManager.getNotificationChannel(LivePriceNotificationManager.CHANNEL_ID)
        assertNotNull(channel)
        assertTrue(channel.importance != NotificationManager.IMPORTANCE_MIN)

        val postedPrivate = LivePriceNotificationManager.showOrUpdate(
            appContext,
            items,
            sampleSettings(
                enabled = true,
                symbol = "BTC",
                showOnLockscreen = false,
                digitType = "fa"
            )
        )
        assertTrue(postedPrivate)
        val updatedNotification =
            shadowNm.getNotification(LivePriceNotificationManager.NOTIFICATION_ID)
        assertEquals(Notification.VISIBILITY_SECRET, updatedNotification.visibility)
        assertEquals("۱۸.۴b", NotificationCompat.getShortCriticalText(updatedNotification))

        val cancelled = LivePriceNotificationManager.showOrUpdate(
            appContext,
            items,
            sampleSettings(enabled = false)
        )
        assertFalse(cancelled)
        assertNull(shadowNm.getNotification(LivePriceNotificationManager.NOTIFICATION_ID))
    }

    @Test
    fun createPromotionSettingsIntent_targetsOfficialApi36Action() {
        val intent = LivePriceNotificationManager.createPromotionSettingsIntent(appContext)
        assertEquals(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS, intent.action)
        assertEquals(appContext.packageName, intent.getStringExtra(Settings.EXTRA_APP_PACKAGE))
    }

    @Test
    fun settingsRepository_persistsLiveNotificationOptionsAndClampsMinInterval() = runBlocking {
        val repository = SettingsRepository(appContext)
        repository.updateLiveNotificationEnabled(true)
        repository.updateLiveNotificationCurrencySymbol("BTC")
        repository.updateLiveNotificationIntervalMinutes(5)
        repository.updateLiveNotificationShowOnLockscreen(false)

        (val liveNotificationEnabled, val liveNotificationCurrencySymbol, val liveNotificationIntervalMinutes, val liveNotificationShowOnLockscreen) = repository.settingsFlow.first()
        assertTrue(liveNotificationEnabled)
        assertEquals("BTC", liveNotificationCurrencySymbol)
        assertEquals(15, liveNotificationIntervalMinutes)
        assertFalse(liveNotificationShowOnLockscreen)

        repository.updateLiveNotificationIntervalMinutes(60)
        val updated = repository.settingsFlow.first()
        assertEquals(60, updated.liveNotificationIntervalMinutes)
    }

    @Test
    fun liveNotificationSettingsCard_showsSubSettingsOnlyWhenEnabledAndFiresCallbacks() {
        var enabled by mutableStateOf(false)
        var selectedCurrency by mutableStateOf("USD")
        var interval by mutableIntStateOf(15)
        var showOnLockscreen by mutableStateOf(true)

        val currencies = listOf(
            sampleItem("USD", "US Dollar", 92_500.0),
            sampleItem("BTC", "Bitcoin", 18_450_000_000.0)
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    LiveNotificationSettingsCard(
                        enabled = enabled,
                        onEnabledChanged = { enabled = it },
                        selectedCurrencySymbol = selectedCurrency,
                        onCurrencySelected = { selectedCurrency = it },
                        intervalMinutes = interval,
                        onIntervalChanged = { interval = it },
                        showOnLockscreen = showOnLockscreen,
                        onShowOnLockscreenChanged = { showOnLockscreen = it },
                        onRefreshNotification = {},
                        digitType = "en",
                        allCurrencies = currencies
                    )
                }
            }
        }

        val intervalTitle = appContext.getString(R.string.settings_live_notification_interval)
        val lockscreenTitle = appContext.getString(R.string.settings_live_notification_lockscreen)
        val enableTitle = appContext.getString(R.string.settings_live_notification_enable)

        composeTestRule.onAllNodesWithText(intervalTitle).assertCountEquals(0)
        composeTestRule.onNodeWithText(enableTitle).performScrollTo().performClick()
        assertTrue(enabled)

        composeTestRule.onNodeWithText(intervalTitle).assertIsDisplayed()
        composeTestRule.onNodeWithText("Bitcoin").performScrollTo().performClick()
        assertEquals("BTC", selectedCurrency)

        composeTestRule.onNodeWithText("60m").performScrollTo().performClick()
        assertEquals(60, interval)

        composeTestRule.onNodeWithText(lockscreenTitle).performScrollTo().performClick()
        assertFalse(showOnLockscreen)
    }
}
