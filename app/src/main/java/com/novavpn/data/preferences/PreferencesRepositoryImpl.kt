package com.novavpn.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.novavpn.domain.models.NotificationCategory
import com.novavpn.domain.models.NotificationPreferences
import com.novavpn.domain.models.SplitTunnelingMode
import com.novavpn.domain.models.SplitTunnelingPreferences
import com.novavpn.domain.models.ThemeMode
import com.novavpn.domain.models.UserPreferences
import com.novavpn.domain.models.withCategory
import com.novavpn.domain.repositories.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.novaPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nova_preferences",
)

internal object PreferenceKeys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LANGUAGE_TAG = stringPreferencesKey("language_tag")
    val AUTO_RECONNECT = booleanPreferencesKey("auto_reconnect")
    val SELECTED_SERVER_ID = stringPreferencesKey("selected_server_id")
    val SPLIT_MODE = stringPreferencesKey("split_mode")
    val SPLIT_INCLUDED = stringSetPreferencesKey("split_included")
    val SPLIT_EXCLUDED = stringSetPreferencesKey("split_excluded")
    val NOTIFY_SUBSCRIPTION = booleanPreferencesKey("notify_subscription")
    val NOTIFY_ANNOUNCEMENTS = booleanPreferencesKey("notify_announcements")
    val NOTIFY_MAINTENANCE = booleanPreferencesKey("notify_maintenance")
    val NOTIFY_PROMOTIONS = booleanPreferencesKey("notify_promotions")
    val DEVICE_ID = stringPreferencesKey("device_id")
}

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context,
) : PreferencesRepository {

    private val dataStore = context.novaPreferencesDataStore

    override val userPreferences: Flow<UserPreferences> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { it.toUserPreferences() }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[PreferenceKeys.THEME_MODE] = mode.name }
    }

    override suspend fun setLanguageTag(tag: String) {
        dataStore.edit { it[PreferenceKeys.LANGUAGE_TAG] = tag }
    }

    override suspend fun setAutoReconnect(enabled: Boolean) {
        dataStore.edit { it[PreferenceKeys.AUTO_RECONNECT] = enabled }
    }

    override suspend fun setSelectedServerId(serverId: String?) {
        dataStore.edit { preferences ->
            if (serverId == null) preferences.remove(PreferenceKeys.SELECTED_SERVER_ID)
            else preferences[PreferenceKeys.SELECTED_SERVER_ID] = serverId
        }
    }

    override suspend fun setSplitTunneling(preferences: SplitTunnelingPreferences) {
        dataStore.edit {
            it[PreferenceKeys.SPLIT_MODE] = preferences.mode.name
            it[PreferenceKeys.SPLIT_INCLUDED] = preferences.includedPackages
            it[PreferenceKeys.SPLIT_EXCLUDED] = preferences.excludedPackages
        }
    }

    override suspend fun setNotificationPreference(category: NotificationCategory, enabled: Boolean) {
        val key = when (category) {
            NotificationCategory.SUBSCRIPTION_UPDATES -> PreferenceKeys.NOTIFY_SUBSCRIPTION
            NotificationCategory.SERVICE_ANNOUNCEMENTS -> PreferenceKeys.NOTIFY_ANNOUNCEMENTS
            NotificationCategory.MAINTENANCE -> PreferenceKeys.NOTIFY_MAINTENANCE
            NotificationCategory.PROMOTIONS -> PreferenceKeys.NOTIFY_PROMOTIONS
        }
        dataStore.edit { it[key] = enabled }
    }

    override suspend fun getOrCreateDeviceId(): String {
        val existing = dataStore.data.first()[PreferenceKeys.DEVICE_ID]
        if (existing != null) return existing

        var result = UUID.randomUUID().toString()
        dataStore.edit { preferences ->
            val current = preferences[PreferenceKeys.DEVICE_ID]
            if (current == null) preferences[PreferenceKeys.DEVICE_ID] = result else result = current
        }
        return result
    }
}

internal fun Preferences.toUserPreferences(): UserPreferences {
    val notificationDefaults = NotificationPreferences()
    val notifications = notificationDefaults
        .withCategory(
            NotificationCategory.SUBSCRIPTION_UPDATES,
            this[PreferenceKeys.NOTIFY_SUBSCRIPTION] ?: notificationDefaults.subscriptionUpdates,
        )
        .withCategory(
            NotificationCategory.SERVICE_ANNOUNCEMENTS,
            this[PreferenceKeys.NOTIFY_ANNOUNCEMENTS] ?: notificationDefaults.serviceAnnouncements,
        )
        .withCategory(
            NotificationCategory.MAINTENANCE,
            this[PreferenceKeys.NOTIFY_MAINTENANCE] ?: notificationDefaults.maintenance,
        )
        .withCategory(
            NotificationCategory.PROMOTIONS,
            this[PreferenceKeys.NOTIFY_PROMOTIONS] ?: notificationDefaults.promotions,
        )

    return UserPreferences(
        themeMode = this[PreferenceKeys.THEME_MODE]
            ?.let { stored -> ThemeMode.entries.firstOrNull { it.name == stored } }
            ?: ThemeMode.SYSTEM,
        languageTag = this[PreferenceKeys.LANGUAGE_TAG].orEmpty(),
        autoReconnect = this[PreferenceKeys.AUTO_RECONNECT] ?: false,
        selectedServerId = this[PreferenceKeys.SELECTED_SERVER_ID],
        splitTunneling = SplitTunnelingPreferences(
            mode = this[PreferenceKeys.SPLIT_MODE]
                ?.let { stored -> SplitTunnelingMode.entries.firstOrNull { it.name == stored } }
                ?: SplitTunnelingMode.OFF,
            includedPackages = this[PreferenceKeys.SPLIT_INCLUDED].orEmpty(),
            excludedPackages = this[PreferenceKeys.SPLIT_EXCLUDED].orEmpty(),
        ),
        notifications = notifications,
    )
}
