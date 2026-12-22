package com.novavpn.domain.repositories

import com.novavpn.core.common.Outcome
import com.novavpn.domain.models.UserProfile

/**
 * Stores the public account profile in Firestore. Sensitive fields
 * (subscription, roles, devices) are intentionally not writable here.
 */
interface UserProfileRepository {
    suspend fun ensureProfile(profile: UserProfile): Outcome<Unit>
}
