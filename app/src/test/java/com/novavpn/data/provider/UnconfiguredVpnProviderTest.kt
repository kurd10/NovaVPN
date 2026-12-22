package com.novavpn.data.provider

import com.novavpn.core.common.AppError
import com.novavpn.core.common.Outcome
import com.novavpn.domain.models.ServerLocation
import com.novavpn.domain.models.ServerTier
import com.novavpn.domain.models.VpnConnectionState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnconfiguredVpnProviderTest {

    private val provider = UnconfiguredVpnProvider()
    private val server = ServerLocation("x", "DE", "Germany", "Berlin", ServerTier.FREE, isAvailable = true)

    @Test
    fun `reports that no provider is configured`() {
        assertFalse(provider.isConfigured)
        assertFalse(provider.isDemo)
    }

    @Test
    fun `provides no locations`() = runTest {
        val catalog = (provider.fetchServerCatalog() as Outcome.Success).value
        assertTrue(catalog.servers.isEmpty())
    }

    @Test
    fun `cannot connect and stays disconnected`() = runTest {
        val result = provider.connect(server)

        assertEquals(AppError.VPN_PROVIDER_NOT_CONFIGURED, (result as Outcome.Failure).error)
        assertEquals(VpnConnectionState.Disconnected, provider.observeConnectionState().first())
    }
}
