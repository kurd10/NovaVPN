package com.novavpn.vpn.manager

import com.novavpn.core.common.AppError
import com.novavpn.core.common.Outcome
import com.novavpn.core.common.getOrNull
import com.novavpn.core.di.ApplicationScope
import com.novavpn.core.common.ConnectivityObserver
import com.novavpn.domain.models.ServerLocation
import com.novavpn.domain.models.VpnConnectionState
import com.novavpn.domain.repositories.PreferencesRepository
import com.novavpn.domain.repositories.VpnProvider
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Coordinates provider state with the selected location and the opt-in
 * auto-reconnect policy. Reconnection is off unless the user enables it and a
 * network is available; it is only attempted after an unexpected drop, never
 * after a user-initiated disconnect.
 *
 * No VPN provider is configured yet, so connection attempts fail honestly.
 */
@Singleton
class VpnConnectionManager @Inject constructor(
    private val provider: VpnProvider,
    private val preferencesRepository: PreferencesRepository,
    private val connectivityObserver: ConnectivityObserver,
    @ApplicationScope private val appScope: CoroutineScope,
) {
    val providerName: String = provider.providerName
    val isProviderConfigured: Boolean = provider.isConfigured

    private val _selectedServer = MutableStateFlow<ServerLocation?>(null)
    val selectedServer: StateFlow<ServerLocation?> = _selectedServer.asStateFlow()

    val connectionState: StateFlow<VpnConnectionState> = provider.observeConnectionState()
        .stateIn(appScope, SharingStarted.Eagerly, VpnConnectionState.Disconnected)

    private val connectMutex = Mutex()
    private var wasConnected = false
    private var autoReconnectSuppressed = false

    init {
        appScope.launch {
            connectionState.collect { state ->
                when (state) {
                    is VpnConnectionState.Connected -> wasConnected = true
                    VpnConnectionState.Disconnected -> {
                        if (wasConnected) {
                            wasConnected = false
                            attemptAutoReconnect()
                        }
                    }
                    else -> Unit
                }
            }
        }
        appScope.launch { restoreSelectedServer() }
    }

    fun selectServer(server: ServerLocation) {
        _selectedServer.value = server
        appScope.launch { preferencesRepository.setSelectedServerId(server.id) }
    }

    suspend fun connect(): Outcome<Unit> = connectMutex.withLock {
        autoReconnectSuppressed = false
        val server = _selectedServer.value ?: defaultServer()
        if (server == null) return@withLock Outcome.Failure(AppError.VPN_SERVER_UNAVAILABLE)
        if (_selectedServer.value == null) selectServer(server)

        val outcome = provider.connect(server)
        if (outcome is Outcome.Failure) wasConnected = false
        outcome
    }

    suspend fun disconnect(): Outcome<Unit> = connectMutex.withLock {
        // Reset first so the state collector cannot treat this as an unexpected drop,
        // even if it has not processed the Connected state yet.
        autoReconnectSuppressed = true
        wasConnected = false
        provider.disconnect()
    }

    private suspend fun defaultServer(): ServerLocation? =
        provider.fetchServerCatalog().getOrNull()?.servers?.firstOrNull { it.isAvailable }

    private suspend fun restoreSelectedServer() {
        val savedId = preferencesRepository.userPreferences.first().selectedServerId ?: return
        val catalog = provider.fetchServerCatalog().getOrNull() ?: return
        _selectedServer.value = catalog.servers.firstOrNull { it.id == savedId }
    }

    private suspend fun attemptAutoReconnect() {
        if (autoReconnectSuppressed) return
        val server = _selectedServer.value ?: return
        if (!preferencesRepository.userPreferences.first().autoReconnect) return
        if (!connectivityObserver.isOnline.first()) return

        connectMutex.withLock {
            if (_selectedServer.value == server) {
                provider.connect(server)
            }
        }
    }
}
