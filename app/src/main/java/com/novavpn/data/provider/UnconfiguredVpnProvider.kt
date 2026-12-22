package com.novavpn.data.provider

import com.novavpn.core.common.AppError
import com.novavpn.core.common.Outcome
import com.novavpn.domain.models.ServerCatalog
import com.novavpn.domain.models.ServerLocation
import com.novavpn.domain.models.VpnConnectionState
import com.novavpn.domain.repositories.VpnProvider
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Honest placeholder used until a VPN provider and OpenVPN engine are
 * integrated (Phase 3). It provides no location catalog and cannot connect.
 * It is not a mock: it never pretends a session exists.
 */
@Singleton
class UnconfiguredVpnProvider @Inject constructor() : VpnProvider {

    override val providerName: String = "Not configured"
    override val isConfigured: Boolean = false
    override val isDemo: Boolean = false

    private val state = MutableStateFlow<VpnConnectionState>(VpnConnectionState.Disconnected)

    override fun observeConnectionState(): Flow<VpnConnectionState> = state.asStateFlow()

    override suspend fun fetchServerCatalog(): Outcome<ServerCatalog> =
        Outcome.Success(ServerCatalog(servers = emptyList()))

    override suspend fun connect(server: ServerLocation): Outcome<Unit> =
        Outcome.Failure(AppError.VPN_PROVIDER_NOT_CONFIGURED)

    override suspend fun disconnect(): Outcome<Unit> = Outcome.Success(Unit)

    override suspend fun refreshSession(): Outcome<Unit> = Outcome.Success(Unit)
}
