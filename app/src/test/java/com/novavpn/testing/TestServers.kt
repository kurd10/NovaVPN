package com.novavpn.testing

import com.novavpn.domain.models.ServerLocation
import com.novavpn.domain.models.ServerTier

/** Test-only server fixtures. Never shipped in the app. */
object TestServers {
    val servers: List<ServerLocation> = listOf(
        ServerLocation("test-de-fra", "DE", "Germany", "Frankfurt", ServerTier.FREE, isAvailable = true),
        ServerLocation("test-nl-ams", "NL", "Netherlands", "Amsterdam", ServerTier.FREE, isAvailable = true),
        ServerLocation("test-gb-lon", "GB", "United Kingdom", "London", ServerTier.PREMIUM, isAvailable = true),
        ServerLocation("test-tr-ist", "TR", "Türkiye", "Istanbul", ServerTier.FREE, isAvailable = false),
    )
}
