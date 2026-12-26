package io.github.vitaliiholoienko.booklytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vitaliiholoienko.booklytics.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

enum class AppUiState { Loading, Onboarding, Ready }

class AppViewModel(
    preferences: UserPreferencesRepository,
) : ViewModel() {

    val uiState: StateFlow<AppUiState> = preferences.preferences
        .map { if (it.onboardingCompleted) AppUiState.Ready else AppUiState.Onboarding }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppUiState.Loading)
}
