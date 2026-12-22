package com.novavpn.features.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novavpn.R
import com.novavpn.core.common.Loadable
import com.novavpn.core.designsystem.component.BannerTone
import com.novavpn.core.designsystem.component.InfoBanner
import com.novavpn.core.designsystem.component.LoadingState
import com.novavpn.core.designsystem.component.NovaCard
import com.novavpn.core.designsystem.component.NovaTopAppBar
import com.novavpn.core.designsystem.component.StatusPill
import com.novavpn.core.designsystem.component.StatusTone
import com.novavpn.core.designsystem.component.TechnicalValue
import com.novavpn.core.designsystem.theme.NovaSpacing

@Composable
fun DeviceManagementScreen(
    onNavigateBack: () -> Unit,
    viewModel: DeviceManagementViewModel = hiltViewModel(),
) {
    val deviceState by viewModel.uiState.collectAsStateWithLifecycle()
    DeviceManagementContent(
        deviceState = deviceState,
        onNavigateBack = onNavigateBack,
    )
}

@Composable
fun DeviceManagementContent(
    deviceState: Loadable<com.novavpn.domain.models.DeviceInfo>,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        NovaTopAppBar(
            title = stringResource(R.string.devices_title),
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
                title = stringResource(R.string.devices_policy_title),
                message = stringResource(R.string.devices_policy_message),
                tone = BannerTone.INFO,
            )

            NovaCard {
                when (deviceState) {
                    Loadable.Loading -> LoadingState()
                    Loadable.Empty -> Text(stringResource(R.string.value_unavailable))
                    is Loadable.Failed -> Text(stringResource(R.string.value_unavailable))
                    is Loadable.Ready -> {
                        val device = deviceState.value
                        androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Phone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Column(modifier = Modifier.padding(start = NovaSpacing.sm)) {
                                Text(text = device.displayName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = stringResource(R.string.devices_this_device),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        TechnicalValue(text = device.id)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = NovaSpacing.sm))
                        StatusPill(
                            label = stringResource(R.string.profile_device_backend_status),
                            tone = StatusTone.DISCONNECTED,
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.devices_transfer_action))
            }
            Text(
                text = stringResource(R.string.devices_transfer_unavailable),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
