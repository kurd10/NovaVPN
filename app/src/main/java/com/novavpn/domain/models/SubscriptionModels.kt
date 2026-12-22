package com.novavpn.domain.models

import java.time.Instant

enum class PlanTier { FREE, WEEKLY, MONTHLY, YEARLY }

enum class EntitlementSource { NONE, PLAY_BILLING, WEBSITE }

data class Entitlement(
    val tier: PlanTier,
    val source: EntitlementSource,
    val expiresAt: Instant?,
    /** Only a backend-verified entitlement may unlock premium features. */
    val isVerified: Boolean,
)

data class SubscriptionPlan(
    val tier: PlanTier,
    val billingPeriodDays: Int?,
    /** False when the plan cannot be purchased in this build (billing not configured). */
    val isPurchasable: Boolean,
)
