package com.novavpn.vpn.manager

import com.novavpn.core.common.Outcome
import com.novavpn.testing.TestServers
import com.novavpn.testing.FakeVpnProvider
import com.novavpn.domain.models.UserPreferences
import com.novavpn.domain.models.VpnConnectionState
import com.novavpn.testing.FakeConnectivityObserver
import com.novavpn.testing.FakePreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VpnConnectionManagerTest {

    private val server = TestServers.servers.first { it.isAvailable }

    /**
     * Background-scope work only runs while the test body is suspended, so let
     * virtual time pass instead of calling advanceUntilIdle.
     */
    private suspend fun TestScope.settle() {
        delay(10_000)
    }

    @Test
    fun `connect selects a default server when none is chosen`() = runTest {
        val provider = FakeVpnProvider()
        val manager = VpnConnectionManager(
            provider = provider,
            preferencesRepository = FakePreferencesRepository(),
            connectivityObserver = FakeConnectivityObserver(),
            appScope = backgroundScope,
        )

        val result = manager.connect()
        settle()

        assertTrue(result is Outcome.Success)
        assertNotNull(manager.selectedServer.value)
        assertTrue(manager.connectionState.value is VpnConnectionState.Connected)
    }

    @Test
    fun `does not reconnect after a drop when the preference is off`() = runTest {
        val provider = FakeVpnProvider()
        val manager = VpnConnectionManager(
            provider = provider,
            preferencesRepository = FakePreferencesRepository(UserPreferences(autoReconnect = false)),
            connectivityObserver = FakeConnectivityObserver(),
            appScope = backgroundScope,
        )
        manager.selectServer(server)
        manager.connect()
        settle()

        provider.simulateUnexpectedDrop()
        settle()

        assertEquals(VpnConnectionState.Disconnected, manager.connectionState.value)
    }

    @Test
    fun `reconnects after an unexpected drop when enabled`() = runTest {
        val provider = FakeVpnProvider()
        val manager = VpnConnectionManager(
            provider = provider,
            preferencesRepository = FakePreferencesRepository(UserPreferences(autoReconnect = true)),
            connectivityObserver = FakeConnectivityObserver(online = true),
            appScope = backgroundScope,
        )
        manager.selectServer(server)
        manager.connect()
        settle()

        provider.simulateUnexpectedDrop()
        settle()

        assertTrue(manager.connectionState.value is VpnConnectionState.Connected)
    }

    @Test
    fun `does not reconnect after a user disconnect even when enabled`() = runTest {
        val provider = FakeVpnProvider()
        val manager = VpnConnectionManager(
            provider = provider,
            preferencesRepository = FakePreferencesRepository(UserPreferences(autoReconnect = true)),
            connectivityObserver = FakeConnectivityObserver(online = true),
            appScope = backgroundScope,
        )
        manager.selectServer(server)
        manager.connect()
        settle()

        manager.disconnect()
        settle()

        assertEquals(VpnConnectionState.Disconnected, manager.connectionState.value)
    }

    @Test
    fun `does not reconnect while offline`() = runTest {
        val provider = FakeVpnProvider()
        val connectivity = FakeConnectivityObserver(online = true)
        val manager = VpnConnectionManager(
            provider = provider,
            preferencesRepository = FakePreferencesRepository(UserPreferences(autoReconnect = true)),
            connectivityObserver = connectivity,
            appScope = backgroundScope,
        )
        manager.selectServer(server)
        manager.connect()
        settle()

        connectivity.online.value = false
        provider.simulateUnexpectedDrop()
        settle()

        assertEquals(VpnConnectionState.Disconnected, manager.connectionState.value)
    }
}
