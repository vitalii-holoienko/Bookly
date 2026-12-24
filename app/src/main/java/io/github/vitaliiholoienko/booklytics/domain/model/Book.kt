package io.github.vitaliiholoienko.booklytics.domain.model

data class Book(
    val id: String,
    val title: String,
    val authors: List<String>,
    val coverUrl: String? = null,
    val pageCount: Int? = null,
    val firstPublishedYear: Int? = null,
) {
    val authorsLine: String get() = authors.joinToString()
}

data class CurrentRead(
    val book: Book,
    val currentPage: Int,
) {
    val progress: Float?
        get() = book.pageCount
            ?.takeIf { it > 0 }
            ?.let { (currentPage.toFloat() / it).coerceIn(0f, 1f) }
}
