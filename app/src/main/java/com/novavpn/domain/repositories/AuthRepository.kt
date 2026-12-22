package com.novavpn.domain.repositories

import com.novavpn.core.common.Outcome
import com.novavpn.domain.models.AuthState
import com.novavpn.domain.models.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * Account boundary. The production implementation uses Firebase Authentication
 * (Phase 2, blocked until a Firebase project and google-services.json exist).
 */
interface AuthRepository {
    val authState: Flow<AuthState>

    suspend fun signInWithEmail(email: String, password: String): Outcome<UserProfile>
    suspend fun registerWithEmail(displayName: String, email: String, password: String): Outcome<UserProfile>

    /** Exchanges a Google ID token (obtained via Credential Manager) for a session. */
    suspend fun signInWithGoogle(idToken: String): Outcome<UserProfile>

    suspend fun signOut()
    suspend fun sendEmailVerification(): Outcome<Unit>
    suspend fun deleteAccount(): Outcome<Unit>
}
