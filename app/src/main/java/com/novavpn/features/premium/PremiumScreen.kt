package com.novavpn.features.premium

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
import com.novavpn.core.ui.appErrorMessage
import com.novavpn.domain.models.PlanTier
import com.novavpn.domain.models.SubscriptionPlan

@Composable
fun PremiumScreen(
    viewModel: PremiumViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PremiumContent(
        state = uiState,
        onPurchase = viewModel::purchase,
        onRestore = viewModel::restorePurchases,
        onDismissError = viewModel::dismissError,
    )
}

@Composable
fun PremiumContent(
    state: PremiumUiState,
    onPurchase: (PlanTier) -> Unit,
    onRestore: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        NovaTopAppBar(title = stringResource(R.string.premium_title))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = NovaSpacing.lg)
                .padding(bottom = NovaSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(NovaSpacing.lg),
        ) {
            InfoBanner(
                title = stringResource(R.string.premium_billing_title),
                message = stringResource(R.string.premium_billing_message),
                tone = BannerTone.INFO,
            )

            if (state.error != null) {
                InfoBanner(
                    title = stringResource(R.string.premium_purchase_error_title),
                    message = appErrorMessage(state.error),
                    tone = BannerTone.ERROR,
                    action = {
                        androidx.compose.material3.TextButton(onClick = onDismissError) {
                            Text(stringResource(R.string.action_dismiss))
                        }
                    },
                )
            }

            CurrentPlanCard(state)

            Text(
                text = stringResource(R.string.premium_plans_title),
                style = MaterialTheme.typography.titleMedium,
            )

            state.plans.forEach { plan ->
                PlanCard(
                    plan = plan,
                    isCurrent = plan.tier == state.entitlement.tier,
                    onPurchase = { onPurchase(plan.tier) },
                )
            }

            OutlinedButton(
                onClick = onRestore,
                enabled = state.plans.any { it.isPurchasable },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.premium_restore))
            }

            InfoBanner(
                title = stringResource(R.string.premium_billing_info_title),
                message = stringResource(R.string.premium_billing_info_message),
                tone = BannerTone.INFO,
            )
        }
    }
}

@Composable
private fun CurrentPlanCard(state: PremiumUiState) {
    NovaCard {
        Text(
            text = stringResource(R.string.premium_current_plan),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(NovaSpacing.xs))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = planName(state.entitlement.tier),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
        }
        if (state.entitlement.tier == PlanTier.FREE) {
            Text(
                text = stringResource(R.string.premium_free_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PlanCard(
    plan: SubscriptionPlan,
    isCurrent: Boolean,
    onPurchase: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(modifier = Modifier.padding(NovaSpacing.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = planName(plan.tier),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                if (isCurrent) {
                    StatusPill(
                        label = stringResource(R.string.premium_current_badge),
                        tone = StatusTone.CONNECTED,
                    )
                }
            }
            planPeriod(plan.tier)?.let { period ->
                Text(
                    text = period,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(NovaSpacing.sm))
            Text(
                // Prices are an open product decision (plan §11): never invented.
                text = stringResource(R.string.premium_price_pending),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = if (plan.tier == PlanTier.FREE) {
                    stringResource(R.string.premium_free_benefit)
                } else {
                    stringResource(R.string.premium_benefits_pending)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(NovaSpacing.md))
            OutlinedButton(
                onClick = onPurchase,
                enabled = plan.isPurchasable && !isCurrent,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    if (plan.isPurchasable) {
                        stringResource(R.string.premium_choose_plan)
                    } else {
                        stringResource(R.string.premium_purchase_unavailable)
                    },
                )
            }
        }
    }
}

@Composable
private fun planName(tier: PlanTier): String = stringResource(
    when (tier) {
        PlanTier.FREE -> R.string.plan_free
        PlanTier.WEEKLY -> R.string.plan_weekly
        PlanTier.MONTHLY -> R.string.plan_monthly
        PlanTier.YEARLY -> R.string.plan_yearly
    },
)

@Composable
private fun planPeriod(tier: PlanTier): String? = when (tier) {
    PlanTier.FREE -> null
    PlanTier.WEEKLY -> stringResource(R.string.plan_period_week)
    PlanTier.MONTHLY -> stringResource(R.string.plan_period_month)
    PlanTier.YEARLY -> stringResource(R.string.plan_period_year)
}
