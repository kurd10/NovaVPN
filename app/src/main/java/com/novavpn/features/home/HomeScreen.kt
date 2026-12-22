package com.novavpn.features.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novavpn.R
import com.novavpn.core.common.formatSpeed
import com.novavpn.core.common.toClockString
import com.novavpn.core.designsystem.component.InfoBanner
import com.novavpn.core.designsystem.component.NovaCard
import com.novavpn.core.designsystem.component.NovaTopAppBar
import com.novavpn.core.designsystem.component.OfflineBanner
import com.novavpn.core.designsystem.component.StatusPill
import com.novavpn.core.designsystem.component.StatusTone
import com.novavpn.core.designsystem.component.TechnicalValue
import com.novavpn.core.designsystem.component.BannerTone
import com.novavpn.core.designsystem.theme.LocalStatusColors
import com.novavpn.core.designsystem.theme.NovaSpacing
import com.novavpn.core.ui.vpnErrorMessage
import com.novavpn.domain.models.ServerLocation
import com.novavpn.domain.models.ServerTier
import com.novavpn.domain.models.VpnConnectionState
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    onNavigateToLocations: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(
        state = uiState,
        onConnect = viewModel::connect,
        onDisconnect = viewModel::disconnect,
        onNavigateToLocations = onNavigateToLocations,
    )
}

@Composable
fun HomeContent(
    state: HomeUiState,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onNavigateToLocations: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        NovaTopAppBar(title = stringResource(R.string.app_name))
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = NovaSpacing.lg)
                .padding(top = NovaSpacing.sm, bottom = NovaSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(NovaSpacing.lg),
        ) {
            OfflineBanner(isOffline = !state.isOnline)

            ConnectionCard(
                connection = state.connection,
                isProviderConfigured = state.isProviderConfigured,
                onConnect = onConnect,
                onDisconnect = onDisconnect,
            )

            SelectedLocationCard(
                server = state.selectedServer,
                isProviderConfigured = state.isProviderConfigured,
                onNavigateToLocations = onNavigateToLocations,
            )

            SessionDetailsCard(connection = state.connection)

            if (state.connection is VpnConnectionState.Error) {
                InfoBanner(
                    title = stringResource(R.string.home_error_title),
                    message = vpnErrorMessage(state.connection.error),
                    tone = BannerTone.ERROR,
                )
            }

            InfoBanner(
                title = stringResource(R.string.home_provider_status_title),
                message = if (state.isProviderConfigured) {
                    stringResource(R.string.home_provider_status_configured)
                } else {
                    stringResource(R.string.home_provider_status_not_configured)
                },
                tone = BannerTone.INFO,
            )
        }
    }
}

private data class ConnectionPresentation(
    val pillLabel: String,
    val tone: StatusTone,
    val headline: String,
    val supporting: String,
    val actionLabel: String,
    val actionEnabled: Boolean,
    val actionIsDisconnect: Boolean,
)

@Composable
private fun connectionPresentation(
    state: VpnConnectionState,
    isProviderConfigured: Boolean,
): ConnectionPresentation {
    if (!isProviderConfigured) {
        return ConnectionPresentation(
            pillLabel = stringResource(R.string.status_not_available),
            tone = StatusTone.DISCONNECTED,
            headline = stringResource(R.string.home_headline_not_configured),
            supporting = stringResource(R.string.home_supporting_not_configured),
            actionLabel = stringResource(R.string.home_action_connect),
            actionEnabled = false,
            actionIsDisconnect = false,
        )
    }

    return when (state) {
        VpnConnectionState.Disconnected -> ConnectionPresentation(
            pillLabel = stringResource(R.string.status_disconnected),
            tone = StatusTone.DISCONNECTED,
            headline = stringResource(R.string.home_headline_disconnected),
            supporting = stringResource(R.string.home_supporting_disconnected),
            actionLabel = stringResource(R.string.home_action_connect),
            actionEnabled = true,
            actionIsDisconnect = false,
        )
        VpnConnectionState.Connecting -> ConnectionPresentation(
            pillLabel = stringResource(R.string.status_connecting),
            tone = StatusTone.CONNECTING,
            headline = stringResource(R.string.home_headline_connecting),
            supporting = stringResource(R.string.home_supporting_connecting),
            actionLabel = stringResource(R.string.status_connecting),
            actionEnabled = false,
            actionIsDisconnect = false,
        )
        is VpnConnectionState.Connected -> if (state.session.isDemo) {
            ConnectionPresentation(
                pillLabel = stringResource(R.string.status_demo_session),
                tone = StatusTone.DEMO,
                headline = stringResource(R.string.home_headline_demo_active),
                supporting = stringResource(R.string.home_supporting_demo_active),
                actionLabel = stringResource(R.string.home_action_disconnect),
                actionEnabled = true,
                actionIsDisconnect = true,
            )
        } else {
            ConnectionPresentation(
                pillLabel = stringResource(R.string.status_connected),
                tone = StatusTone.CONNECTED,
                headline = stringResource(R.string.home_headline_connected),
                supporting = stringResource(R.string.home_supporting_connected),
                actionLabel = stringResource(R.string.home_action_disconnect),
                actionEnabled = true,
                actionIsDisconnect = true,
            )
        }
        VpnConnectionState.Disconnecting -> ConnectionPresentation(
            pillLabel = stringResource(R.string.status_disconnecting),
            tone = StatusTone.CONNECTING,
            headline = stringResource(R.string.home_headline_disconnecting),
            supporting = stringResource(R.string.home_supporting_disconnecting),
            actionLabel = stringResource(R.string.status_disconnecting),
            actionEnabled = false,
            actionIsDisconnect = true,
        )
        is VpnConnectionState.Error -> ConnectionPresentation(
            pillLabel = stringResource(R.string.status_error),
            tone = StatusTone.ERROR,
            headline = stringResource(R.string.home_headline_error),
            supporting = vpnErrorMessage(state.error),
            actionLabel = stringResource(R.string.home_action_try_again),
            actionEnabled = true,
            actionIsDisconnect = false,
        )
    }
}

