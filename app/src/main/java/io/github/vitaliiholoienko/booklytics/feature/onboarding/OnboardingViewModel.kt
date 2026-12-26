package io.github.vitaliiholoienko.booklytics.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val selected: Set<Genre> = emptySet(),
    val isSaving: Boolean = false,
) {
    val remaining: Int get() = (MIN_GENRES - selected.size).coerceAtLeast(0)
    val canContinue: Boolean get() = remaining == 0 && !isSaving

    companion object {
        const val MIN_GENRES = 3
    }
}

class OnboardingViewModel(
    private val preferences: UserPreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onGenreToggled(genre: Genre) {
        _uiState.update { state ->
            val selected = if (genre in state.selected) state.selected - genre else state.selected + genre
            state.copy(selected = selected)
        }
    }

    fun onContinue() {
        if (_uiState.value.canContinue) save(_uiState.value.selected)
    }

    fun onSkip() = save(emptySet())

    private fun save(genres: Set<Genre>) {
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch { preferences.completeOnboarding(genres) }
    }
}
