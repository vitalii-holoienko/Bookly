package io.github.vitaliiholoienko.booklytics.data

import io.github.vitaliiholoienko.booklytics.data.remote.OPEN_LIBRARY_ID_PREFIX
import io.github.vitaliiholoienko.booklytics.data.remote.openlibrary.OlWorkDto
import io.github.vitaliiholoienko.booklytics.data.remote.openlibrary.OpenLibraryApi
import io.github.vitaliiholoienko.booklytics.data.remote.openlibrary.SearchSort
import io.github.vitaliiholoienko.booklytics.data.remote.openlibrary.TrendingPeriod
import io.github.vitaliiholoienko.booklytics.data.remote.sortedBySeriesPosition
import io.github.vitaliiholoienko.booklytics.data.remote.toBook
import io.github.vitaliiholoienko.booklytics.data.remote.toDetails
import io.github.vitaliiholoienko.booklytics.data.remote.toSeriesBook
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.BookDetails
import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.domain.model.SeriesBook
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.time.Clock
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap

class DefaultBookRepository(
    private val openLibrary: OpenLibraryApi,
    private val clock: Clock = Clock.systemDefaultZone(),
) : BookRepository {

    private val seenBooks = ConcurrentHashMap<String, Book>()

    override suspend fun getRecommended(subjects: List<String>): List<Book> {
        if (subjects.isEmpty()) {
            return openLibrary.search(SearchSort.Rating, subject = FALLBACK_SUBJECT).toBooks()
        }
        val perSubject = coroutineScope {
            subjects.map { subject ->
                async { openLibrary.search(SearchSort.Rating, subject = subject, limit = PER_SUBJECT_LIMIT) }
            }.awaitAll()
        }
        return perSubject.interleave().toBooks().take(ROW_SIZE)
    }

    override suspend fun getTrending(): List<Book> =
        openLibrary.trending(TrendingPeriod.Daily).toBooks()

    override suspend fun getTopInGenre(genre: Genre): List<Book> =
        openLibrary.search(SearchSort.ReadingLog, subject = genre.subject).toBooks()

    override suspend fun getMostWanted(): List<Book> =
        openLibrary.search(SearchSort.WantToRead, subject = FALLBACK_SUBJECT).toBooks()

    override suspend fun getNewThisYear(): List<Book> {
        val year = LocalDate.now(clock).year
        val thisYear = newReleases(year)
        return if (thisYear.size >= MIN_NEW_RELEASES) thisYear else newReleases(year - 1)
    }

    override fun peekBook(bookId: String): Book? = seenBooks[bookId]

    override suspend fun getBookDetails(bookId: String): BookDetails {
        val workId = bookId.removePrefix(OPEN_LIBRARY_ID_PREFIX)
        return coroutineScope {
            val work = async { openLibrary.workDetails(workId) }
            val ratings = async { optional { openLibrary.ratings(workId) } }
            val dto = work.await() ?: throw NoSuchElementException("Work $workId not found")
            dto.toDetails(ratings.await()).also { seenBooks[it.book.id] = it.book }
        }
    }

    override suspend fun getSeriesBooks(seriesKey: String): List<SeriesBook> =
        openLibrary.series(seriesKey)
            .map { it.toSeriesBook(seriesKey) }
            .distinctBy { it.book.id }
            .sortedBySeriesPosition()
            .also { books -> books.forEach { seenBooks[it.book.id] = it.book } }

    override suspend fun getSimilar(details: BookDetails): List<Book> {
        val subject = details.subjects.firstOrNull() ?: return emptyList()
        return openLibrary.search(SearchSort.ReadingLog, subject = subject, limit = 30)
            .toBooks()
            .filter { it.id != details.book.id && !it.title.equals(details.book.title, ignoreCase = true) }
            .take(ROW_SIZE)
    }

    override suspend fun search(query: String): List<Book> =
        openLibrary.searchText(query).map { it.toBook() }.distinctBy { it.id }.onEach { seenBooks.putIfAbsent(it.id, it) }

    override suspend fun findByIsbn(isbn: String): Book? =
        openLibrary.searchText("isbn:$isbn", limit = 1).firstOrNull()?.toBook()?.also { seenBooks[it.id] = it }

    private suspend fun newReleases(year: Int): List<Book> =
        openLibrary.search(SearchSort.ReadingLog, query = "first_publish_year:$year", limit = 40)
            .toBooks()
            .filter { it.coverUrl != null }
            .take(ROW_SIZE)

    private fun List<OlWorkDto>.toBooks(): List<Book> =
        map { it.toBook() }
            .distinctBy { it.id }
            .sortedBy { it.coverUrl == null }
            .onEach { seenBooks.putIfAbsent(it.id, it) }

    private suspend fun <T> optional(block: suspend () -> T): T? =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

    private companion object {
        const val FALLBACK_SUBJECT = "fiction"
        const val PER_SUBJECT_LIMIT = 10
        const val ROW_SIZE = 20
        const val MIN_NEW_RELEASES = 6
    }
}

internal fun <T> List<List<T>>.interleave(): List<T> {
    val result = ArrayList<T>(sumOf { it.size })
    val longest = maxOfOrNull { it.size } ?: 0
    for (index in 0 until longest) {
        for (list in this) {
            if (index < list.size) result += list[index]
        }
    }
    return result
}
