package com.novavpn.data.preferences

import androidx.datastore.preferences.core.mutablePreferencesOf
import com.novavpn.domain.models.SplitTunnelingMode
import com.novavpn.domain.models.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PreferencesMappingTest {

    @Test
    fun `empty preferences map to safe defaults`() {
        val result = mutablePreferencesOf().toUserPreferences()

        assertEquals(ThemeMode.SYSTEM, result.themeMode)
        assertEquals("", result.languageTag)
        assertFalse(result.autoReconnect)
        assertEquals(SplitTunnelingMode.OFF, result.splitTunneling.mode)
        assertFalse("Promotions must default to off", result.notifications.promotions)
        assertTrue(result.notifications.subscriptionUpdates)
    }

    @Test
    fun `stored preferences are mapped`() {
        val preferences = mutablePreferencesOf().apply {
            this[PreferenceKeys.THEME_MODE] = "DARK"
            this[PreferenceKeys.LANGUAGE_TAG] = "ar"
            this[PreferenceKeys.AUTO_RECONNECT] = true
            this[PreferenceKeys.SPLIT_MODE] = "EXCLUDE_SELECTED"
            this[PreferenceKeys.SPLIT_INCLUDED] = setOf("com.example.a")
            this[PreferenceKeys.SPLIT_EXCLUDED] = setOf("com.example.b")
            this[PreferenceKeys.NOTIFY_PROMOTIONS] = true
        }

        val result = preferences.toUserPreferences()

        assertEquals(ThemeMode.DARK, result.themeMode)
        assertEquals("ar", result.languageTag)
        assertTrue(result.autoReconnect)
        assertEquals(SplitTunnelingMode.EXCLUDE_SELECTED, result.splitTunneling.mode)
        assertEquals(setOf("com.example.a"), result.splitTunneling.includedPackages)
        assertEquals(setOf("com.example.b"), result.splitTunneling.excludedPackages)
        assertTrue(result.notifications.promotions)
    }

    @Test
    fun `unknown enum values fall back to defaults`() {
        val preferences = mutablePreferencesOf().apply {
            this[PreferenceKeys.THEME_MODE] = "RETRO"
            this[PreferenceKeys.SPLIT_MODE] = "BOTH"
        }

        val result = preferences.toUserPreferences()

        assertEquals(ThemeMode.SYSTEM, result.themeMode)
        assertEquals(SplitTunnelingMode.OFF, result.splitTunneling.mode)
    }
}
