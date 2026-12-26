package io.github.vitaliiholoienko.booklytics.testing

import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.CurrentRead
import io.github.vitaliiholoienko.booklytics.domain.model.LibraryEntry
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStatus
import io.github.vitaliiholoienko.booklytics.domain.repository.LibraryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeLibraryRepository(
    initial: List<LibraryEntry> = emptyList(),
) : LibraryRepository {

    private val entries = MutableStateFlow(initial)
    private var clock = 0L

    val current: List<LibraryEntry> get() = entries.value

    override fun observeLibrary(): Flow<List<LibraryEntry>> =
        entries.map { list -> list.sortedByDescending { it.updatedAt } }

    override fun observeEntry(bookId: String): Flow<LibraryEntry?> =
        entries.map { list -> list.firstOrNull { it.book.id == bookId } }

    override fun observeCurrentReads(): Flow<List<CurrentRead>> =
        entries.map { list ->
            list.filter { it.status == ReadingStatus.Reading }
                .sortedByDescending { it.updatedAt }
                .map { CurrentRead(it.book, it.currentPage ?: 0) }
        }

    override suspend fun setStatus(
        book: Book,
        status: ReadingStatus,
        subjects: List<String>,
        currentPage: Int?,
        rating: Int?,
        finishedAt: Long?,
    ) {
        val entry = LibraryEntry(
            book, status, currentPage, rating, subjects,
            updatedAt = ++clock,
            finishedAt = finishedAt.takeIf { status == ReadingStatus.Read },
        )
        entries.update { list -> list.filterNot { it.book.id == book.id } + entry }
    }

    override suspend fun remove(bookId: String) {
        entries.update { list -> list.filterNot { it.book.id == bookId } }
    }
}
