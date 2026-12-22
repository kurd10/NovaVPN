package com.novavpn.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.novavpn.R
import com.novavpn.core.common.AppError
import com.novavpn.domain.models.VpnError

@Composable
fun vpnErrorMessage(error: VpnError): String = stringResource(
    when (error) {
        VpnError.PERMISSION_DENIED -> R.string.error_vpn_permission_denied
        VpnError.AUTHENTICATION_FAILED -> R.string.error_auth_invalid_credentials
        VpnError.SESSION_EXPIRED -> R.string.error_vpn_session_expired
        VpnError.SERVER_UNAVAILABLE -> R.string.error_vpn_server_unavailable
        VpnError.NETWORK_UNAVAILABLE -> R.string.error_offline
        VpnError.TIMEOUT -> R.string.error_network
        VpnError.ENGINE_FAILURE -> R.string.error_vpn_engine_failure
        VpnError.UNKNOWN -> R.string.error_unknown
    },
)

@Composable
fun appErrorMessage(error: AppError): String = stringResource(
    when (error) {
        AppError.NETWORK -> R.string.error_network
        AppError.OFFLINE -> R.string.error_offline
        AppError.AUTH_INVALID_CREDENTIALS -> R.string.error_auth_invalid_credentials
        AppError.AUTH_EMAIL_NOT_VERIFIED -> R.string.error_auth_email_not_verified
        AppError.AUTH_EMAIL_ALREADY_IN_USE -> R.string.error_auth_email_in_use
        AppError.AUTH_WEAK_PASSWORD -> R.string.error_auth_weak_password
        AppError.AUTH_NOT_SIGNED_IN -> R.string.error_auth_not_signed_in
        AppError.AUTH_GOOGLE_SIGN_IN_FAILED -> R.string.error_auth_google_failed
        AppError.VPN_PERMISSION_DENIED -> R.string.error_vpn_permission_denied
        AppError.VPN_PROVIDER_NOT_CONFIGURED -> R.string.error_vpn_provider_not_configured
        AppError.VPN_SERVER_UNAVAILABLE -> R.string.error_vpn_server_unavailable
        AppError.VPN_SESSION_EXPIRED -> R.string.error_vpn_session_expired
        AppError.VPN_ENGINE_FAILURE -> R.string.error_vpn_engine_failure
        AppError.BILLING_UNAVAILABLE -> R.string.error_billing_unavailable
        AppError.BACKEND_UNAVAILABLE -> R.string.error_backend_unavailable
        AppError.UNKNOWN -> R.string.error_unknown
    },
)
