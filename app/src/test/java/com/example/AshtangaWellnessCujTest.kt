package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.hasTestTag
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AshtangaWellnessCujTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun completeOnboardingIfShown() {
        composeRule.waitForIdle()
        // Advance through the 3-step onboarding walkthrough when first launched
        repeat(2) {
            val nextNodes = composeRule.onAllNodes(hasTestTag("onboarding_next_button")).fetchSemanticsNodes()
            if (nextNodes.isNotEmpty()) {
                composeRule.onNodeWithTag("onboarding_next_button").performClick()
                composeRule.waitForIdle()
            }
        }
        val acceptNodes = composeRule.onAllNodes(hasTestTag("accept_disclaimer_button")).fetchSemanticsNodes()
        if (acceptNodes.isNotEmpty()) {
            composeRule.onNodeWithTag("accept_disclaimer_button").performClick()
            composeRule.waitForIdle()
        }
    }

    @Test
    fun `real user end-to-end journey across all five tabs and interactive tools`() {
        // 1. Onboarding walkthrough -> Today Dashboard
        completeOnboardingIfShown()
        composeRule.onNodeWithTag("today_dashboard_list").assertIsDisplayed()
        composeRule.onNodeWithTag("active_dosha_clock_card").assertIsDisplayed()

        // Open Beginner Guide & Glossary sheet from Today and close it
        composeRule.onNodeWithTag("open_beginner_guide_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Quick Beginner's Guide").assertIsDisplayed()
        composeRule.onNodeWithTag("close_guide_sheet_button").performClick()
        composeRule.waitForIdle()

        // 2. Routine Tab (Dinacharya): toggle Urban Mode, check off step 1, verify progress
        composeRule.onNodeWithTag("nav_bar_dinacharya_tracker").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dinacharya_screen_list").assertIsDisplayed()
        composeRule.onNodeWithTag("toggle_urban_mode").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dinacharya_check_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("1 of 8 done today").assertIsDisplayed()

        // 3. Meals Tab: Water Timer + Food Checker sub-tab
        composeRule.onNodeWithTag("nav_bar_water_and_meals").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_just_finished_eating").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_reset_meal_timer").assertIsDisplayed()

        // Switch to Food Checker sub-tab and test Milk + Banana (AVOID) and Milk + Turmeric/Ginger (SAFE)
        composeRule.onNodeWithTag("meals_subtab_checker").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("viruddha_checker_card").assertIsDisplayed()
        composeRule.onNodeWithTag("preset_milk_banana").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("AVOID").assertIsDisplayed()

        composeRule.onNodeWithTag("preset_milk_turmeric_ginger").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("SAFE • WHOLESOME").assertIsDisplayed()

        // 4. Seasons Tab: select Varsha (Monsoon) and check Ritusandhi alert
        composeRule.onNodeWithTag("nav_bar_ritucharya_seasons").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ritusandhi_alert_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("season_chip_varsha").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("selected_ritu_detail_varsha").assertIsDisplayed()

        // 5. Tips Library Tab: filter 13 Urges and search globally for 'flatus'
        composeRule.onNodeWithTag("nav_bar_tip_library").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tip_filter_thirteen_urges").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tip_library_list")
            .performScrollToNode(hasTestTag("natural_urge_card_1"))
        composeRule.onNodeWithTag("natural_urge_card_1").assertIsDisplayed()

        // Switch back to All Tips and verify global search finds specific Natural Urge ('flatus')
        composeRule.onNodeWithTag("tip_filter_all").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tip_library_search_input").performTextInput("flatus")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("natural_urge_card_1").assertIsDisplayed()
    }
}
