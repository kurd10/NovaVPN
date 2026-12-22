package com.novavpn.core.common

/**
 * Stable, non-sensitive error categories shared across features.
 * UI maps these to localized messages; [Outcome.Failure.detail] is for logs only
 * and must never contain credentials, tokens or provider secrets.
 */
enum class AppError {
    NETWORK,
    OFFLINE,
    AUTH_INVALID_CREDENTIALS,
    AUTH_EMAIL_NOT_VERIFIED,
    AUTH_EMAIL_ALREADY_IN_USE,
    AUTH_WEAK_PASSWORD,
    AUTH_NOT_SIGNED_IN,
    AUTH_GOOGLE_SIGN_IN_FAILED,
    VPN_PERMISSION_DENIED,
    VPN_PROVIDER_NOT_CONFIGURED,
    VPN_SERVER_UNAVAILABLE,
    VPN_SESSION_EXPIRED,
    VPN_ENGINE_FAILURE,
    BILLING_UNAVAILABLE,
    BACKEND_UNAVAILABLE,
    UNKNOWN,
}

/** Small result type so domain code does not leak framework exceptions. */
sealed interface Outcome<out T> {
    data class Success<T>(val value: T) : Outcome<T>
    data class Failure(val error: AppError, val detail: String? = null) : Outcome<Nothing>
}

inline fun <T> Outcome<T>.onSuccess(block: (T) -> Unit): Outcome<T> {
    if (this is Outcome.Success) block(value)
    return this
}

inline fun <T> Outcome<T>.onFailure(block: (AppError) -> Unit): Outcome<T> {
    if (this is Outcome.Failure) block(error)
    return this
}

fun <T> Outcome<T>.getOrNull(): T? = (this as? Outcome.Success)?.value
