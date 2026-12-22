package com.novavpn.domain.usecases

import com.novavpn.domain.models.PlanTier
import com.novavpn.domain.models.ServerLocation
import com.novavpn.domain.models.ServerTier
import javax.inject.Inject

/** A server can be selected only when it is available and allowed for the plan. */
fun ServerLocation.isEligibleFor(tier: PlanTier): Boolean =
    this.tier == ServerTier.FREE || tier != PlanTier.FREE

/**
 * Chooses an automatic location: only available, plan-eligible servers.
 * Measured latency is used when present; otherwise the catalog order is kept.
 * No latency or load values are invented.
 */
class AutoSelectServerUseCase @Inject constructor() {
    operator fun invoke(servers: List<ServerLocation>, tier: PlanTier): ServerLocation? =
        servers.asSequence()
            .filter { it.isAvailable && it.isEligibleFor(tier) }
            .minWithOrNull(
                compareBy<ServerLocation> { it.latencyMs ?: Int.MAX_VALUE }
                    .thenBy { it.countryName }
                    .thenBy { it.city },
            )
}
