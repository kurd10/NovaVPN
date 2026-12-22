package com.novavpn.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.novavpn.R
import com.novavpn.core.designsystem.component.BannerTone
import com.novavpn.core.designsystem.component.InfoBanner
import com.novavpn.core.designsystem.component.NovaCard
import com.novavpn.core.designsystem.component.NovaTopAppBar
import com.novavpn.core.designsystem.theme.NovaSpacing

@Composable
fun PrivacyScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        NovaTopAppBar(
            title = stringResource(R.string.settings_privacy),
            onNavigateBack = onNavigateBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = NovaSpacing.lg)
                .padding(bottom = NovaSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(NovaSpacing.lg),
        ) {
            InfoBanner(
                title = stringResource(R.string.privacy_draft_title),
                message = stringResource(R.string.privacy_draft_message),
                tone = BannerTone.WARNING,
            )
            PrivacySection(R.string.privacy_collect_title, R.string.privacy_collect_body)
            PrivacySection(R.string.privacy_vpn_title, R.string.privacy_vpn_body)
            PrivacySection(R.string.privacy_future_title, R.string.privacy_future_body)
            PrivacySection(R.string.privacy_never_title, R.string.privacy_never_body)
            PrivacySection(R.string.privacy_retention_title, R.string.privacy_retention_body)
        }
    }
}

@Composable
private fun PrivacySection(titleRes: Int, bodyRes: Int) {
    NovaCard {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(bodyRes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = NovaSpacing.sm),
        )
    }
}
