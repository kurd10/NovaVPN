package com.novavpn.data.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.novavpn.core.common.AppError
import com.novavpn.core.common.Outcome
import com.novavpn.core.di.IoDispatcher
import com.novavpn.domain.models.AuthState
import com.novavpn.domain.models.UserProfile
import com.novavpn.domain.repositories.AuthRepository
import com.novavpn.domain.repositories.UserProfileRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Firebase Authentication implementation.
 *
 * The Firebase SDK owns token storage. This class never logs or stores
 * credentials, and authoritative account data (subscription, roles, devices)
 * stays in backend-controlled Firestore documents.
 */
@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val userProfileRepository: UserProfileRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : AuthRepository {

    override val authState: Flow<AuthState> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            trySend(
                if (user == null) AuthState.SignedOut else AuthState.SignedIn(user.toUserProfile()),
            )
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    override suspend fun signInWithEmail(email: String, password: String): Outcome<UserProfile> =
        runAuth {
            val user = auth.signInWithEmailAndPassword(email.trim(), password).await().user
                ?: throw AuthFailure(AppError.UNKNOWN)
            userProfileRepository.ensureProfile(user.toUserProfile())
            user.toUserProfile()
        }

    override suspend fun registerWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): Outcome<UserProfile> = runAuth {
        val user = auth.createUserWithEmailAndPassword(email.trim(), password).await().user
            ?: throw AuthFailure(AppError.UNKNOWN)
        val name = displayName.trim()
        user.updateProfile(
            UserProfileChangeRequest.Builder().setDisplayName(name).build(),
        ).await()
        user.sendEmailVerification().await()
        val profile = user.toUserProfile().copy(displayName = name)
        userProfileRepository.ensureProfile(profile)
        profile
    }

    override suspend fun signInWithGoogle(idToken: String): Outcome<UserProfile> = runAuth {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val user = auth.signInWithCredential(credential).await().user
            ?: throw AuthFailure(AppError.UNKNOWN)
        userProfileRepository.ensureProfile(user.toUserProfile())
        user.toUserProfile()
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    override suspend fun sendEmailVerification(): Outcome<Unit> = runAuth {
        val user = auth.currentUser ?: throw AuthFailure(AppError.AUTH_NOT_SIGNED_IN)
        user.sendEmailVerification().await()
    }

    override suspend fun deleteAccount(): Outcome<Unit> =
        // Deleting the Firebase user before the Firestore records would leave
        // orphaned data, and clients cannot delete backend-owned records.
        // The full deletion flow is implemented by a trusted backend.
        Outcome.Failure(
            AppError.BACKEND_UNAVAILABLE,
            "Account deletion requires the backend deletion flow",
        )

    private suspend fun <T> runAuth(block: suspend () -> T): Outcome<T> = withContext(ioDispatcher) {
        try {
            Outcome.Success(block())
        } catch (error: AuthFailure) {
            Outcome.Failure(error.appError)
        } catch (error: FirebaseAuthException) {
            Outcome.Failure(error.toAppError(), error.errorCode)
        } catch (error: Exception) {
            Outcome.Failure(AppError.UNKNOWN)
        }
    }

    private class AuthFailure(val appError: AppError) : Exception()

    private fun FirebaseAuthException.toAppError(): AppError =
        firebaseAuthErrorCodeToAppError(errorCode)

    private fun FirebaseUser.toUserProfile(): UserProfile = UserProfile(
        id = uid,
        displayName = displayName ?: email?.substringBefore('@') ?: "NovaVPN user",
        email = email.orEmpty(),
        isEmailVerified = isEmailVerified,
    )
}

/** Maps Firebase Auth error codes to the app's non-sensitive error categories. */
internal fun firebaseAuthErrorCodeToAppError(errorCode: String): AppError = when (errorCode) {
    "ERROR_INVALID_EMAIL",
    "ERROR_WRONG_PASSWORD",
    "ERROR_USER_NOT_FOUND",
    "ERROR_INVALID_CREDENTIAL",
    "ERROR_INVALID_USER_TOKEN",
    -> AppError.AUTH_INVALID_CREDENTIALS

    "ERROR_EMAIL_ALREADY_IN_USE" -> AppError.AUTH_EMAIL_ALREADY_IN_USE
    "ERROR_WEAK_PASSWORD" -> AppError.AUTH_WEAK_PASSWORD
    "ERROR_NETWORK_REQUEST_FAILED" -> AppError.NETWORK
    "ERROR_OPERATION_NOT_ALLOWED" -> AppError.BACKEND_UNAVAILABLE
    else -> AppError.UNKNOWN
}
