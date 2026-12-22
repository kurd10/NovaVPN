package com.novavpn.features.premium

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novavpn.core.common.AppError
import com.novavpn.core.common.Outcome
import com.novavpn.domain.models.Entitlement
import com.novavpn.domain.models.EntitlementSource
import com.novavpn.domain.models.PlanTier
import com.novavpn.domain.models.SubscriptionPlan
import com.novavpn.domain.repositories.BillingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PremiumUiState(
    val entitlement: Entitlement = Entitlement(PlanTier.FREE, EntitlementSource.NONE, null, true),
    val plans: List<SubscriptionPlan> = emptyList(),
    val error: AppError? = null,
)

@HiltViewModel
class PremiumViewModel @Inject constructor(
    private val billingRepository: BillingRepository,
) : ViewModel() {

    private val error = MutableStateFlow<AppError?>(null)

    val uiState: StateFlow<PremiumUiState> = combine(
        billingRepository.entitlement,
        error,
    ) { entitlement, currentError ->
        PremiumUiState(entitlement = entitlement, plans = billingRepository.plans, error = currentError)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PremiumUiState(plans = billingRepository.plans),
    )

    fun purchase(tier: PlanTier) {
        viewModelScope.launch {
            if (billingRepository.purchase(tier) is Outcome.Failure) {
                error.value = AppError.BILLING_UNAVAILABLE
            }
        }
    }

    fun restorePurchases() {
        viewModelScope.launch {
            if (billingRepository.restorePurchases() is Outcome.Failure) {
                error.value = AppError.BILLING_UNAVAILABLE
            }
        }
    }

    fun dismissError() {
        error.value = null
    }
}
