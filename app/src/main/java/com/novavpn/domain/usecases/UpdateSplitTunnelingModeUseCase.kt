package com.novavpn.domain.usecases

import com.novavpn.domain.models.SplitTunnelingMode
import com.novavpn.domain.models.withMode
import com.novavpn.domain.repositories.PreferencesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Switches split-tunneling mode while keeping include/exclude mutually exclusive:
 * activating one mode clears the other mode's app selection.
 */
class UpdateSplitTunnelingModeUseCase @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) {
    suspend operator fun invoke(mode: SplitTunnelingMode) {
        val current = preferencesRepository.userPreferences.first().splitTunneling
        preferencesRepository.setSplitTunneling(current.withMode(mode))
    }
}
