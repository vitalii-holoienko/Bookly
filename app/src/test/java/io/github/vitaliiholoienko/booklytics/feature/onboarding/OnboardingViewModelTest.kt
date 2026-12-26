package io.github.vitaliiholoienko.booklytics.feature.onboarding

import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.testing.FakeUserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `continue is enabled only after three genres`() {
        val viewModel = OnboardingViewModel(FakeUserPreferencesRepository(onboardingCompleted = false))

        viewModel.onGenreToggled(Genre.Fantasy)
        viewModel.onGenreToggled(Genre.Mystery)
        assertEquals(1, viewModel.uiState.value.remaining)
        assertFalse(viewModel.uiState.value.canContinue)

        viewModel.onGenreToggled(Genre.Horror)
        assertTrue(viewModel.uiState.value.canContinue)
    }

    @Test
    fun `toggling twice deselects`() {
        val viewModel = OnboardingViewModel(FakeUserPreferencesRepository(onboardingCompleted = false))

        viewModel.onGenreToggled(Genre.Fantasy)
        viewModel.onGenreToggled(Genre.Fantasy)

        assertEquals(emptySet<Genre>(), viewModel.uiState.value.selected)
    }

    @Test
    fun `continue saves the selected genres`() {
        val preferences = FakeUserPreferencesRepository(onboardingCompleted = false)
        val viewModel = OnboardingViewModel(preferences)
        val picked = setOf(Genre.Fantasy, Genre.Mystery, Genre.Horror)

        picked.forEach(viewModel::onGenreToggled)
        viewModel.onContinue()

        assertTrue(preferences.current.onboardingCompleted)
        assertEquals(picked, preferences.current.favoriteGenres)
    }

    @Test
    fun `skip completes onboarding with no genres`() {
        val preferences = FakeUserPreferencesRepository(onboardingCompleted = false)

        OnboardingViewModel(preferences).onSkip()

        assertTrue(preferences.current.onboardingCompleted)
        assertEquals(emptySet<Genre>(), preferences.current.favoriteGenres)
    }
}
