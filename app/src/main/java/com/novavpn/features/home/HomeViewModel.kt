package com.novavpn.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novavpn.core.common.ConnectivityObserver
import com.novavpn.domain.models.ServerLocation
import com.novavpn.domain.models.VpnConnectionState
import com.novavpn.vpn.manager.VpnConnectionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val connection: VpnConnectionState = VpnConnectionState.Disconnected,
    val selectedServer: ServerLocation? = null,
    val isOnline: Boolean = true,
    val isProviderConfigured: Boolean = false,
    val providerName: String = "",
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val connectionManager: VpnConnectionManager,
    connectivityObserver: ConnectivityObserver,
) : ViewModel() {

    private val isOnline = connectivityObserver.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val uiState: StateFlow<HomeUiState> = combine(
        connectionManager.connectionState,
        connectionManager.selectedServer,
        isOnline,
    ) { connection, server, online ->
        HomeUiState(
            connection = connection,
            selectedServer = server,
            isOnline = online,
            isProviderConfigured = connectionManager.isProviderConfigured,
            providerName = connectionManager.providerName,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(
            isProviderConfigured = connectionManager.isProviderConfigured,
            providerName = connectionManager.providerName,
        ),
    )

    fun connect() {
        viewModelScope.launch { connectionManager.connect() }
    }

    fun disconnect() {
        viewModelScope.launch { connectionManager.disconnect() }
    }
}
