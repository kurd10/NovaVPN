package com.novavpn.core.common

/** Simple loading/empty/ready/error wrapper used by screen view models. */
sealed interface Loadable<out T> {
    data object Loading : Loadable<Nothing>
    data object Empty : Loadable<Nothing>
    data class Ready<T>(val value: T) : Loadable<T>
    data class Failed(val error: AppError) : Loadable<Nothing>
}
