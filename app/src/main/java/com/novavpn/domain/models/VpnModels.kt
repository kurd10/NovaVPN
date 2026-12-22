package com.novavpn.domain.models

import java.time.Instant

/**
 * Connection state exposed by a [com.novavpn.domain.repositories.VpnProvider].
 *
 * A real provider may only report [Connected] after the engine confirms an
 * established session. [VpnSession.isDemo] is a safety flag: a simulated
 * session must never be presented as real protection.
 */
sealed interface VpnConnectionState {
    data object Disconnected : VpnConnectionState
    data object Connecting : VpnConnectionState
    data class Connected(val session: VpnSession) : VpnConnectionState
    data object Disconnecting : VpnConnectionState
    data class Error(val error: VpnError, val detail: String? = null) : VpnConnectionState
}

data class VpnSession(
    val server: ServerLocation?,
    val connectedAt: Instant?,
    val isDemo: Boolean,
    /** Null when the engine does not supply statistics. Values are never invented. */
    val stats: SessionStats?,
)

/**
 * Every field is nullable on purpose: null means "the engine/provider does not
 * supply this value", and the UI must show "unavailable" rather than a guess.
 */
data class SessionStats(
    val uploadBytesTotal: Long?,
    val downloadBytesTotal: Long?,
    val uploadBytesPerSecond: Long?,
    val downloadBytesPerSecond: Long?,
    val latencyMs: Int?,
    val serverLoadPercent: Int?,
)

enum class VpnError {
    PERMISSION_DENIED,
    AUTHENTICATION_FAILED,
    SESSION_EXPIRED,
    SERVER_UNAVAILABLE,
    NETWORK_UNAVAILABLE,
    TIMEOUT,
    ENGINE_FAILURE,
    UNKNOWN,
}

enum class ServerTier { FREE, PREMIUM }

/**
 * A selectable location. Latency and load are nullable because they may only be
 * shown when measured reliably or supplied by the provider.
 */
data class ServerLocation(
    val id: String,
    val countryCode: String,
    val countryName: String,
    val city: String,
    val tier: ServerTier,
    val isAvailable: Boolean,
    val latencyMs: Int? = null,
    val loadPercent: Int? = null,
)

data class ServerCatalog(
    val servers: List<ServerLocation>,
)
