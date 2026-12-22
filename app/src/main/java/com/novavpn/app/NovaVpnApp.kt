package com.novavpn.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.novavpn.app.navigation.NovaBottomBar
import com.novavpn.app.navigation.Routes
import com.novavpn.app.navigation.TopLevelDestination
import com.novavpn.features.authentication.AuthenticationScreen
import com.novavpn.features.home.HomeScreen
import com.novavpn.features.premium.PremiumScreen
import com.novavpn.features.profile.DeviceManagementScreen
import com.novavpn.features.profile.ProfileScreen
import com.novavpn.features.servers.LocationsScreen
import com.novavpn.features.settings.AboutScreen
import com.novavpn.features.settings.LanguageScreen
import com.novavpn.features.settings.NotificationSettingsScreen
import com.novavpn.features.settings.PrivacyScreen
import com.novavpn.features.settings.SettingsScreen
import com.novavpn.features.settings.SplitTunnelingScreen
import com.novavpn.features.support.SupportScreen

@Composable
fun NovaVpnApp(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = TopLevelDestination.entries.any { it.route == currentRoute }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NovaBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { destination ->
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.HOME.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(TopLevelDestination.HOME.route) {
                HomeScreen(
                    onNavigateToLocations = {
                        navController.navigate(TopLevelDestination.LOCATIONS.route) { launchSingleTop = true }
                    },
                )
            }
            composable(TopLevelDestination.LOCATIONS.route) {
                LocationsScreen()
            }
            composable(TopLevelDestination.PREMIUM.route) {
                PremiumScreen()
            }
            composable(TopLevelDestination.PROFILE.route) {
                ProfileScreen(
                    onNavigateToAuth = { navController.navigate(Routes.AUTHENTICATION) },
                    onNavigateToDevices = { navController.navigate(Routes.DEVICES) },
                    onNavigateToSupport = { navController.navigate(Routes.SUPPORT) },
                    onNavigateToPrivacy = { navController.navigate(Routes.PRIVACY) },
                )
            }
            composable(TopLevelDestination.SETTINGS.route) {
                SettingsScreen(
                    onNavigateToLanguage = { navController.navigate(Routes.LANGUAGE) },
                    onNavigateToNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                    onNavigateToSplitTunneling = { navController.navigate(Routes.SPLIT_TUNNELING) },
                    onNavigateToSupport = { navController.navigate(Routes.SUPPORT) },
                    onNavigateToPrivacy = { navController.navigate(Routes.PRIVACY) },
                    onNavigateToAbout = { navController.navigate(Routes.ABOUT) },
                )
            }
            composable(Routes.SUPPORT) {
                SupportScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Routes.AUTHENTICATION) {
                AuthenticationScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onAuthenticated = { navController.popBackStack() },
                )
            }
            composable(Routes.DEVICES) {
                DeviceManagementScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Routes.SPLIT_TUNNELING) {
                SplitTunnelingScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Routes.NOTIFICATIONS) {
                NotificationSettingsScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Routes.LANGUAGE) {
                LanguageScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Routes.PRIVACY) {
                PrivacyScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Routes.ABOUT) {
                AboutScreen(onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}
