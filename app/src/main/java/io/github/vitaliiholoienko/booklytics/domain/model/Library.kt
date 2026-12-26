package io.github.vitaliiholoienko.booklytics.domain.model

import java.time.LocalDate

enum class ReadingStatus { WantToRead, Reading, Paused, Read, Dropped }

sealed interface FinishDate {
    data object Today : FinishDate
    data class On(val date: LocalDate) : FinishDate
    data object Unknown : FinishDate
}

data class LibraryEntry(
    val book: Book,
    val status: ReadingStatus,
    val currentPage: Int?,
    val rating: Int?,
    val subjects: List<String>,
    val updatedAt: Long,
    val finishedAt: Long? = null,
)

data class BookDetails(
    val book: Book,
    val description: String?,
    val subjects: List<String>,
    val averageRating: Double?,
    val ratingsCount: Int,
    val series: SeriesInfo?,
)

data class SeriesInfo(
    val key: String,
    val name: String,
    val position: String?,
)

data class SeriesBook(
    val book: Book,
    val position: String?,
)
