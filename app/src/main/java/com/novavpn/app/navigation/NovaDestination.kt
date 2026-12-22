package com.novavpn.app.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.novavpn.R

enum class TopLevelDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    HOME("home", R.string.nav_home, Icons.Filled.Home),
    LOCATIONS("locations", R.string.nav_locations, Icons.Filled.Place),
    PREMIUM("premium", R.string.nav_premium, Icons.Filled.Star),
    PROFILE("profile", R.string.nav_profile, Icons.Filled.Person),
    SETTINGS("settings", R.string.nav_settings, Icons.Filled.Settings),
}

object Routes {
    const val SUPPORT = "support"
    const val AUTHENTICATION = "authentication"
    const val DEVICES = "devices"
    const val SPLIT_TUNNELING = "split_tunneling"
    const val NOTIFICATIONS = "notifications"
    const val LANGUAGE = "language"
    const val PRIVACY = "privacy"
    const val ABOUT = "about"
}
