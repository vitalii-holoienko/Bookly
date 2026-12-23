package io.github.vitaliiholoienko.booklytics.data

import io.github.vitaliiholoienko.booklytics.data.remote.openlibrary.OpenLibraryApi
import io.github.vitaliiholoienko.booklytics.data.remote.openlibrary.TrendingPeriod
import io.github.vitaliiholoienko.booklytics.data.remote.toBook
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.CurrentRead
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The real repository: talks to the APIs and converts DTOs into domain models.
 * The rest of the app sees only [BookRepository] and [Book].
 */
class DefaultBookRepository(
    private val openLibrary: OpenLibraryApi,
) : BookRepository {

    // TEMPORARY, in memory: the user's shelves arrive with Room in step 4.
    // Until then nobody is "currently reading", so Home shows its empty state.
    private val currentRead = MutableStateFlow<CurrentRead?>(null)

    override fun observeCurrentRead(): Flow<CurrentRead?> = currentRead.asStateFlow()

    // Not personal yet: once the library exists, the subject will come from the user's shelves.
    override suspend fun getRecommended(): List<Book> =
        openLibrary.bySubject(DEFAULT_SUBJECT).map { it.toBook() }.withCoversFirst()

    override suspend fun getPopular(): List<Book> =
        openLibrary.trending(TrendingPeriod.Monthly).map { it.toBook() }.withCoversFirst()

    override suspend fun getTrending(): List<Book> =
        openLibrary.trending(TrendingPeriod.Daily).map { it.toBook() }.withCoversFirst()

    /**
     * Open Library has many works without covers. A carousel that starts with three
     * placeholder covers looks broken, so books with real covers go first.
     * sortedBy is stable: within each group the original (ranked) order is kept.
     */
    private fun List<Book>.withCoversFirst(): List<Book> = sortedBy { it.coverUrl == null }

    private companion object {
        const val DEFAULT_SUBJECT = "fiction"
    }
}
