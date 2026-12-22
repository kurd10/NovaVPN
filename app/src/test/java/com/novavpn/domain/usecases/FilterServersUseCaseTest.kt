package com.novavpn.domain.usecases

import com.novavpn.domain.models.ServerLocation
import com.novavpn.domain.models.ServerTier
import org.junit.Assert.assertEquals
import org.junit.Test

class FilterServersUseCaseTest {

    private val useCase = FilterServersUseCase()

    private val servers = listOf(
        ServerLocation("a", "DE", "Germany", "Frankfurt", ServerTier.FREE, isAvailable = true),
        ServerLocation("b", "NL", "Netherlands", "Amsterdam", ServerTier.FREE, isAvailable = true),
        ServerLocation("c", "US", "United States", "New York", ServerTier.PREMIUM, isAvailable = true),
    )

    @Test
    fun `blank query returns everything`() {
        assertEquals(servers, useCase(servers, "   "))
    }

    @Test
    fun `matches country case-insensitively`() {
        assertEquals(listOf(servers[0]), useCase(servers, "germany"))
    }

    @Test
    fun `matches city`() {
        assertEquals(listOf(servers[1]), useCase(servers, "Amster"))
    }

    @Test
    fun `matches country code`() {
        assertEquals(listOf(servers[2]), useCase(servers, "us"))
    }

    @Test
    fun `returns empty when nothing matches`() {
        assertEquals(emptyList<ServerLocation>(), useCase(servers, "mars"))
    }
}
