package io.github.vitaliiholoienko.booklytics.domain.repository

import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun completeOnboarding(favoriteGenres: Set<Genre>)

    suspend fun setFavoriteGenres(favoriteGenres: Set<Genre>)

    suspend fun setYearlyGoal(goal: Int)
}
