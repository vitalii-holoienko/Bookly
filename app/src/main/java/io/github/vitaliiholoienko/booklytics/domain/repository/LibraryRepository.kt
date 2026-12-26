package io.github.vitaliiholoienko.booklytics.domain.repository

import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.CurrentRead
import io.github.vitaliiholoienko.booklytics.domain.model.LibraryEntry
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStatus
import kotlinx.coroutines.flow.Flow

interface LibraryRepository {

    fun observeLibrary(): Flow<List<LibraryEntry>>

    fun observeEntry(bookId: String): Flow<LibraryEntry?>

    fun observeCurrentReads(): Flow<List<CurrentRead>>

    suspend fun setStatus(
        book: Book,
        status: ReadingStatus,
        subjects: List<String>,
        currentPage: Int? = null,
        rating: Int? = null,
        finishedAt: Long? = null,
    )

    suspend fun remove(bookId: String)
}
