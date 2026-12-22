package com.novavpn.domain.models

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val languageTag: String = "",
    val autoReconnect: Boolean = false,
    val selectedServerId: String? = null,
    val splitTunneling: SplitTunnelingPreferences = SplitTunnelingPreferences(),
    val notifications: NotificationPreferences = NotificationPreferences(),
)

data class SplitTunnelingPreferences(
    val mode: SplitTunnelingMode = SplitTunnelingMode.OFF,
    val includedPackages: Set<String> = emptySet(),
    val excludedPackages: Set<String> = emptySet(),
)

/** Only one mode can be active; include and exclude are mutually exclusive. */
enum class SplitTunnelingMode { OFF, INCLUDE_SELECTED, EXCLUDE_SELECTED }

fun SplitTunnelingPreferences.withMode(newMode: SplitTunnelingMode): SplitTunnelingPreferences =
    when (newMode) {
        SplitTunnelingMode.OFF -> copy(mode = newMode)
        SplitTunnelingMode.INCLUDE_SELECTED -> copy(mode = newMode, excludedPackages = emptySet())
        SplitTunnelingMode.EXCLUDE_SELECTED -> copy(mode = newMode, includedPackages = emptySet())
    }

fun SplitTunnelingPreferences.selectedPackages(): Set<String> = when (mode) {
    SplitTunnelingMode.OFF -> emptySet()
    SplitTunnelingMode.INCLUDE_SELECTED -> includedPackages
    SplitTunnelingMode.EXCLUDE_SELECTED -> excludedPackages
}

data class NotificationPreferences(
    val subscriptionUpdates: Boolean = true,
    val serviceAnnouncements: Boolean = true,
    val maintenance: Boolean = true,
    val promotions: Boolean = false,
)

enum class NotificationCategory {
    SUBSCRIPTION_UPDATES,
    SERVICE_ANNOUNCEMENTS,
    MAINTENANCE,
    PROMOTIONS,
}

fun NotificationPreferences.isEnabled(category: NotificationCategory): Boolean = when (category) {
    NotificationCategory.SUBSCRIPTION_UPDATES -> subscriptionUpdates
    NotificationCategory.SERVICE_ANNOUNCEMENTS -> serviceAnnouncements
    NotificationCategory.MAINTENANCE -> maintenance
    NotificationCategory.PROMOTIONS -> promotions
}

fun NotificationPreferences.withCategory(
    category: NotificationCategory,
    enabled: Boolean,
): NotificationPreferences = when (category) {
    NotificationCategory.SUBSCRIPTION_UPDATES -> copy(subscriptionUpdates = enabled)
    NotificationCategory.SERVICE_ANNOUNCEMENTS -> copy(serviceAnnouncements = enabled)
    NotificationCategory.MAINTENANCE -> copy(maintenance = enabled)
    NotificationCategory.PROMOTIONS -> copy(promotions = enabled)
}
