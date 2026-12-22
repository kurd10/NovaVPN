package com.novavpn.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.novavpn.BuildConfig
import com.novavpn.R
import com.novavpn.core.designsystem.component.NovaCard
import com.novavpn.core.designsystem.component.NovaTopAppBar
import com.novavpn.core.designsystem.component.TechnicalValue
import com.novavpn.core.designsystem.theme.NovaSpacing

@Composable
fun AboutScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        NovaTopAppBar(
            title = stringResource(R.string.settings_about),
            onNavigateBack = onNavigateBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = NovaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(NovaSpacing.lg),
        ) {
            NovaCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(NovaSpacing.sm),
                ) {
                    Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
                    TechnicalValue(text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.BUILD_TYPE})")
                }
            }

            NovaCard {
                AboutRow(stringResource(R.string.about_provider_label), stringResource(R.string.about_not_configured))
                AboutRow(stringResource(R.string.about_backend_label), stringResource(R.string.about_backend_firebase))
                AboutRow(stringResource(R.string.about_billing_label), stringResource(R.string.about_not_configured))
                AboutRow(stringResource(R.string.about_distribution_label), stringResource(R.string.about_distribution_development))
            }

            Text(
                text = stringResource(R.string.about_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.about_built_with),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = NovaSpacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}
