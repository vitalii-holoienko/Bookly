package io.github.vitaliiholoienko.booklytics.data

import io.github.vitaliiholoienko.booklytics.data.local.BookEntity
import io.github.vitaliiholoienko.booklytics.data.local.LibraryDao
import io.github.vitaliiholoienko.booklytics.data.local.LibraryEntryEntity
import io.github.vitaliiholoienko.booklytics.data.local.LibraryEntryWithBook
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.CurrentRead
import io.github.vitaliiholoienko.booklytics.domain.model.LibraryEntry
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStatus
import io.github.vitaliiholoienko.booklytics.domain.repository.LibraryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock

class RoomLibraryRepository(
    private val dao: LibraryDao,
    private val clock: Clock = Clock.systemUTC(),
) : LibraryRepository {

    override fun observeLibrary(): Flow<List<LibraryEntry>> =
        dao.observeAll().map { rows -> rows.mapNotNull { it.toDomain() } }

    override fun observeEntry(bookId: String): Flow<LibraryEntry?> =
        dao.observeByBookId(bookId).map { it?.toDomain() }

    override fun observeCurrentReads(): Flow<List<CurrentRead>> =
        dao.observeWithStatus(ReadingStatus.Reading.name).map { rows ->
            rows.mapNotNull { row -> row.toDomain()?.let { CurrentRead(it.book, it.currentPage ?: 0) } }
        }

    override suspend fun setStatus(
        book: Book,
        status: ReadingStatus,
        subjects: List<String>,
        currentPage: Int?,
        rating: Int?,
        finishedAt: Long?,
    ) {
        dao.upsert(
            book = book.toEntity(subjects),
            entry = LibraryEntryEntity(
                bookId = book.id,
                status = status.name,
                currentPage = currentPage,
                rating = rating,
                updatedAt = clock.millis(),
                finishedAt = finishedAt.takeIf { status == ReadingStatus.Read },
            ),
        )
    }

    override suspend fun remove(bookId: String) = dao.deleteEntry(bookId)
}

private fun Book.toEntity(subjects: List<String>) = BookEntity(
    id = id,
    title = title,
    authors = authors,
    coverUrl = coverUrl,
    pageCount = pageCount,
    firstPublishedYear = firstPublishedYear,
    subjects = subjects,
)

private fun LibraryEntryWithBook.toDomain(): LibraryEntry? {
    val status = ReadingStatus.entries.firstOrNull { it.name == entry.status } ?: return null
    return LibraryEntry(
        book = Book(
            id = book.id,
            title = book.title,
            authors = book.authors,
            coverUrl = book.coverUrl,
            pageCount = book.pageCount,
            firstPublishedYear = book.firstPublishedYear,
        ),
        status = status,
        currentPage = entry.currentPage,
        rating = entry.rating,
        subjects = book.subjects,
        updatedAt = entry.updatedAt,
        finishedAt = entry.finishedAt,
    )
}
