package com.novavpn.data.billing

import com.novavpn.core.common.AppError
import com.novavpn.core.common.Outcome
import com.novavpn.domain.models.Entitlement
import com.novavpn.domain.models.EntitlementSource
import com.novavpn.domain.models.PlanTier
import com.novavpn.domain.models.SubscriptionPlan
import com.novavpn.domain.repositories.BillingRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Billing is not configured yet. The account is on the free plan and no
 * purchase can succeed; nothing ever grants premium access.
 */
@Singleton
class UnconfiguredBillingRepository @Inject constructor() : BillingRepository {

    override val entitlement: Flow<Entitlement> = flowOf(
        Entitlement(
            tier = PlanTier.FREE,
            source = EntitlementSource.NONE,
            expiresAt = null,
            isVerified = true,
        ),
    )

    // Prices and benefits are open product decisions and are intentionally absent.
    override val plans: List<SubscriptionPlan> = listOf(
        SubscriptionPlan(PlanTier.FREE, billingPeriodDays = null, isPurchasable = false),
        SubscriptionPlan(PlanTier.WEEKLY, billingPeriodDays = 7, isPurchasable = false),
        SubscriptionPlan(PlanTier.MONTHLY, billingPeriodDays = 30, isPurchasable = false),
        SubscriptionPlan(PlanTier.YEARLY, billingPeriodDays = 365, isPurchasable = false),
    )

    override suspend fun purchase(tier: PlanTier): Outcome<Unit> =
        Outcome.Failure(AppError.BILLING_UNAVAILABLE, "Billing is not configured")

    override suspend fun restorePurchases(): Outcome<Unit> =
        Outcome.Failure(AppError.BILLING_UNAVAILABLE, "Billing is not configured")
}
