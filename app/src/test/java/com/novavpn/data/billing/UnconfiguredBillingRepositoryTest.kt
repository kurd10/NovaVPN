package com.novavpn.data.billing

import com.novavpn.core.common.AppError
import com.novavpn.core.common.Outcome
import com.novavpn.domain.models.EntitlementSource
import com.novavpn.domain.models.PlanTier
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnconfiguredBillingRepositoryTest {

    private val repository = UnconfiguredBillingRepository()

    @Test
    fun `always reports the free plan`() = runTest {
        val entitlement = repository.entitlement.first()

        assertEquals(PlanTier.FREE, entitlement.tier)
        assertEquals(EntitlementSource.NONE, entitlement.source)
    }

    @Test
    fun `lists plans but none is purchasable`() {
        assertEquals(4, repository.plans.size)
        assertTrue(repository.plans.none { it.isPurchasable })
    }

    @Test
    fun `never grants premium through purchase or restore`() = runTest {
        assertEquals(
            AppError.BILLING_UNAVAILABLE,
            (repository.purchase(PlanTier.YEARLY) as Outcome.Failure).error,
        )
        assertEquals(
            AppError.BILLING_UNAVAILABLE,
            (repository.restorePurchases() as Outcome.Failure).error,
        )
    }
}
