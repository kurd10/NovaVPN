package com.novavpn.testing

import androidx.annotation.VisibleForTesting
import com.novavpn.core.common.AppError
import com.novavpn.core.common.Outcome
import com.novavpn.core.common.toAppError
import com.novavpn.domain.models.ServerCatalog
import com.novavpn.domain.models.ServerLocation
import com.novavpn.domain.models.VpnConnectionState
import com.novavpn.domain.models.VpnError
import com.novavpn.domain.models.VpnSession
import com.novavpn.domain.repositories.VpnProvider
import java.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Test-only double for [VpnProvider]. It lives in the test source set and is
 * never shipped in the app. It simulates the state machine so manager and
 * UI-state logic can be tested without a real engine.
 */
class FakeVpnProvider : VpnProvider {

    override val providerName: String = "Fake provider (test)"
    override val isConfigured: Boolean = true
    override val isDemo: Boolean = true

    private val state = MutableStateFlow<VpnConnectionState>(VpnConnectionState.Disconnected)
    private val mutex = Mutex()

    @VisibleForTesting
    var nextConnectError: VpnError? = null

    override fun observeConnectionState(): Flow<VpnConnectionState> = state.asStateFlow()

    override suspend fun fetchServerCatalog(): Outcome<ServerCatalog> =
        Outcome.Success(ServerCatalog(servers = TestServers.servers))

    override suspend fun connect(server: ServerLocation): Outcome<Unit> = mutex.withLock {
        val current = state.value
        if (current is VpnConnectionState.Connected || current is VpnConnectionState.Connecting) {
            return@withLock Outcome.Failure(AppError.UNKNOWN, "A session is already active")
        }

        state.value = VpnConnectionState.Connecting
        delay(CONNECT_DELAY_MS)

        val error = nextConnectError
        if (error != null) {
            nextConnectError = null
            state.value = VpnConnectionState.Error(error)
            return@withLock Outcome.Failure(error.toAppError())
        }

        state.value = VpnConnectionState.Connected(
            VpnSession(
                server = server,
                connectedAt = Instant.now(),
                isDemo = true,
                stats = null,
            ),
        )
        Outcome.Success(Unit)
    }

    override suspend fun disconnect(): Outcome<Unit> = mutex.withLock {
        when (state.value) {
            is VpnConnectionState.Connected -> {
                state.value = VpnConnectionState.Disconnecting
                delay(DISCONNECT_DELAY_MS)
                state.value = VpnConnectionState.Disconnected
            }
            is VpnConnectionState.Error -> state.value = VpnConnectionState.Disconnected
            else -> Unit
        }
        Outcome.Success(Unit)
    }

    override suspend fun refreshSession(): Outcome<Unit> = mutex.withLock {
        Outcome.Success(Unit)
    }

    @VisibleForTesting
    suspend fun simulateUnexpectedDrop() = mutex.withLock {
        state.value = VpnConnectionState.Disconnected
    }

    private companion object {
        const val CONNECT_DELAY_MS = 600L
        const val DISCONNECT_DELAY_MS = 300L
    }
}
