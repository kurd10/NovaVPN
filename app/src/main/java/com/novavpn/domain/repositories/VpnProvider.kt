package com.novavpn.domain.repositories

import com.novavpn.core.common.Outcome
import com.novavpn.domain.models.ServerCatalog
import com.novavpn.domain.models.ServerLocation
import com.novavpn.domain.models.VpnConnectionState
import kotlinx.coroutines.flow.Flow

/**
 * Provider-independent boundary for the VPN engine.
 *
 * Implementations must only report [VpnConnectionState.Connected] after the
 * engine/provider confirms a real session. A production implementation is
 * added in Phase 3 after a provider is selected and its OpenVPN engine is
 * approved; until then [isConfigured] is false and no connection is possible.
 */
interface VpnProvider {
    val providerName: String

    /** True only when a real provider implementation is wired up. */
    val isConfigured: Boolean

    /** True only for a simulated provider that protects no traffic. */
    val isDemo: Boolean

    fun observeConnectionState(): Flow<VpnConnectionState>

    suspend fun fetchServerCatalog(): Outcome<ServerCatalog>

    suspend fun connect(server: ServerLocation): Outcome<Unit>

    suspend fun disconnect(): Outcome<Unit>

    /** Re-reads session/statistics data from the engine. */
    suspend fun refreshSession(): Outcome<Unit>
}
