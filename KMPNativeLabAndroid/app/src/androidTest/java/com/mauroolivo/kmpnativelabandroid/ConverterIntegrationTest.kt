package com.mauroolivo.kmpnativelabandroid

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import org.junit.Rule
import org.junit.Test

class ConverterIntegrationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun sharedResultIsDisplayedAndUpdatesWhenAmountChanges() {
        composeRule.onNodeWithText("Result: 108.50 USD").assertIsDisplayed()
        composeRule.onNodeWithText("100.00").performTextReplacement("1.00")
        composeRule.onNodeWithText("Result: 1.09 USD").assertIsDisplayed()
    }

    @Test
    fun sharedValidationErrorIsDisplayed() {
        composeRule.onNodeWithText("100.00").performTextReplacement("1.234")
        composeRule.onNodeWithText(
            "Enter a nonnegative amount with up to two decimal places using a dot."
        ).assertIsDisplayed()
    }

    @Test
    fun asyncRateCanRefreshAndObserveFixtureUpdates() {
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Loaded rate: 1.085000 EUR to USD")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Loaded rate: 1.085000 EUR to USD").assertIsDisplayed()
        composeRule.onNodeWithText("Refresh rate").performClick()
        composeRule.onNodeWithText("Loading rate").assertIsDisplayed()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Loaded rate: 1.085000 EUR to USD")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Loaded rate: 1.085000 EUR to USD").assertIsDisplayed()

        composeRule.onNodeWithText("Observe updates").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Latest update: 1.090000 EUR to USD")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Latest update: 1.090000 EUR to USD").assertIsDisplayed()
    }

    @Test
    fun selectedSharedCurrenciesSurviveRecreationAndDisplayMissingRate() {
        composeRule.onNodeWithText("EUR").performClick()
        composeRule.onAllNodesWithText("USD")[1].performClick()
        composeRule.onNodeWithText("Result: 100.00 USD").assertIsDisplayed()

        composeRule.activityRule.scenario.recreate()

        composeRule.onNodeWithText("Result: 100.00 USD").assertIsDisplayed()
        composeRule.onAllNodesWithText("USD")[1].performClick()
        composeRule.onNodeWithText("EUR").performClick()
        composeRule.onNodeWithText("No fixture rate is available for this currency pair.").assertIsDisplayed()
    }
}
