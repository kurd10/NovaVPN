package com.novavpn.features.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
import com.novavpn.core.designsystem.component.TechnicalValue
import com.novavpn.core.designsystem.theme.NovaSpacing
import com.novavpn.core.ui.appErrorMessage
import com.novavpn.domain.models.InstalledApp
import com.novavpn.domain.models.SplitTunnelingMode

@Composable
fun SplitTunnelingScreen(
    onNavigateBack: () -> Unit,
    viewModel: SplitTunnelingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SplitTunnelingContent(
        state = uiState,
        onNavigateBack = onNavigateBack,
        onModeChange = viewModel::onModeChange,
        onQueryChange = viewModel::onQueryChange,
        onToggleApp = viewModel::onToggleApp,
        onRetry = viewModel::loadApps,
    )
}

@Composable
fun SplitTunnelingContent(
    state: SplitTunnelingUiState,
    onNavigateBack: () -> Unit,
    onModeChange: (SplitTunnelingMode) -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleApp: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        NovaTopAppBar(
            title = stringResource(R.string.settings_split_tunneling),
            onNavigateBack = onNavigateBack,
        )
        Column(
            modifier = Modifier
                .padding(horizontal = NovaSpacing.lg)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(NovaSpacing.md),
        ) {
            InfoBanner(
                title = stringResource(R.string.split_demo_title),
                message = stringResource(R.string.split_demo_message),
                tone = BannerTone.DEMO,
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(NovaSpacing.sm),
            ) {
                ModeRow(
                    mode = SplitTunnelingMode.OFF,
                    selectedMode = state.mode,
                    title = stringResource(R.string.split_mode_off),
                    description = stringResource(R.string.split_mode_off_description),
                    onModeChange = onModeChange,
                )
                ModeRow(
                    mode = SplitTunnelingMode.INCLUDE_SELECTED,
                    selectedMode = state.mode,
                    title = stringResource(R.string.split_mode_include),
                    description = stringResource(R.string.split_mode_include_description, state.includedCount),
                    onModeChange = onModeChange,
                )
                ModeRow(
                    mode = SplitTunnelingMode.EXCLUDE_SELECTED,
                    selectedMode = state.mode,
                    title = stringResource(R.string.split_mode_exclude),
                    description = stringResource(R.string.split_mode_exclude_description, state.excludedCount),
                    onModeChange = onModeChange,
                )
            }

            if (state.mode == SplitTunnelingMode.OFF) {
                InfoBanner(
                    title = stringResource(R.string.split_select_mode_title),
                    message = stringResource(R.string.split_select_mode_message),
                    tone = BannerTone.INFO,
                )
            } else {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(stringResource(R.string.split_search_label)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.locations_search_clear))
                            }
                        }
                    },
                )

                when (val appsState = state.appsState) {
                    Loadable.Loading -> LoadingState()
                    Loadable.Empty -> EmptyState(
                        title = stringResource(R.string.split_no_apps_title),
                        message = stringResource(R.string.split_no_apps_message),
                    )
                    is Loadable.Failed -> ErrorState(
                        message = appErrorMessage(appsState.error),
                        onRetry = onRetry,
                    )
                    is Loadable.Ready -> {
                        if (state.filteredApps.isEmpty()) {
                            EmptyState(
                                title = stringResource(R.string.split_no_matches_title),
                                message = stringResource(R.string.split_no_matches_message),
                            )
                        } else {
                            LazyColumn(modifier = Modifier.weight(1f)) {
                                items(state.filteredApps, key = { it.packageName }) { app ->
                                    AppRow(
                                        app = app,
                                        selected = app.packageName in state.selectedPackages,
                                        onToggle = { onToggleApp(app.packageName) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeRow(
    mode: SplitTunnelingMode,
    selectedMode: SplitTunnelingMode,
    title: String,
    description: String,
    onModeChange: (SplitTunnelingMode) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = mode == selectedMode,
                onClick = { onModeChange(mode) },
                role = Role.RadioButton,
            ),
        shape = MaterialTheme.shapes.medium,
        color = if (mode == selectedMode) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            1.dp,
            if (mode == selectedMode) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Row(
            modifier = Modifier.padding(NovaSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            RadioButton(selected = mode == selectedMode, onClick = null)
        }
    }
}

@Composable
private fun AppRow(
    app: InstalledApp,
    selected: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = NovaSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = selected, onCheckedChange = null)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = app.label, style = MaterialTheme.typography.bodyLarge)
            TechnicalValue(text = app.packageName)
        }
    }
}
