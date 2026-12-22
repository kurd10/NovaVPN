package com.novavpn.domain.usecases

import com.novavpn.domain.models.ServerLocation
import javax.inject.Inject

/** Case-insensitive search over country, city and country code. */
class FilterServersUseCase @Inject constructor() {
    operator fun invoke(servers: List<ServerLocation>, query: String): List<ServerLocation> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return servers
        return servers.filter {
            it.countryName.contains(trimmed, ignoreCase = true) ||
                it.city.contains(trimmed, ignoreCase = true) ||
                it.countryCode.contains(trimmed, ignoreCase = true)
        }
    }
}
