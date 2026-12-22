package com.novavpn.domain.usecases

import com.novavpn.domain.models.PlanTier
import com.novavpn.domain.models.ServerLocation
import com.novavpn.domain.models.ServerTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AutoSelectServerUseCaseTest {

    private val useCase = AutoSelectServerUseCase()

    private val servers = listOf(
        ServerLocation("a", "DE", "Germany", "Berlin", ServerTier.FREE, isAvailable = false, latencyMs = 10),
        ServerLocation("b", "FR", "France", "Paris", ServerTier.PREMIUM, isAvailable = true, latencyMs = 5),
        ServerLocation("c", "NL", "Netherlands", "Amsterdam", ServerTier.FREE, isAvailable = true, latencyMs = null),
        ServerLocation("d", "US", "United States", "New York", ServerTier.FREE, isAvailable = true, latencyMs = 80),
    )

    @Test
    fun `free tier only considers available free servers`() {
        val selected = useCase(servers, PlanTier.FREE)
        // c has no measured latency, so the lowest measured (d, 80 ms) wins.
        assertEquals("d", selected?.id)
    }

    @Test
    fun `premium tier may use premium servers`() {
        assertEquals("b", useCase(servers, PlanTier.MONTHLY)?.id)
    }

    @Test
    fun `returns null when nothing is eligible`() {
        val unavailableOnly = servers.map { it.copy(isAvailable = false) }
        assertNull(useCase(unavailableOnly, PlanTier.FREE))
    }

    @Test
    fun `premium server is not eligible for the free plan`() {
        val premiumOnly = servers.filter { it.tier == ServerTier.PREMIUM }
        assertNull(useCase(premiumOnly, PlanTier.FREE))
    }
}
