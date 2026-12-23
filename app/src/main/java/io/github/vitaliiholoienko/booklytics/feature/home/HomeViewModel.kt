package io.github.vitaliiholoienko.booklytics.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: BookRepository,
) : ViewModel() {

    /** Result of the one-shot section loads. null = still loading. */
    private val sections = MutableStateFlow<SectionsResult?>(null)

    /**
     * The single source of truth for the screen.
     *
     * `combine` merges two independent streams: the live "current read" from the repository
     * and our section loads. Whenever either changes, a new HomeUiState is produced.
     *
     * `stateIn(WhileSubscribed(5_000))` keeps the upstream alive for 5 s after the UI stops
     * collecting. A screen rotation takes < 5 s, so it does NOT restart the work,
     * but leaving the screen for good does stop it — no wasted work in the background.
     */
    val uiState: StateFlow<HomeUiState> =
        combine(repository.observeCurrentRead(), sections) { currentRead, result ->
            when (result) {
                null -> HomeUiState.Loading
                SectionsResult.Failed -> HomeUiState.Error
                is SectionsResult.Loaded -> HomeUiState.Content(currentRead, result.sections)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState.Loading,
        )

    init {
        loadSections()
    }

    fun onRetry() = loadSections()

    private fun loadSections() {
        viewModelScope.launch {
            sections.value = null
            // Three requests IN PARALLEL: total time ≈ the slowest one, not the sum.
            // Each one is wrapped in `attempt`, so with real networks one failing API
            // (timeout, server error) hides ONE row instead of the whole screen.
            val results = coroutineScope {
                val picked = async { attempt { repository.getRecommended() } }
                val trending = async { attempt { repository.getTrending() } }
                val popular = async { attempt { repository.getPopular() } }
                listOf(
                    SectionType.PickedForYou to picked.await(),
                    SectionType.Trending to trending.await(),
                    SectionType.PopularThisMonth to popular.await(),
                )
            }
            sections.value = if (results.all { (_, books) -> books == null }) {
                SectionsResult.Failed // nothing worked at all → show the error screen with Retry
            } else {
                SectionsResult.Loaded(
                    results.mapNotNull { (type, books) ->
                        books?.takeIf { it.isNotEmpty() }?.let { BookSection(type, it) }
                    },
                )
            }
        }
    }

    /**
     * Runs [block] and returns null on failure.
     * CancellationException is rethrown — cancellation is how coroutines stop
     * (e.g. ViewModel cleared), and swallowing it would keep a dead coroutine running.
     */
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
