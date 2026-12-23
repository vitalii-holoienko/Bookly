package io.github.vitaliiholoienko.booklytics.data.remote

import io.github.vitaliiholoienko.booklytics.data.remote.openlibrary.OlWorkDto
import io.github.vitaliiholoienko.booklytics.domain.model.Book

// DTO → domain. All "API weirdness" is fixed here, in one place, and covered by unit tests:
// ids with slashes, missing or "-1" covers, too many authors.

internal fun OlWorkDto.toBook(): Book = Book(
    id = "ol:" + key.substringAfterLast('/'),               // "/works/OL45804W" → "ol:OL45804W"
    title = title,
    authors = authorNames.take(3),
    // Sizes: S ≈ 45 px, M ≈ 180 px, L ≈ 500 px wide. M is enough for a 104 dp card.
    coverUrl = coverId?.takeIf { it > 0 }?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" },
    pageCount = pagesMedian,
    firstPublishedYear = firstPublishYear,
)
