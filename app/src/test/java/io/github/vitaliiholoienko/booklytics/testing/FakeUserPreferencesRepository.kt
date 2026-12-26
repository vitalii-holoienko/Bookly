package io.github.vitaliiholoienko.booklytics.testing

import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.domain.model.UserPreferences
import io.github.vitaliiholoienko.booklytics.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeUserPreferencesRepository(
    favoriteGenres: Set<Genre> = emptySet(),
    onboardingCompleted: Boolean = true,
) : UserPreferencesRepository {

    private val state = MutableStateFlow(UserPreferences(onboardingCompleted, favoriteGenres))

    val current: UserPreferences get() = state.value

    override val preferences: Flow<UserPreferences> = state

    override suspend fun completeOnboarding(favoriteGenres: Set<Genre>) {
        state.value = state.value.copy(onboardingCompleted = true, favoriteGenres = favoriteGenres)
    }

    override suspend fun setFavoriteGenres(favoriteGenres: Set<Genre>) {
        state.value = state.value.copy(favoriteGenres = favoriteGenres)
    }

    override suspend fun setYearlyGoal(goal: Int) {
        state.value = state.value.copy(yearlyGoal = goal.coerceIn(UserPreferences.GOAL_RANGE))
    }
}
