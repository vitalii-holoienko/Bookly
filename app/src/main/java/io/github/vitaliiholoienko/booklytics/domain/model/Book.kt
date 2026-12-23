package io.github.vitaliiholoienko.booklytics.domain.model

/**
 * A book as the app understands it — not as any API returns it.
 *
 * Open Library, Hardcover and NYT each have their own JSON shape. In step 3 every
 * API gets its own DTO class plus a mapper to this model, so screens never depend
 * on a specific API and we can switch providers without touching the UI.
 */
data class Book(
    val id: String,
    val title: String,
    val authors: List<String>,
    val coverUrl: String? = null,
    val pageCount: Int? = null,
    val firstPublishedYear: Int? = null,
) {
    /** "Arthur Conan Doyle" or "Author A, Author B"; empty list → empty string. */
    val authorsLine: String get() = authors.joinToString()
}

/** The book the user is reading right now and where they stopped. */
data class CurrentRead(
    val book: Book,
    val currentPage: Int,
) {
    /** 0f..1f, or null when the page count is unknown (then we hide the progress bar). */
    val progress: Float?
        get() = book.pageCount
            ?.takeIf { it > 0 }
            ?.let { (currentPage.toFloat() / it).coerceIn(0f, 1f) }
}
