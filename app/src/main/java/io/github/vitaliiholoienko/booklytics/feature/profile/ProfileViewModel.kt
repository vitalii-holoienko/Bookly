package io.github.vitaliiholoienko.booklytics.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStats
import io.github.vitaliiholoienko.booklytics.domain.model.UserPreferences
import io.github.vitaliiholoienko.booklytics.domain.repository.LibraryRepository
import io.github.vitaliiholoienko.booklytics.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate

data class ProfileUiState(
    val isLoading: Boolean = true,
    val stats: ReadingStats? = null,
    val yearlyGoal: Int = UserPreferences.DEFAULT_YEARLY_GOAL,
    val favoriteGenres: Set<Genre> = emptySet(),
) {
    val goalProgress: Float
        get() = stats?.let { (it.readThisYear.toFloat() / yearlyGoal).coerceIn(0f, 1f) } ?: 0f
}

class ProfileViewModel(
    library: LibraryRepository,
    private val preferences: UserPreferencesRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> =
        combine(library.observeLibrary(), preferences.preferences) { entries, prefs ->
            ProfileUiState(
                isLoading = false,
                stats = ReadingStats.from(entries, LocalDate.now(clock).year, clock.zone),
                yearlyGoal = prefs.yearlyGoal,
                favoriteGenres = prefs.favoriteGenres,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun onGoalChange(goal: Int) {
        viewModelScope.launch { preferences.setYearlyGoal(goal.coerceIn(UserPreferences.GOAL_RANGE)) }
    }

    fun onGenresChange(genres: Set<Genre>) {
        viewModelScope.launch { preferences.setFavoriteGenres(genres) }
    }
}
