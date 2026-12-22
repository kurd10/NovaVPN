package com.novavpn.data.profile

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.novavpn.core.common.AppError
import com.novavpn.core.common.Outcome
import com.novavpn.core.di.IoDispatcher
import com.novavpn.domain.models.UserProfile
import com.novavpn.domain.repositories.UserProfileRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Writes only the client-owned profile fields allowed by
 * `firebase/firestore.rules`. Subscription, device and role data are written
 * exclusively by trusted backend code.
 */
@Singleton
class FirestoreUserProfileRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : UserProfileRepository {

    override suspend fun ensureProfile(profile: UserProfile): Outcome<Unit> =
        withContext(ioDispatcher) {
            try {
                val document = firestore.collection(USERS_COLLECTION).document(profile.id)
                val existing = document.get().await()

                val profileData = mapOf(
                    "displayName" to profile.displayName,
                    "email" to profile.email,
                )

                if (existing.exists()) {
                    document.set(
                        mapOf(
                            "profile" to profileData,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                        SetOptions.merge(),
                    ).await()
                } else {
                    document.set(
                        mapOf(
                            "profile" to profileData,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    ).await()
                }
                Outcome.Success(Unit)
            } catch (error: FirebaseFirestoreException) {
                val appError = when (error.code) {
                    FirebaseFirestoreException.Code.PERMISSION_DENIED -> AppError.BACKEND_UNAVAILABLE
                    FirebaseFirestoreException.Code.UNAVAILABLE -> AppError.NETWORK
                    else -> AppError.UNKNOWN
                }
                Outcome.Failure(appError, error.code.name)
            } catch (error: Exception) {
                Outcome.Failure(AppError.UNKNOWN)
            }
        }

    private companion object {
        const val USERS_COLLECTION = "users"
    }
}
