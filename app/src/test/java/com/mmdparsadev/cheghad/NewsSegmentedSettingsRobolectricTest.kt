package com.mmdparsadev.cheghad

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.mmdparsadev.cheghad.data.models.NewsCategory
import com.mmdparsadev.cheghad.data.repository.NewsRepository
import com.mmdparsadev.cheghad.ui.settings.NewsAgenciesBottomSheet
import com.mmdparsadev.cheghad.ui.settings.SettingsNewsAndFooterSection
import com.mmdparsadev.cheghad.ui.theme.MyApplicationTheme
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
class NewsSegmentedSettingsRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var appContext: Context

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun settingsNewsCategories_rendersSegmentedListItemsAndTogglesState() {
        var disabledCategories by mutableStateOf(setOf(NewsCategory.Crypto.name))
        var agenciesSheetOpened = false
        var downloadBeta by mutableStateOf(false)
        var checkForUpdatesClicked = false

        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    SettingsNewsAndFooterSection(
                        isTv = false,
                        disabledNewsCategories = disabledCategories,
                        onDisabledNewsCategoriesChanged = { disabledCategories = it },
                        onShowAgenciesSheetChanged = { agenciesSheetOpened = it },
                        downloadBetaVersions = downloadBeta,
                        onDownloadBetaVersionsChanged = { downloadBeta = it },
                        isCheckingUpdates = false,
                        onCheckForUpdates = { checkForUpdatesClicked = true }
                    )
                }
            }
        }

        val economicLabel = appContext.getString(R.string.news_category_economic)
        val cryptoLabel = appContext.getString(R.string.news_category_crypto)

        composeTestRule.onNodeWithText(economicLabel).performScrollTo().assertIsDisplayed()
            .assertIsOn()
        composeTestRule.onNodeWithText(cryptoLabel).performScrollTo().assertIsDisplayed()
            .assertIsOff()

        composeTestRule.onNodeWithText(economicLabel).performClick()
        assertTrue(disabledCategories.contains(NewsCategory.Economic.name))

        composeTestRule.onNodeWithText(cryptoLabel).performClick()
        assertFalse(disabledCategories.contains(NewsCategory.Crypto.name))

        composeTestRule.onNodeWithText(appContext.getString(R.string.settings_manage_agencies))
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        assertTrue(agenciesSheetOpened)

        if (BuildConfig.ENABLE_SELF_UPDATE) {
            val betaLabel = appContext.getString(R.string.settings_update_beta_title)
            composeTestRule.onNodeWithText(betaLabel).performScrollTo().assertIsDisplayed()
                .assertIsOff()
            composeTestRule.onNodeWithText(betaLabel).performClick()
            assertTrue(downloadBeta)

            composeTestRule.onNodeWithText(appContext.getString(R.string.settings_update_check_btn))
                .performScrollTo()
                .assertIsDisplayed()
                .performClick()
            assertTrue(checkForUpdatesClicked)
        }
    }

    @Test
    fun newsAgenciesBottomSheet_rendersSegmentedListItemsAndTogglesState() {
        var disabledAgencies by mutableStateOf(setOf("irna"))

        composeTestRule.setContent {
            MyApplicationTheme {
                NewsAgenciesBottomSheet(
                    disabledNewsAgencies = disabledAgencies,
                    onDisabledNewsAgenciesChanged = { disabledAgencies = it },
                    onDismiss = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        val firstAgency = NewsRepository.AGENCIES.first().nameEn
        composeTestRule.onNodeWithText(firstAgency).assertIsDisplayed().assertIsOn()
        composeTestRule.onNodeWithText("IRNA").performScrollTo().assertIsDisplayed().assertIsOff()

        composeTestRule.onNodeWithText("IRNA").performClick()
        assertFalse(disabledAgencies.contains("irna"))

        composeTestRule.onNodeWithText(appContext.getString(R.string.settings_news_disable_all))
            .performClick()
        assertEquals(NewsRepository.AGENCIES.map { it.id }.toSet(), disabledAgencies)

        composeTestRule.onNodeWithText(appContext.getString(R.string.settings_news_enable_all))
            .performClick()
        assertTrue(disabledAgencies.isEmpty())
    }
}
