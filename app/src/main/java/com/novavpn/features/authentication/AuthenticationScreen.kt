package com.novavpn.features.authentication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.novavpn.R
import com.novavpn.core.designsystem.component.BannerTone
import com.novavpn.core.designsystem.component.InfoBanner
import com.novavpn.core.designsystem.component.NovaTopAppBar
import com.novavpn.core.designsystem.theme.NovaSpacing
import com.novavpn.core.ui.appErrorMessage
import kotlinx.coroutines.launch

@Composable
fun AuthenticationScreen(
    onNavigateBack: () -> Unit,
    onAuthenticated: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) onAuthenticated()
    }

    val googleSignIn = rememberGoogleSignInLauncher(
        onSuccess = viewModel::signInWithGoogle,
        onFailure = viewModel::onGoogleSignInFailed,
    )

    AuthenticationContent(
        state = uiState,
        onNavigateBack = onNavigateBack,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onDisplayNameChange = viewModel::onDisplayNameChange,
        onSwitchMode = viewModel::switchMode,
        onSubmit = viewModel::submit,
        onGoogleSignIn = googleSignIn,
    )
}

/**
 * Runs the Credential Manager Google ID flow and returns the ID token to the
 * view model. The token is exchanged for a Firebase session there.
 */
@Composable
private fun rememberGoogleSignInLauncher(
    onSuccess: (String) -> Unit,
    onFailure: () -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    return remember(context) {
        {
            scope.launch {
                try {
                    val credentialManager = CredentialManager.create(context)
                    val request = GetCredentialRequest.Builder()
                        .addCredentialOption(
                            GetGoogleIdOption.Builder()
                                .setFilterByAuthorizedAccounts(false)
                                .setServerClientId(context.getString(R.string.default_web_client_id))
                                .setAutoSelectEnabled(false)
                                .build(),
                        )
                        .build()

                    val response = credentialManager.getCredential(context = context, request = request)
                    val credential = response.credential
                    if (credential is CustomCredential &&
                        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                    ) {
                        val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data)
                        onSuccess(googleIdToken.idToken)
                    } else {
                        onFailure()
                    }
                } catch (error: GetCredentialException) {
                    onFailure()
                } catch (error: Exception) {
                    onFailure()
                }
            }
        }
    }
}

@Composable
fun AuthenticationContent(
    state: AuthUiState,
    onNavigateBack: () -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onSwitchMode: () -> Unit,
    onSubmit: () -> Unit,
    onGoogleSignIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isRegister = state.mode == AuthMode.REGISTER
    Column(modifier = modifier.fillMaxSize()) {
        NovaTopAppBar(
            title = if (isRegister) {
                stringResource(R.string.auth_register_title)
            } else {
                stringResource(R.string.auth_sign_in_title)
            },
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
                title = stringResource(R.string.auth_secure_title),
                message = stringResource(R.string.auth_secure_message),
                tone = BannerTone.INFO,
            )

            if (state.error != null) {
                InfoBanner(
                    title = stringResource(R.string.auth_error_title),
                    message = appErrorMessage(state.error),
                    tone = BannerTone.ERROR,
                )
            }

            if (isRegister) {
                OutlinedTextField(
                    value = state.displayName,
                    onValueChange = onDisplayNameChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_display_name"),
                    label = { Text(stringResource(R.string.auth_display_name_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
            }

            OutlinedTextField(
                value = state.email,
                onValueChange = onEmailChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_email"),
                label = { Text(stringResource(R.string.auth_email_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
            )

            OutlinedTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_password"),
                label = { Text(stringResource(R.string.auth_password_label)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                supportingText = {
                    Text(stringResource(R.string.auth_password_hint))
                },
            )

            Button(
                onClick = onSubmit,
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("auth_submit"),
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(end = NovaSpacing.sm)
                            .size(18.dp),
                        strokeWidth = 2.dp,
                    )
                }
                Text(
                    if (isRegister) {
                        stringResource(R.string.action_create_account)
                    } else {
                        stringResource(R.string.action_sign_in)
                    },
                )
            }

            TextButton(
                onClick = onSwitchMode,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_switch_mode"),
            ) {
                Text(
                    if (isRegister) {
                        stringResource(R.string.auth_switch_to_sign_in)
                    } else {
                        stringResource(R.string.auth_switch_to_register)
                    },
                )
            }

            OutlinedButton(
                onClick = onGoogleSignIn,
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_google"),
            ) {
                Text(stringResource(R.string.auth_google_sign_in))
            }
        }
    }
}
