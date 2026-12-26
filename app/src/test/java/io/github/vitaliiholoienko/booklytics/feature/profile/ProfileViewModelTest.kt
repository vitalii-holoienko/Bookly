package io.github.vitaliiholoienko.booklytics.feature.profile

import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.domain.model.LibraryEntry
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStats
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStatus
import io.github.vitaliiholoienko.booklytics.testing.FakeLibraryRepository
import io.github.vitaliiholoienko.booklytics.testing.FakeUserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private val now = Instant.parse("2026-12-24T10:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)

    private fun read(id: String) = LibraryEntry(
        book = Book(id = id, title = id, authors = emptyList(), pageCount = 100),
        status = ReadingStatus.Read,
        currentPage = null,
        rating = null,
        subjects = emptyList(),
        updatedAt = now.toEpochMilli(),
        finishedAt = now.toEpochMilli(),
    )

    private fun viewModel(
        library: FakeLibraryRepository = FakeLibraryRepository(),
        preferences: FakeUserPreferencesRepository = FakeUserPreferencesRepository(),
    ) = ProfileViewModel(library, preferences, clock)

    @Test
    fun `state combines library stats with the goal`() = runTest {
        val vm = viewModel(library = FakeLibraryRepository(listOf(read("a"), read("b"), read("c"))))
        val state = vm.uiState.first { !it.isLoading }
        assertEquals(2026, state.stats?.year)
        assertEquals(3, state.stats?.readThisYear)
        assertEquals(24, state.yearlyGoal)
        assertEquals(3f / 24f, state.goalProgress, 0.0001f)
    }

    @Test
    fun `goal progress is capped at one`() {
        val state = ProfileUiState(
            isLoading = false,
            stats = ReadingStats(2026, 5, 0, 0, 0, 5, null, emptyList()),
            yearlyGoal = 1,
        )
        assertEquals(1f, state.goalProgress, 0f)
    }

    @Test
    fun `changing the goal is clamped to the allowed range`() = runTest {
        val preferences = FakeUserPreferencesRepository()
        val vm = viewModel(preferences = preferences)
        vm.onGoalChange(0)
        assertEquals(1, preferences.preferences.first().yearlyGoal)
        vm.onGoalChange(1000)
        assertEquals(365, preferences.preferences.first().yearlyGoal)
    }

    @Test
    fun `editing genres saves them`() = runTest {
        val preferences = FakeUserPreferencesRepository(favoriteGenres = setOf(Genre.Fantasy))
        val vm = viewModel(preferences = preferences)
        vm.onGenresChange(setOf(Genre.Horror, Genre.Mystery))
        val saved = preferences.preferences.first().favoriteGenres
        assertEquals(setOf(Genre.Horror, Genre.Mystery), saved)
        assertFalse(Genre.Fantasy in saved)
    }
}
