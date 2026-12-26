package io.github.vitaliiholoienko.booklytics.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.domain.model.UserPreferences
import io.github.vitaliiholoienko.booklytics.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class DataStoreUserPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
) : UserPreferencesRepository {

    override val preferences: Flow<UserPreferences> = dataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs ->
            UserPreferences(
                onboardingCompleted = prefs[ONBOARDING_COMPLETED] ?: false,
                favoriteGenres = prefs[FAVORITE_GENRES].orEmpty()
                    .mapNotNull { name -> Genre.entries.firstOrNull { it.name == name } }
                    .toSet(),
                yearlyGoal = prefs[YEARLY_GOAL] ?: UserPreferences.DEFAULT_YEARLY_GOAL,
            )
        }

    override suspend fun completeOnboarding(favoriteGenres: Set<Genre>) {
        dataStore.edit { prefs ->
            prefs[ONBOARDING_COMPLETED] = true
            prefs[FAVORITE_GENRES] = favoriteGenres.map { it.name }.toSet()
        }
    }

    override suspend fun setFavoriteGenres(favoriteGenres: Set<Genre>) {
        dataStore.edit { prefs -> prefs[FAVORITE_GENRES] = favoriteGenres.map { it.name }.toSet() }
    }

    override suspend fun setYearlyGoal(goal: Int) {
        dataStore.edit { prefs -> prefs[YEARLY_GOAL] = goal.coerceIn(UserPreferences.GOAL_RANGE) }
    }

    private companion object {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val FAVORITE_GENRES = stringSetPreferencesKey("favorite_genres")
        val YEARLY_GOAL = intPreferencesKey("yearly_goal")
    }
}
