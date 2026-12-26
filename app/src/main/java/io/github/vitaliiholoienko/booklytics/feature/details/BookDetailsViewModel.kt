package io.github.vitaliiholoienko.booklytics.feature.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.BookDetails
import io.github.vitaliiholoienko.booklytics.domain.model.FinishDate
import io.github.vitaliiholoienko.booklytics.domain.model.LibraryEntry
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStatus
import io.github.vitaliiholoienko.booklytics.domain.model.SeriesBook
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository
import io.github.vitaliiholoienko.booklytics.domain.repository.LibraryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime

data class BookDetailsUiState(
    val book: Book? = null,
    val details: BookDetails? = null,
    val entry: LibraryEntry? = null,
    val series: List<SeriesBook> = emptyList(),
    val similar: List<Book> = emptyList(),
    val isLoading: Boolean = true,
    val isError: Boolean = false,
) {
    val seriesPosition: Int?
        get() = series.indexOfFirst { it.book.id == book?.id }.takeIf { it >= 0 }?.plus(1)
}

class BookDetailsViewModel(
    private val bookId: String,
    private val books: BookRepository,
    private val library: LibraryRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {

    private val remote = MutableStateFlow(BookDetailsUiState(book = books.peekBook(bookId)))

    val uiState: StateFlow<BookDetailsUiState> =
        combine(remote, library.observeEntry(bookId)) { state, entry ->
            state.copy(entry = entry, book = state.book ?: entry?.book)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), remote.value)

    init {
        load()
    }

    fun onRetry() = load()

    fun onStatusSelected(
        status: ReadingStatus,
        currentPage: Int? = null,
        rating: Int? = null,
        finished: FinishDate = FinishDate.Today,
    ) {
        val book = uiState.value.book ?: return
        val subjects = uiState.value.details?.subjects ?: uiState.value.entry?.subjects.orEmpty()
        val page = currentPage?.let { page -> book.pageCount?.let { page.coerceIn(0, it) } ?: page.coerceAtLeast(0) }
        viewModelScope.launch {
            library.setStatus(
                book = book,
                status = status,
                subjects = subjects,
                currentPage = if (status == ReadingStatus.Read) book.pageCount else page,
                rating = rating?.coerceIn(1, 5),
                finishedAt = if (status == ReadingStatus.Read) finished.toEpochMillis() else null,
            )
        }
    }

    private fun FinishDate.toEpochMillis(): Long? = when (this) {
        FinishDate.Today -> clock.millis()
        is FinishDate.On -> date
            .coerceAtMost(LocalDate.now(clock))
            .atTime(LocalTime.NOON)
            .atZone(clock.zone)
            .toInstant()
            .toEpochMilli()
        FinishDate.Unknown -> null
    }

    fun onRemoveFromLibrary() {
        viewModelScope.launch { library.remove(bookId) }
    }

    private fun load() {
        remote.update { it.copy(isLoading = true, isError = false) }
        viewModelScope.launch {
            val details = attempt { books.getBookDetails(bookId) }
            if (details == null) {
                remote.update { it.copy(isLoading = false, isError = it.book == null) }
                return@launch
            }
            remote.update { it.copy(book = details.book, details = details, isLoading = false) }
            coroutineScope {
                val series = async { details.series?.let { attempt { books.getSeriesBooks(it.key) } }.orEmpty() }
                val similar = async { attempt { books.getSimilar(details) }.orEmpty() }
                val seriesBooks = series.await()
                val seriesIds = seriesBooks.map { it.book.id }.toSet()
                remote.update { state ->
                    state.copy(
                        series = seriesBooks.takeIf { it.size > 1 }.orEmpty(),
                        similar = similar.await().filterNot { it.id in seriesIds },
                    )
                }
            }
        }
    }

    private suspend fun <T> attempt(block: suspend () -> T): T? =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
}
