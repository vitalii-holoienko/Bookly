package io.github.vitaliiholoienko.booklytics.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface SearchResults {
    data object Idle : SearchResults
    data object Loading : SearchResults
    data class Found(val books: List<Book>) : SearchResults
    data object NothingFound : SearchResults
    data object Error : SearchResults
}

data class SearchUiState(
    val query: String = "",
    val results: SearchResults = SearchResults.Idle,
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val books: BookRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val retries = MutableStateFlow(0)

    private val results = combine(
        query.map { it.trim() }.distinctUntilChanged().debounce(DEBOUNCE_MS),
        retries,
    ) { text, _ -> text }
        .flatMapLatest { text ->
            if (text.length < MIN_QUERY_LENGTH) flowOf(SearchResults.Idle) else search(text)
        }

    val uiState: StateFlow<SearchUiState> =
        combine(query, results) { text, found -> SearchUiState(text, found) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState())

    fun onQueryChange(text: String) {
        query.value = text.take(MAX_QUERY_LENGTH)
    }

    fun onClear() {
        query.value = ""
    }

    fun onRetry() {
        retries.value++
    }

    private fun search(text: String) = flow {
        emit(SearchResults.Loading)
        val found = try {
            books.search(text)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        emit(
            when {
                found == null -> SearchResults.Error
                found.isEmpty() -> SearchResults.NothingFound
                else -> SearchResults.Found(found)
            },
        )
    }

    internal companion object {
        const val DEBOUNCE_MS = 400L
        const val MIN_QUERY_LENGTH = 2
        const val MAX_QUERY_LENGTH = 100
    }
}
