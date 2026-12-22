package com.novavpn.app

import com.novavpn.domain.models.ThemeMode
import com.novavpn.domain.models.UserPreferences
import com.novavpn.testing.FakePreferencesRepository
import com.novavpn.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `exposes persisted theme and language`() = runTest {
        val repository = FakePreferencesRepository(
            UserPreferences(themeMode = ThemeMode.DARK, languageTag = "ar"),
        )
        val viewModel = MainViewModel(repository)

        val state = viewModel.uiState.first { it is MainUiState.Ready } as MainUiState.Ready

        assertEquals(ThemeMode.DARK, state.themeMode)
        assertEquals("ar", state.languageTag)
    }
}
