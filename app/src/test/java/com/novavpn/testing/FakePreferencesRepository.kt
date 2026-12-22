package com.novavpn.testing

import com.novavpn.domain.models.NotificationCategory
import com.novavpn.domain.models.SplitTunnelingPreferences
import com.novavpn.domain.models.ThemeMode
import com.novavpn.domain.models.UserPreferences
import com.novavpn.domain.models.withCategory
import com.novavpn.domain.repositories.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakePreferencesRepository(
    initial: UserPreferences = UserPreferences(),
) : PreferencesRepository {

    private val state = MutableStateFlow(initial)
    private var deviceId: String? = null

    override val userPreferences: Flow<UserPreferences> = state

    val current: UserPreferences get() = state.value

    override suspend fun setThemeMode(mode: ThemeMode) {
        state.update { it.copy(themeMode = mode) }
    }

    override suspend fun setLanguageTag(tag: String) {
        state.update { it.copy(languageTag = tag) }
    }

    override suspend fun setAutoReconnect(enabled: Boolean) {
        state.update { it.copy(autoReconnect = enabled) }
    }

    override suspend fun setSelectedServerId(serverId: String?) {
        state.update { it.copy(selectedServerId = serverId) }
    }

    override suspend fun setSplitTunneling(preferences: SplitTunnelingPreferences) {
        state.update { it.copy(splitTunneling = preferences) }
    }

    override suspend fun setNotificationPreference(category: NotificationCategory, enabled: Boolean) {
        state.update { it.copy(notifications = it.notifications.withCategory(category, enabled)) }
    }

    override suspend fun getOrCreateDeviceId(): String =
        deviceId ?: "test-device-id".also { deviceId = it }
}
