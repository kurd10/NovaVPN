package com.novavpn.features.home

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.novavpn.core.designsystem.theme.NovaVpnTheme
import com.novavpn.domain.models.ServerLocation
import com.novavpn.domain.models.ServerTier
import com.novavpn.domain.models.VpnConnectionState
import com.novavpn.domain.models.VpnSession
import java.time.Instant
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val server = ServerLocation(
        id = "test-de-fra",
        countryCode = "DE",
        countryName = "Germany",
        city = "Frankfurt",
        tier = ServerTier.FREE,
        isAvailable = true,
    )

    @Test
    fun unconfiguredProvider_offersNoConnection() {
        composeRule.setContent {
            NovaVpnTheme {
                HomeContent(
                    state = HomeUiState(),
                    onConnect = {},
                    onDisconnect = {},
                    onNavigateToLocations = {},
                )
            }
        }

        composeRule.onNodeWithText("VPN not available").assertIsDisplayed()
        composeRule
            .onNodeWithText("No VPN provider is integrated. A connection cannot be created yet.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Connect").assertIsNotEnabled()
        composeRule.onNodeWithText("Start demo session").assertDoesNotExist()
    }

    @Test
    fun connectedDemoSession_isStillLabelledAndHasNoInventedStatistics() {
        // Defensive UI guard: even if a demo provider were ever bound, it must be labelled.
        composeRule.setContent {
            NovaVpnTheme {
                HomeContent(
                    state = HomeUiState(
                        connection = VpnConnectionState.Connected(
                            VpnSession(
                                server = server,
                                connectedAt = Instant.now(),
                                isDemo = true,
                                stats = null,
                            ),
                        ),
                        selectedServer = server,
                        isProviderConfigured = true,
                    ),
                    onConnect = {},
                    onDisconnect = {},
                    onNavigateToLocations = {},
                )
            }
        }

        composeRule.onNodeWithText("Demo session active").assertIsDisplayed()
        composeRule.onNodeWithText("This is a simulated session. No VPN traffic is protected.").assertIsDisplayed()
        composeRule.onNodeWithText("Demo session").assertIsDisplayed()
        // Download, upload, latency and load are all marked unavailable, never estimated.
        composeRule.onAllNodesWithText("Unavailable").assertCountEquals(4)
    }
}
