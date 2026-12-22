package com.novavpn.core.common

import com.novavpn.domain.models.VpnError

/** Maps engine errors to the shared, non-sensitive error categories. */
fun VpnError.toAppError(): AppError = when (this) {
    VpnError.PERMISSION_DENIED -> AppError.VPN_PERMISSION_DENIED
    VpnError.AUTHENTICATION_FAILED -> AppError.AUTH_INVALID_CREDENTIALS
    VpnError.SESSION_EXPIRED -> AppError.VPN_SESSION_EXPIRED
    VpnError.SERVER_UNAVAILABLE -> AppError.VPN_SERVER_UNAVAILABLE
    VpnError.NETWORK_UNAVAILABLE -> AppError.OFFLINE
    VpnError.TIMEOUT -> AppError.NETWORK
    VpnError.ENGINE_FAILURE -> AppError.VPN_ENGINE_FAILURE
    VpnError.UNKNOWN -> AppError.UNKNOWN
}
