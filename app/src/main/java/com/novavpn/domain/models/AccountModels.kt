package com.novavpn.domain.models

import java.time.Instant

data class UserProfile(
    val id: String,
    val displayName: String,
    val email: String,
    val isEmailVerified: Boolean,
)

sealed interface AuthState {
    data object Unknown : AuthState
    data object SignedOut : AuthState
    data class SignedIn(val profile: UserProfile) : AuthState
}

data class DeviceInfo(
    val id: String,
    val displayName: String,
    val isThisDevice: Boolean,
    val lastSeen: Instant?,
)
