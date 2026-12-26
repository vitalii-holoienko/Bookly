package io.github.vitaliiholoienko.booklytics.domain.model

enum class ReadingStatus { WantToRead, Reading, Paused, Read, Dropped }

data class LibraryEntry(
    val book: Book,
    val status: ReadingStatus,
    val currentPage: Int?,
    val rating: Int?,
    val subjects: List<String>,
    val updatedAt: Long,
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
