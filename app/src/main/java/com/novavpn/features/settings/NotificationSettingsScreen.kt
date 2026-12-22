package com.novavpn.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novavpn.R
import com.novavpn.core.designsystem.component.BannerTone
import com.novavpn.core.designsystem.component.InfoBanner
import com.novavpn.core.designsystem.component.NovaCard
import com.novavpn.core.designsystem.component.NovaTopAppBar
import com.novavpn.core.designsystem.component.SettingRow
import com.novavpn.core.designsystem.theme.NovaSpacing
import com.novavpn.domain.models.NotificationCategory
import com.novavpn.domain.models.NotificationPreferences
import com.novavpn.domain.models.isEnabled

@Composable
fun NotificationSettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: NotificationSettingsViewModel = hiltViewModel(),
) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    NotificationSettingsContent(
        preferences = preferences,
        onNavigateBack = onNavigateBack,
        onCategoryChange = viewModel::setCategory,
    )
}

@Composable
fun NotificationSettingsContent(
    preferences: NotificationPreferences,
    onNavigateBack: () -> Unit,
    onCategoryChange: (NotificationCategory, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        NovaTopAppBar(
            title = stringResource(R.string.settings_notifications),
            onNavigateBack = onNavigateBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = NovaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(NovaSpacing.lg),
        ) {
            InfoBanner(
                title = stringResource(R.string.notifications_delivery_title),
                message = stringResource(R.string.notifications_delivery_message),
                tone = BannerTone.INFO,
            )

            NovaCard {
                NotificationRow(
                    title = stringResource(R.string.notifications_subscription),
                    subtitle = stringResource(R.string.notifications_subscription_subtitle),
                    checked = preferences.isEnabled(NotificationCategory.SUBSCRIPTION_UPDATES),
                    onCheckedChange = { onCategoryChange(NotificationCategory.SUBSCRIPTION_UPDATES, it) },
                )
                HorizontalDivider()
                NotificationRow(
                    title = stringResource(R.string.notifications_announcements),
                    subtitle = stringResource(R.string.notifications_announcements_subtitle),
                    checked = preferences.isEnabled(NotificationCategory.SERVICE_ANNOUNCEMENTS),
                    onCheckedChange = { onCategoryChange(NotificationCategory.SERVICE_ANNOUNCEMENTS, it) },
                )
                HorizontalDivider()
                NotificationRow(
                    title = stringResource(R.string.notifications_maintenance),
                    subtitle = stringResource(R.string.notifications_maintenance_subtitle),
                    checked = preferences.isEnabled(NotificationCategory.MAINTENANCE),
                    onCheckedChange = { onCategoryChange(NotificationCategory.MAINTENANCE, it) },
                )
                HorizontalDivider()
                NotificationRow(
                    title = stringResource(R.string.notifications_promotions),
                    subtitle = stringResource(R.string.notifications_promotions_subtitle),
                    checked = preferences.isEnabled(NotificationCategory.PROMOTIONS),
                    onCheckedChange = { onCategoryChange(NotificationCategory.PROMOTIONS, it) },
                )
            }
        }
    }
}

@Composable
private fun NotificationRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    SettingRow(
        title = title,
        subtitle = subtitle,
        trailing = { Switch(checked = checked, onCheckedChange = onCheckedChange) },
    )
}