@Composable
private fun ConnectionCard(
    connection: VpnConnectionState,
    isProviderConfigured: Boolean,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
) {
    val presentation = connectionPresentation(connection, isProviderConfigured)
    val status = LocalStatusColors.current
    val statusColor = when (presentation.tone) {
        StatusTone.CONNECTED -> status.connected
        StatusTone.CONNECTING -> status.connecting
        StatusTone.DISCONNECTED -> status.disconnected
        StatusTone.ERROR -> status.error
        StatusTone.DEMO -> status.demo
    }

    NovaCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(NovaSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(statusColor.container),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_shield),
                    contentDescription = null,
                    tint = statusColor.content,
                    modifier = Modifier.size(44.dp),
                )
            }

            StatusPill(label = presentation.pillLabel, tone = presentation.tone)

            Text(
                text = presentation.headline,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = presentation.supporting,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(NovaSpacing.xs))

            Button(
                onClick = if (presentation.actionIsDisconnect) onDisconnect else onConnect,
                enabled = presentation.actionEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(presentation.actionLabel)
            }
        }
    }
}

@Composable
private fun SelectedLocationCard(
    server: ServerLocation?,
    isProviderConfigured: Boolean,
    onNavigateToLocations: () -> Unit,
) {
    NovaCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Place,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.size(NovaSpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_location_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = when {
                        server != null -> "${server.city}, ${server.countryName}"
                        isProviderConfigured -> stringResource(R.string.home_automatic_location)
                        else -> stringResource(R.string.home_no_location_available)
                    },
                    style = MaterialTheme.typography.titleMedium,
                )
                if (server != null) {
                    TierBadge(tier = server.tier)
                }
            }
            TextButton(onClick = onNavigateToLocations) {
                Text(stringResource(R.string.home_change_location))
            }
        }
    }
}

@Composable
private fun TierBadge(tier: ServerTier) {
    val label = when (tier) {
        ServerTier.FREE -> stringResource(R.string.tier_free)
        ServerTier.PREMIUM -> stringResource(R.string.tier_premium)
    }
    Surface(
        color = if (tier == ServerTier.PREMIUM) {
            MaterialTheme.colorScheme.tertiaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        contentColor = if (tier == ServerTier.PREMIUM) {
            MaterialTheme.colorScheme.onTertiaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = NovaSpacing.sm, vertical = NovaSpacing.xxs),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun SessionDetailsCard(connection: VpnConnectionState) {
    val session = (connection as? VpnConnectionState.Connected)?.session
    if (session == null) return

    val duration = rememberSessionDuration(session.connectedAt)
    val stats = session.stats

    NovaCard {
        Text(
            text = stringResource(R.string.home_session_details),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(NovaSpacing.sm))
        StatRow(label = stringResource(R.string.home_duration), value = duration)
        HorizontalDivider(modifier = Modifier.padding(vertical = NovaSpacing.xs))
        StatRow(
            label = stringResource(R.string.home_download),
            value = formatSpeed(stats?.downloadBytesPerSecond),
        )
        StatRow(
            label = stringResource(R.string.home_upload),
            value = formatSpeed(stats?.uploadBytesPerSecond),
        )
        StatRow(
            label = stringResource(R.string.home_latency),
            value = stats?.latencyMs?.let { "$it ms" },
        )
        StatRow(
            label = stringResource(R.string.home_server_load),
            value = stats?.serverLoadPercent?.let { "$it%" },
        )
        if (stats == null) {
            Spacer(modifier = Modifier.height(NovaSpacing.sm))
            Text(
                text = stringResource(R.string.home_stats_unavailable),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatRow(label: String, value: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = NovaSpacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (value != null) {
            TechnicalValue(text = value)
        } else {
            Text(
                text = stringResource(R.string.value_unavailable),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun rememberSessionDuration(startedAt: Instant?): String {
    var now by remember(startedAt) { mutableStateOf(Instant.now()) }
    LaunchedEffect(startedAt) {
        if (startedAt == null) return@LaunchedEffect
        while (true) {
            now = Instant.now()
            delay(1_000)
        }
    }
    return remember(startedAt, now) {
        if (startedAt == null) "--:--:--" else Duration.between(startedAt, now).toClockString()
    }
}
