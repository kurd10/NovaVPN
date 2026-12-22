package com.novavpn

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NovaVpnNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun home_showsProviderNotConfigured() {
        composeRule.onNodeWithText("VPN not available").assertIsDisplayed()
        composeRule
            .onNodeWithText("No VPN provider is integrated. A connection cannot be created yet.")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun bottomNavigation_opensEveryTopLevelDestination() {
        composeRule.onNodeWithTag("bottom_nav_locations").performClick()
        composeRule
            .onNodeWithText("Locations will appear after a VPN provider is integrated.")
            .assertIsDisplayed()

        composeRule.onNodeWithTag("bottom_nav_premium").performClick()
        composeRule.onNodeWithText("Plans").assertIsDisplayed()

        composeRule.onNodeWithTag("bottom_nav_profile").performClick()
        composeRule.onNodeWithText("Not signed in").assertIsDisplayed()

        composeRule.onNodeWithTag("bottom_nav_settings").performClick()
        composeRule.onNodeWithText("Appearance").assertIsDisplayed()

        composeRule.onNodeWithTag("bottom_nav_home").performClick()
        composeRule.onNodeWithText("VPN not available").assertIsDisplayed()
    }
}
