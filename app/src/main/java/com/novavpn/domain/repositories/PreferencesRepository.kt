package com.novavpn.domain.repositories

import com.novavpn.domain.models.NotificationCategory
import com.novavpn.domain.models.SplitTunnelingPreferences
import com.novavpn.domain.models.ThemeMode
import com.novavpn.domain.models.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val userPreferences: Flow<UserPreferences>

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setLanguageTag(tag: String)
    suspend fun setAutoReconnect(enabled: Boolean)
    suspend fun setSelectedServerId(serverId: String?)
    suspend fun setSplitTunneling(preferences: SplitTunnelingPreferences)
    suspend fun setNotificationPreference(category: NotificationCategory, enabled: Boolean)

    /** Stable, app-generated identifier; never a hardware identifier. */
    suspend fun getOrCreateDeviceId(): String
}
