package com.novavpn.domain.repositories

import com.novavpn.core.common.Outcome
import com.novavpn.domain.models.Entitlement
import com.novavpn.domain.models.PlanTier
import com.novavpn.domain.models.SubscriptionPlan
import kotlinx.coroutines.flow.Flow

/**
 * Billing/entitlement boundary. Entitlements are only trusted when verified by
 * the backend; the current implementation returns the free plan and cannot
 * grant premium access.
 */
interface BillingRepository {
    val entitlement: Flow<Entitlement>
    val plans: List<SubscriptionPlan>

    suspend fun purchase(tier: PlanTier): Outcome<Unit>
    suspend fun restorePurchases(): Outcome<Unit>
}
