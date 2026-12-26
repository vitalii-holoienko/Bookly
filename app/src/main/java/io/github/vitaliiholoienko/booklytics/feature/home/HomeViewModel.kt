package io.github.vitaliiholoienko.booklytics.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.domain.model.LibraryEntry
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStatus
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository
import io.github.vitaliiholoienko.booklytics.domain.repository.LibraryRepository
import io.github.vitaliiholoienko.booklytics.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: BookRepository,
    private val library: LibraryRepository,
    private val preferences: UserPreferencesRepository,
) : ViewModel() {

    private val sections = MutableStateFlow<SectionsResult?>(null)
    private val genreRow = MutableStateFlow<HomeRow.GenreTop?>(null)
    private var favoriteGenres: Set<Genre> = emptySet()
    private var pickedSubjects: List<String> = emptyList()
    private var libraryIds: Set<String> = emptySet()
    private var genreJob: Job? = null

    val uiState: StateFlow<HomeUiState> =
        combine(library.observeCurrentReads(), sections, genreRow) { currentReads, result, genre ->
            when (result) {
                null -> HomeUiState.Loading
                SectionsResult.Failed -> HomeUiState.Error
                is SectionsResult.Loaded -> HomeUiState.Content(currentReads, buildRows(result.sections, genre))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState.Loading,
        )

    init {
        viewModelScope.launch {
            favoriteGenres = preferences.preferences.first().favoriteGenres
            val entries = library.observeLibrary().first()
            libraryIds = entries.map { it.book.id }.toSet()
            pickedSubjects = recommendationSubjects(favoriteGenres, entries)
            loadSections()
            selectGenre(favoriteGenres.firstOrNull() ?: Genre.Fantasy)
        }
    }

    fun onRetry() {
        loadSections()
        genreRow.value?.let { selectGenre(it.selected) }
    }

    fun onGenreSelected(genre: Genre) {
        val current = genreRow.value
        if (current != null && current.selected == genre && !current.failed) return
        selectGenre(genre)
    }

    private fun selectGenre(genre: Genre) {
        genreJob?.cancel()
        val genres = orderedGenres()
        genreRow.value = HomeRow.GenreTop(genres, genre, books = null, failed = false)
        genreJob = viewModelScope.launch {
            val books = attempt { repository.getTopInGenre(genre) }
            genreRow.value = HomeRow.GenreTop(genres, genre, books = books, failed = books == null)
        }
    }

    private fun orderedGenres(): List<Genre> =
        Genre.entries.sortedBy { if (it in favoriteGenres) 0 else 1 }

    private fun loadSections() {
        viewModelScope.launch {
            sections.value = null
            val pickedType = if (pickedSubjects.isEmpty()) SectionType.PopularPicks else SectionType.PickedForYou
            val results = coroutineScope {
                val picked = async {
                    attempt { repository.getRecommended(pickedSubjects).filterNot { it.id in libraryIds } }
                }
                val trending = async { attempt { repository.getTrending() } }
                val mostWanted = async { attempt { repository.getMostWanted() } }
                val newThisYear = async { attempt { repository.getNewThisYear() } }
                listOf(
                    pickedType to picked.await(),
                    SectionType.Trending to trending.await(),
                    SectionType.MostWanted to mostWanted.await(),
                    SectionType.NewThisYear to newThisYear.await(),
                )
            }
            sections.value = if (results.all { (_, books) -> books == null }) {
                SectionsResult.Failed
            } else {
                SectionsResult.Loaded(
                    results.mapNotNull { (type, books) ->
                        books?.takeIf { it.isNotEmpty() }?.let { BookSection(type, it) }
                    },
                )
            }
        }
    }

    private fun buildRows(sections: List<BookSection>, genre: HomeRow.GenreTop?): List<HomeRow> {
        val top = sections.filter { it.type in TOP_SECTIONS }.map { HomeRow.Books(it) }
        val bottom = sections.filterNot { it.type in TOP_SECTIONS }.map { HomeRow.Books(it) }
        return top + listOfNotNull(genre) + bottom
    }

    internal companion object Recommendations {
        private val TOP_SECTIONS = setOf(SectionType.PickedForYou, SectionType.PopularPicks, SectionType.Trending)
        private val POSITIVE_STATUSES = setOf(ReadingStatus.Reading, ReadingStatus.Read, ReadingStatus.Paused)
        private const val MAX_SUBJECTS = 4
        private const val SHELF_SUBJECTS = 2

        fun recommendationSubjects(favoriteGenres: Set<Genre>, entries: List<LibraryEntry>): List<String> {
            val fromShelves = entries
                .filter { it.status in POSITIVE_STATUSES && (it.rating ?: 5) >= 4 }
                .flatMap { entry -> entry.subjects.take(3) }
                .groupingBy { it.lowercase() }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(SHELF_SUBJECTS)
                .map { it.key }
            return (fromShelves + favoriteGenres.map { it.subject }).distinct().take(MAX_SUBJECTS)
        }
    }

    private suspend fun attempt(block: suspend () -> List<Book>): List<Book>? =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

    private sealed interface SectionsResult {
        data class Loaded(val sections: List<BookSection>) : SectionsResult
        data object Failed : SectionsResult
    }
}
