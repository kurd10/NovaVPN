package com.novavpn.features.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novavpn.R
import com.novavpn.core.designsystem.component.BannerTone
import com.novavpn.core.designsystem.component.InfoBanner
import com.novavpn.core.designsystem.component.NovaCard
import com.novavpn.core.designsystem.component.NovaTopAppBar
import com.novavpn.core.designsystem.component.StatusPill
import com.novavpn.core.designsystem.component.StatusTone
import com.novavpn.core.designsystem.theme.NovaSpacing

private data class LanguageOption(
    val tag: String,
    @StringRes val labelRes: Int,
    val isDraft: Boolean = false,
)

private val languageOptions = listOf(
    LanguageOption(tag = "", labelRes = R.string.language_system),
    LanguageOption(tag = "en", labelRes = R.string.language_english),
    LanguageOption(tag = "ar", labelRes = R.string.language_arabic, isDraft = true),
    LanguageOption(tag = "ckb", labelRes = R.string.language_kurdish_sorani, isDraft = true),
)

@Composable
fun LanguageScreen(
    onNavigateBack: () -> Unit,
    viewModel: LanguageViewModel = hiltViewModel(),
) {
    val selectedTag by viewModel.selectedTag.collectAsStateWithLifecycle()
    LanguageContent(
        selectedTag = selectedTag,
        onNavigateBack = onNavigateBack,
        onLanguageSelected = viewModel::setLanguage,
    )
}

@Composable
fun LanguageContent(
    selectedTag: String,
    onNavigateBack: () -> Unit,
    onLanguageSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        NovaTopAppBar(
            title = stringResource(R.string.settings_language),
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
                title = stringResource(R.string.language_pending_title),
                message = stringResource(R.string.language_pending_message),
                tone = BannerTone.INFO,
            )

            NovaCard {
                languageOptions.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("language_option_${option.tag.ifBlank { "system" }}")
                            .selectable(
                                selected = selectedTag == option.tag,
                                onClick = { onLanguageSelected(option.tag) },
                                role = Role.RadioButton,
                            )
                            .padding(vertical = NovaSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(option.labelRes),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        if (option.isDraft) {
                            StatusPill(
                                label = stringResource(R.string.language_draft_badge),
                                tone = StatusTone.CONNECTING,
                            )
                        }
                        RadioButton(
                            selected = selectedTag == option.tag,
                            onClick = null,
                        )
                    }
                }
            }
        }
    }
}
