package com.novavpn.features.settings

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.novavpn.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThemePreferenceTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun themeSelection_persistsAcrossActivityRecreation() {
        composeRule.onNodeWithTag("bottom_nav_settings").performClick()

        composeRule.onNodeWithTag("theme_DARK").performClick()
        awaitThemeSelected("theme_DARK")

        composeRule.activityRule.scenario.recreate()

        composeRule.onNodeWithTag("bottom_nav_settings").performClick()
        awaitThemeSelected("theme_DARK")

        // Restore the default so other tests are not affected by persisted state.
        composeRule.onNodeWithTag("theme_SYSTEM").performClick()
        awaitThemeSelected("theme_SYSTEM")
    }

    /**
     * The selection comes from a DataStore flow, so it can lag behind the click.
     * Poll the semantics tree instead of asserting immediately.
     */
    private fun awaitThemeSelected(tag: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag(tag)
                .fetchSemanticsNodes()
                .any { node -> node.config.getOrNull(SemanticsProperties.Selected) == true }
        }
    }
}
