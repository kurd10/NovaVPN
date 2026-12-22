package com.novavpn.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novavpn.domain.models.NotificationCategory
import com.novavpn.domain.models.NotificationPreferences
import com.novavpn.domain.repositories.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class NotificationSettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    val preferences: StateFlow<NotificationPreferences> = preferencesRepository.userPreferences
        .map { it.notifications }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NotificationPreferences(),
        )

    fun setCategory(category: NotificationCategory, enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNotificationPreference(category, enabled) }
    }
}
