package com.novavpn.features.support

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.novavpn.R
import com.novavpn.core.designsystem.component.BannerTone
import com.novavpn.core.designsystem.component.InfoBanner
import com.novavpn.core.designsystem.component.NovaCard
import com.novavpn.core.designsystem.component.NovaTopAppBar
import com.novavpn.core.designsystem.component.StatusPill
import com.novavpn.core.designsystem.component.StatusTone
import com.novavpn.core.designsystem.theme.NovaSpacing

private data class Faq(val questionRes: Int, val answerRes: Int)

private val faqs = listOf(
    Faq(R.string.support_faq_connect_q, R.string.support_faq_connect_a),
    Faq(R.string.support_faq_protection_q, R.string.support_faq_protection_a),
    Faq(R.string.support_faq_stats_q, R.string.support_faq_stats_a),
    Faq(R.string.support_faq_account_q, R.string.support_faq_account_a),
)

@Composable
fun SupportScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expandedIndex by remember { mutableIntStateOf(-1) }

    Column(modifier = modifier.fillMaxSize()) {
        NovaTopAppBar(
            title = stringResource(R.string.support_title),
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
                title = stringResource(R.string.support_channels_pending_title),
                message = stringResource(R.string.support_channels_pending_message),
                tone = BannerTone.INFO,
            )

            NovaCard {
                Text(
                    text = stringResource(R.string.support_service_status),
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(
                    modifier = Modifier.padding(top = NovaSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.support_status_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                    )
                    StatusPill(
                        label = stringResource(R.string.value_unavailable),
                        tone = StatusTone.DISCONNECTED,
                    )
                }
            }

            NovaCard {
                Text(
                    text = stringResource(R.string.support_troubleshooting_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                faqs.forEachIndexed { index, faq ->
                    HorizontalDivider(modifier = Modifier.padding(vertical = NovaSpacing.sm))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedIndex = if (expandedIndex == index) -1 else index }
                            .padding(vertical = NovaSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(faq.questionRes),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = if (expandedIndex == index) {
                                Icons.Filled.KeyboardArrowUp
                            } else {
                                Icons.Filled.KeyboardArrowDown
                            },
                            contentDescription = null,
                        )
                    }
                    AnimatedVisibility(visible = expandedIndex == index) {
                        Text(
                            text = stringResource(faq.answerRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = NovaSpacing.sm),
                        )
                    }
                }
            }

            NovaCard {
                Text(
                    text = stringResource(R.string.support_contact_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.support_contact_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = NovaSpacing.sm),
                )
            }
        }
    }
}
