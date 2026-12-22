package com.novavpn.features.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novavpn.R
import com.novavpn.core.designsystem.component.BannerTone
import com.novavpn.core.designsystem.component.InfoBanner
import com.novavpn.core.designsystem.component.NovaCard
import com.novavpn.core.designsystem.component.NovaTopAppBar
import com.novavpn.core.designsystem.component.SectionHeader
import com.novavpn.core.designsystem.component.SettingRow
import com.novavpn.core.designsystem.theme.NovaSpacing
import com.novavpn.domain.models.ThemeMode

@Composable
fun SettingsScreen(
    onNavigateToLanguage: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToSplitTunneling: () -> Unit,
    onNavigateToSupport: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToAbout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsContent(
        state = uiState,
        onThemeChange = viewModel::setThemeMode,
        onAutoReconnectChange = viewModel::setAutoReconnect,
        onNavigateToLanguage = onNavigateToLanguage,
        onNavigateToNotifications = onNavigateToNotifications,
        onNavigateToSplitTunneling = onNavigateToSplitTunneling,
        onNavigateToSupport = onNavigateToSupport,
        onNavigateToPrivacy = onNavigateToPrivacy,
        onNavigateToAbout = onNavigateToAbout,
    )
}

@Composable
fun SettingsContent(
    state: SettingsUiState,
    onThemeChange: (ThemeMode) -> Unit,
    onAutoReconnectChange: (Boolean) -> Unit,
    onNavigateToLanguage: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToSplitTunneling: () -> Unit,
    onNavigateToSupport: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Column(modifier = modifier.fillMaxSize()) {
        NovaTopAppBar(title = stringResource(R.string.settings_title))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = NovaSpacing.lg)
                .padding(bottom = NovaSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(NovaSpacing.md),
        ) {
            SectionHeader(title = stringResource(R.string.settings_appearance))
            NovaCard {
                ThemeMode.entries.forEach { mode ->
                    val label = when (mode) {
                        ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
                        ThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
                        ThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("theme_${mode.name}")
                            .selectable(
                                selected = state.preferences.themeMode == mode,
                                onClick = { onThemeChange(mode) },
                                role = androidx.compose.ui.semantics.Role.RadioButton,
                            )
                            .padding(vertical = NovaSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        RadioButton(selected = state.preferences.themeMode == mode, onClick = null)
                    }
                }
                HorizontalDivider()
                SettingRow(
                    title = stringResource(R.string.settings_language),
                    subtitle = stringResource(R.string.settings_language_subtitle),
                    onClick = onNavigateToLanguage,
                )
            }

            SectionHeader(title = stringResource(R.string.settings_connection))
            NovaCard {
                SettingRow(
                    title = stringResource(R.string.settings_auto_reconnect),
                    subtitle = stringResource(R.string.settings_auto_reconnect_subtitle),
                    trailing = {
                        Switch(
                            checked = state.preferences.autoReconnect,
                            onCheckedChange = onAutoReconnectChange,
                        )
                    },
                )
                HorizontalDivider()
                SettingRow(
                    title = stringResource(R.string.settings_split_tunneling),
                    subtitle = stringResource(R.string.settings_split_tunneling_subtitle),
                    icon = Icons.Filled.Settings,
                    onClick = onNavigateToSplitTunneling,
                )
                HorizontalDivider()
                SettingRow(
                    title = stringResource(R.string.settings_notifications),
                    subtitle = stringResource(R.string.settings_notifications_subtitle),
                    icon = Icons.Filled.Notifications,
                    onClick = onNavigateToNotifications,
                )
            }

            SectionHeader(title = stringResource(R.string.settings_protection))
            InfoBanner(
                title = stringResource(R.string.settings_protection_title),
                message = stringResource(R.string.settings_protection_message),
                tone = BannerTone.INFO,
            )
            OutlinedButton(
                onClick = {
                    val intent = Intent(Settings.ACTION_VPN_SETTINGS)
                    runCatching { context.startActivity(intent) }
                        .onFailure {
                            runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                        }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.settings_open_vpn_settings))
            }

            SectionHeader(title = stringResource(R.string.settings_more))
            NovaCard {
                SettingRow(
                    title = stringResource(R.string.settings_support),
                    icon = Icons.Filled.Email,
                    onClick = onNavigateToSupport,
                )
                HorizontalDivider()
                SettingRow(
                    title = stringResource(R.string.settings_privacy),
                    icon = Icons.Filled.Lock,
                    onClick = onNavigateToPrivacy,
                )
                HorizontalDivider()
                SettingRow(
                    title = stringResource(R.string.settings_about),
                    icon = Icons.Filled.Info,
                    onClick = onNavigateToAbout,
                )
            }

            InfoBanner(
                title = stringResource(R.string.settings_security_note_title),
                message = stringResource(R.string.settings_security_note_message),
                tone = BannerTone.WARNING,
            )
        }
    }
}
