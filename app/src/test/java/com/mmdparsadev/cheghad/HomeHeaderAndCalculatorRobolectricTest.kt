package com.mmdparsadev.cheghad

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.mmdparsadev.cheghad.data.models.CurrencyItem
import com.mmdparsadev.cheghad.data.models.CurrencyType
import com.mmdparsadev.cheghad.data.models.PriceDirection
import com.mmdparsadev.cheghad.ui.calculator.CalculatorEquivalentsSegmentedList
import com.mmdparsadev.cheghad.ui.calculator.CalculatorTotalValueSegmentedItem
import com.mmdparsadev.cheghad.ui.home.MarketTopAppBar
import com.mmdparsadev.cheghad.ui.theme.MyApplicationTheme
import com.mmdparsadev.cheghad.ui.viewmodel.CurrencyUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "en")
class HomeHeaderAndCalculatorRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun marketTopAppBar_usesLastUpdateTimestampAndEnglishDigits() {
        val cal = Calendar.getInstance(TimeZone.getDefault(), Locale.US).apply {
            set(2025, Calendar.MARCH, 20, 9, 15, 30)
            set(Calendar.MILLISECOND, 0)
        }
        val state = CurrencyUiState(
            lastUpdatedTime = "09:15:30",
            lastUpdatedTimestampMs = cal.timeInMillis
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                MarketTopAppBar(
                    uiState = state,
                    isEditingHome = false,
                    onEditHome = {},
                    calendarType = "jalali",
                    digitType = "en"
                )
            }
        }

        composeTestRule.onNodeWithText("Last update: 30 Esfand 1403 • 09:15:30").assertIsDisplayed()
    }

    @Test
    fun calculatorSegmentedItems_renderTotalAndEquivalentsAndSaveAction() {
        var saveClicked = false
        val items = listOf(
            CurrencyItem(
                id = "USD",
                symbol = "USD",
                title = "US Dollar",
                currentPrice = 100_000.0,
                previousPrice = 100_000.0,
                changeAmount = 0.0,
                changePercentage = 0.0,
                priceDirection = PriceDirection.Unchanged,
                lastUpdatedTimestamp = 0L,
                iconUrl = "",
                category = CurrencyType.Currency
            ),
            CurrencyItem(
                id = "EUR",
                symbol = "EUR",
                title = "Euro",
                currentPrice = 200_000.0,
                previousPrice = 200_000.0,
                changeAmount = 0.0,
                changePercentage = 0.0,
                priceDirection = PriceDirection.Unchanged,
                lastUpdatedTimestamp = 0L,
                iconUrl = "",
                category = CurrencyType.Currency
            )
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                androidx.compose.foundation.layout.Column {
                    CalculatorTotalValueSegmentedItem(
                        totalToman = 500_000.0,
                        digitType = "en",
                        isTv = false,
                        onSaveClick = { saveClicked = true }
                    )
                    CalculatorEquivalentsSegmentedList(
                        convertibleItems = items,
                        usdTomanRate = 100_000.0,
                        tomanEntered = 500_000.0,
                        isTomanOverflow = false,
                        digitType = "en"
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("500,000 Toman").assertIsDisplayed()
        composeTestRule.onNodeWithText("5.0000 USD").assertIsDisplayed()
        composeTestRule.onNodeWithText("2.5000 EUR").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Save").performClick()
        assertTrue(saveClicked)
    }
}
