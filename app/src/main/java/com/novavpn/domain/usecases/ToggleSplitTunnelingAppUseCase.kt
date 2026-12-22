package com.novavpn.domain.usecases

import com.novavpn.domain.models.SplitTunnelingMode
import com.novavpn.domain.repositories.PreferencesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Adds/removes a package in the active split-tunneling selection. */
class ToggleSplitTunnelingAppUseCase @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) {
    suspend operator fun invoke(packageName: String) {
        val current = preferencesRepository.userPreferences.first().splitTunneling
        val updated = when (current.mode) {
            SplitTunnelingMode.OFF -> return
            SplitTunnelingMode.INCLUDE_SELECTED -> current.copy(
                includedPackages = current.includedPackages.toggle(packageName),
            )
            SplitTunnelingMode.EXCLUDE_SELECTED -> current.copy(
                excludedPackages = current.excludedPackages.toggle(packageName),
            )
        }
        preferencesRepository.setSplitTunneling(updated)
    }

    private fun Set<String>.toggle(value: String): Set<String> =
        if (contains(value)) this - value else this + value
}
