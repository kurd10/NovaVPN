package com.novavpn.features.servers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novavpn.R
import com.novavpn.core.common.Loadable
import com.novavpn.core.designsystem.component.BannerTone
import com.novavpn.core.designsystem.component.EmptyState
import com.novavpn.core.designsystem.component.ErrorState
import com.novavpn.core.designsystem.component.InfoBanner
import com.novavpn.core.designsystem.component.LoadingState
import com.novavpn.core.designsystem.component.NovaTopAppBar
import com.novavpn.core.designsystem.component.OfflineBanner
import com.novavpn.core.designsystem.component.StatusPill
import com.novavpn.core.designsystem.component.StatusTone
import com.novavpn.core.designsystem.theme.NovaSpacing
import com.novavpn.core.ui.appErrorMessage
import com.novavpn.domain.models.PlanTier
import com.novavpn.domain.models.ServerLocation
import com.novavpn.domain.models.ServerTier
import com.novavpn.domain.usecases.isEligibleFor

@Composable
fun LocationsScreen(
    viewModel: LocationsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LocationsContent(
        state = uiState,
        onQueryChange = viewModel::onQueryChange,
        onSelectServer = viewModel::selectServer,
        onAutoSelect = viewModel::autoSelectServer,
        onRetry = viewModel::loadCatalog,
    )
}

@Composable
fun LocationsContent(
    state: LocationsUiState,
    onQueryChange: (String) -> Unit,
    onSelectServer: (ServerLocation) -> Unit,
    onAutoSelect: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        NovaTopAppBar(title = stringResource(R.string.locations_title))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = NovaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(NovaSpacing.md),
        ) {
            OfflineBanner(isOffline = !state.isOnline)

            if (!state.isProviderConfigured) {
                InfoBanner(
                    title = stringResource(R.string.locations_provider_missing_title),
                    message = stringResource(R.string.locations_provider_missing_message),
                    tone = BannerTone.INFO,
                )
                EmptyState(
                    title = stringResource(R.string.locations_empty_title),
                    message = stringResource(R.string.locations_empty_message),
                )
                return@Column
            }

            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(stringResource(R.string.locations_search_label)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = stringResource(R.string.locations_search_clear),
                            )
                        }
                    }
                },
            )

            OutlinedButton(
                onClick = onAutoSelect,
                enabled = state.hasEligibleAvailableServer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(NovaSpacing.sm))
                Text(stringResource(R.string.locations_auto_select))
            }

            when (val catalogState = state.catalogState) {
                Loadable.Loading -> LoadingState()
                Loadable.Empty -> EmptyState(
                    title = stringResource(R.string.locations_empty_title),
                    message = stringResource(R.string.locations_empty_message),
                    actionLabel = stringResource(R.string.action_retry),
                    onAction = onRetry,
                )
                is Loadable.Failed -> ErrorState(
                    message = appErrorMessage(catalogState.error),
                    onRetry = onRetry,
                )
                is Loadable.Ready -> {
                    if (state.servers.isEmpty()) {
                        EmptyState(
                            title = stringResource(R.string.locations_no_matches_title),
                            message = stringResource(R.string.locations_no_matches_message),
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(NovaSpacing.sm),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = NovaSpacing.xl),
                        ) {
                            items(state.servers, key = { it.id }) { server ->
                                ServerRow(
                                    server = server,
                                    isSelected = server.id == state.selectedServerId,
                                    isEligible = server.isEligibleFor(state.tier),
                                    onClick = { onSelectServer(server) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ServerRow(
    server: ServerLocation,
    isSelected: Boolean,
    isEligible: Boolean,
    onClick: () -> Unit,
) {
    val selectable = server.isAvailable && isEligible
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = selectable, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(NovaSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = server.countryCode,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            Spacer(modifier = Modifier.size(NovaSpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${server.city}, ${server.countryName}",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(NovaSpacing.sm)) {
                    Text(
                        text = if (server.isAvailable) {
                            stringResource(R.string.locations_available)
                        } else {
                            stringResource(R.string.locations_unavailable)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (server.isAvailable) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                    )
                    if (server.tier == ServerTier.PREMIUM) {
                        Text(
                            text = stringResource(R.string.tier_premium),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                    // Latency and load are intentionally not shown: no provider measurements exist.
                }
            }
            when {
                !isEligible -> StatusPill(
                    label = stringResource(R.string.locations_plan_required),
                    tone = StatusTone.DISCONNECTED,
                )
                !server.isAvailable -> Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = stringResource(R.string.locations_unavailable),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                isSelected -> Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = stringResource(R.string.locations_selected),
                    tint = MaterialTheme.colorScheme.primary,
                )
                else -> RadioButton(selected = false, onClick = null)
            }
        }
    }
}
