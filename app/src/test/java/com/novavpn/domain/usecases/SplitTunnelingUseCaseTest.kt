package com.novavpn.domain.usecases

import com.novavpn.domain.models.SplitTunnelingMode
import com.novavpn.domain.models.SplitTunnelingPreferences
import com.novavpn.domain.models.UserPreferences
import com.novavpn.domain.models.withMode
import com.novavpn.testing.FakePreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitTunnelingUseCaseTest {

    @Test
    fun `activating include clears excluded apps`() {
        val preferences = SplitTunnelingPreferences(
            mode = SplitTunnelingMode.EXCLUDE_SELECTED,
            excludedPackages = setOf("com.example.bank"),
        ).withMode(SplitTunnelingMode.INCLUDE_SELECTED)

        assertEquals(SplitTunnelingMode.INCLUDE_SELECTED, preferences.mode)
        assertTrue(preferences.excludedPackages.isEmpty())
    }

    @Test
    fun `activating exclude clears included apps`() {
        val preferences = SplitTunnelingPreferences(
            mode = SplitTunnelingMode.INCLUDE_SELECTED,
            includedPackages = setOf("com.example.browser"),
        ).withMode(SplitTunnelingMode.EXCLUDE_SELECTED)

        assertEquals(SplitTunnelingMode.EXCLUDE_SELECTED, preferences.mode)
        assertTrue(preferences.includedPackages.isEmpty())
    }

    @Test
    fun `mode change is persisted through the use case`() = runTest {
        val repository = FakePreferencesRepository(
            UserPreferences(
                splitTunneling = SplitTunnelingPreferences(
                    mode = SplitTunnelingMode.INCLUDE_SELECTED,
                    includedPackages = setOf("com.example.app"),
                ),
            ),
        )

        UpdateSplitTunnelingModeUseCase(repository)(SplitTunnelingMode.EXCLUDE_SELECTED)

        val result = repository.userPreferences.first().splitTunneling
        assertEquals(SplitTunnelingMode.EXCLUDE_SELECTED, result.mode)
        assertTrue(result.includedPackages.isEmpty())
    }

    @Test
    fun `toggling an app adds and removes it in the active mode`() = runTest {
        val repository = FakePreferencesRepository(
            UserPreferences(
                splitTunneling = SplitTunnelingPreferences(mode = SplitTunnelingMode.INCLUDE_SELECTED),
            ),
        )
        val toggle = ToggleSplitTunnelingAppUseCase(repository)

        toggle("com.example.app")
        assertTrue("com.example.app" in repository.userPreferences.first().splitTunneling.includedPackages)

        toggle("com.example.app")
        assertTrue(repository.userPreferences.first().splitTunneling.includedPackages.isEmpty())
    }

    @Test
    fun `toggling is ignored when split tunneling is off`() = runTest {
        val repository = FakePreferencesRepository()
        ToggleSplitTunnelingAppUseCase(repository)("com.example.app")

        val result = repository.userPreferences.first().splitTunneling
        assertTrue(result.includedPackages.isEmpty())
        assertTrue(result.excludedPackages.isEmpty())
    }
}
