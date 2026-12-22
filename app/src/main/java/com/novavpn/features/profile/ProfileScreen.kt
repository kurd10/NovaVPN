package com.novavpn.features.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novavpn.R
import com.novavpn.core.common.Loadable
import com.novavpn.core.designsystem.component.LoadingState
import com.novavpn.core.designsystem.component.NovaCard
import com.novavpn.core.designsystem.component.NovaTopAppBar
import com.novavpn.core.designsystem.component.SettingRow
import com.novavpn.core.designsystem.component.StatusPill
import com.novavpn.core.designsystem.component.StatusTone
import com.novavpn.core.designsystem.component.TechnicalValue
import com.novavpn.core.designsystem.theme.NovaSpacing
import com.novavpn.core.ui.appErrorMessage
import com.novavpn.domain.models.AuthState

@Composable
fun ProfileScreen(
    onNavigateToAuth: () -> Unit,
    onNavigateToDevices: () -> Unit,
    onNavigateToSupport: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileContent(
        state = uiState,
        onSignIn = onNavigateToAuth,
        onSignOut = viewModel::signOut,
        onResendVerification = viewModel::resendVerificationEmail,
        onNavigateToDevices = onNavigateToDevices,
        onNavigateToSupport = onNavigateToSupport,
        onNavigateToPrivacy = onNavigateToPrivacy,
    )
}

@Composable
fun ProfileContent(
    state: ProfileUiState,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onResendVerification: () -> Unit,
    onNavigateToDevices: () -> Unit,
    onNavigateToSupport: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        NovaTopAppBar(title = stringResource(R.string.profile_title))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = NovaSpacing.lg)
                .padding(bottom = NovaSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(NovaSpacing.lg),
        ) {
            AccountCard(
                authState = state.authState,
                onSignIn = onSignIn,
                onSignOut = onSignOut,
                onResendVerification = onResendVerification,
                verificationSent = state.verificationSent,
                verificationError = state.verificationError,
            )
            DeviceCard(device = state.device, onNavigateToDevices = onNavigateToDevices)

            NovaCard {
                SettingRow(
                    title = stringResource(R.string.profile_support),
                    icon = Icons.Filled.Email,
                    onClick = onNavigateToSupport,
                )
                HorizontalDivider()
                SettingRow(
                    title = stringResource(R.string.profile_privacy),
                    icon = Icons.Filled.Lock,
                    onClick = onNavigateToPrivacy,
                )
            }
        }
    }
}

@Composable
private fun AccountCard(
    authState: AuthState,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onResendVerification: () -> Unit,
    verificationSent: Boolean,
    verificationError: com.novavpn.core.common.AppError?,
) {
    NovaCard {
        when (authState) {
            AuthState.Unknown -> LoadingState()
            AuthState.SignedOut -> {
                Text(
                    text = stringResource(R.string.profile_signed_out_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.profile_signed_out_message),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(NovaSpacing.md))
                Button(onClick = onSignIn, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.action_sign_in))
                }
            }
            is AuthState.SignedIn -> {
                val profile = authState.profile
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = profile.displayName.take(1).uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Spacer(modifier = Modifier.size(NovaSpacing.md))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = profile.displayName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = profile.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(NovaSpacing.md))
                Row(horizontalArrangement = Arrangement.spacedBy(NovaSpacing.sm)) {
                    if (profile.isEmailVerified) {
                        StatusPill(
                            label = stringResource(R.string.profile_email_verified),
                            tone = StatusTone.CONNECTED,
                        )
                    } else {
                        StatusPill(
                            label = stringResource(R.string.profile_email_unverified),
                            tone = StatusTone.CONNECTING,
                        )
                    }
                }
                if (!profile.isEmailVerified) {
                    Spacer(modifier = Modifier.height(NovaSpacing.sm))
                    TextButton(onClick = onResendVerification) {
                        Text(stringResource(R.string.profile_resend_verification))
                    }
                    if (verificationSent) {
                        Text(
                            text = stringResource(R.string.profile_verification_sent),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (verificationError != null) {
                        Text(
                            text = appErrorMessage(verificationError),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Text(
                        text = stringResource(R.string.profile_verification_refresh_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(NovaSpacing.md))
                OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.action_sign_out))
                }
            }
        }
    }
}

@Composable
private fun DeviceCard(
    device: Loadable<com.novavpn.domain.models.DeviceInfo>,
    onNavigateToDevices: () -> Unit,
) {
    NovaCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Phone,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.size(NovaSpacing.sm))
            Text(
                text = stringResource(R.string.profile_active_device),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Spacer(modifier = Modifier.height(NovaSpacing.sm))
        when (device) {
            Loadable.Loading -> LoadingState()
            Loadable.Empty -> Text(stringResource(R.string.value_unavailable))
            is Loadable.Failed -> Text(
                text = stringResource(R.string.value_unavailable),
                style = MaterialTheme.typography.bodySmall,
            )
            is Loadable.Ready -> {
                val info = device.value
                Text(text = info.displayName, style = MaterialTheme.typography.bodyMedium)
                TechnicalValue(text = info.id.take(8) + "…")
                Spacer(modifier = Modifier.height(NovaSpacing.sm))
                StatusPill(
                    label = stringResource(R.string.profile_device_backend_status),
                    tone = StatusTone.DISCONNECTED,
                )
            }
        }
        Spacer(modifier = Modifier.height(NovaSpacing.sm))
        OutlinedButton(onClick = onNavigateToDevices, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.profile_manage_devices))
        }
    }
}
