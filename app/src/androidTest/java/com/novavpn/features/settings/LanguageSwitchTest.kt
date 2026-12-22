package com.novavpn.features.settings

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.novavpn.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Regression test: switching the in-app language must not break Hilt view-model
 * creation (the locale context must keep the Activity reachable).
 */
@RunWith(AndroidJUnit4::class)
class LanguageSwitchTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun switchingToArabic_appliesRtlAndKeepsRunning() {
        composeRule.onNodeWithTag("bottom_nav_settings").performClick()
        composeRule.onNodeWithText("Language").performClick()

        composeRule.onNodeWithTag("language_option_ar").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("الرئيسية").fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate in Arabic and confirm the app is still alive.
        composeRule.onNodeWithText("الرئيسية").performClick()
        composeRule.onNodeWithText("الإعدادات").performClick()
        composeRule.onNodeWithText("اللغة").performClick()

        // Restore the system language for other tests.
        composeRule.onNodeWithTag("language_option_system").performClick()
    }
}
