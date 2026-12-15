package com.mmdparsadev.cheghad

import android.content.Context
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
import androidx.test.core.app.ApplicationProvider
import com.mmdparsadev.cheghad.data.repository.SettingsRepository
import com.mmdparsadev.cheghad.ui.settings.AutoRefreshSettingsCard
import com.mmdparsadev.cheghad.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "en")
class AutoRefreshSettingsRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var appContext: Context

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun settingsRepository_persistsAutoRefreshAndClampsMinimumIntervals() = runBlocking {
        val repository = SettingsRepository(appContext)
        repository.updateAutoRefreshEnabled(false)
        repository.updateAutoRefreshForegroundSeconds(5)
        repository.updateAutoRefreshBackgroundMinutes(5)

        val clamped = repository.settingsFlow.first()
        assertFalse(clamped.autoRefreshEnabled)
        assertEquals(30, clamped.autoRefreshForegroundSeconds)
        assertEquals(15, clamped.autoRefreshBackgroundMinutes)

        repository.updateAutoRefreshEnabled(true)
        repository.updateAutoRefreshForegroundSeconds(300)
        repository.updateAutoRefreshBackgroundMinutes(60)

        val updated = repository.settingsFlow.first()
        assertTrue(updated.autoRefreshEnabled)
        assertEquals(300, updated.autoRefreshForegroundSeconds)
        assertEquals(60, updated.autoRefreshBackgroundMinutes)
    }

    @Test
    fun autoRefreshSettingsCard_togglesOptionsAndSelectsForegroundAndBackgroundIntervals() {
        var enabled by mutableStateOf(false)
        var foregroundSeconds by mutableIntStateOf(180)
        var backgroundMinutes by mutableIntStateOf(15)

        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    AutoRefreshSettingsCard(
                        enabled = enabled,
                        onEnabledChanged = { enabled = it },
                        foregroundIntervalSeconds = foregroundSeconds,
                        onForegroundIntervalChanged = { foregroundSeconds = it },
                        backgroundIntervalMinutes = backgroundMinutes,
                        onBackgroundIntervalChanged = { backgroundMinutes = it },
                        digitType = "en"
                    )
                }
            }
        }

        val foregroundTitle = appContext.getString(R.string.settings_auto_refresh_foreground)
        val backgroundTitle = appContext.getString(R.string.settings_auto_refresh_background)
        val enableTitle = appContext.getString(R.string.settings_auto_refresh_enable)

        composeTestRule.onAllNodesWithText(foregroundTitle).assertCountEquals(0)
        composeTestRule.onAllNodesWithText(backgroundTitle).assertCountEquals(0)

        composeTestRule.onNodeWithText(enableTitle).performScrollTo().performClick()
        assertTrue(enabled)

        composeTestRule.onNodeWithText(foregroundTitle).assertIsDisplayed()
        composeTestRule.onNodeWithText(backgroundTitle).assertIsDisplayed()

        composeTestRule.onNodeWithText("30s").performScrollTo().performClick()
        assertEquals(30, foregroundSeconds)

        composeTestRule.onNodeWithText("60m").performScrollTo().performClick()
        assertEquals(60, backgroundMinutes)
    }
}
