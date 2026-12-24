package io.github.vitaliiholoienko.booklytics.data.remote

import io.github.vitaliiholoienko.booklytics.data.remote.openlibrary.OlRatingsResponse
import io.github.vitaliiholoienko.booklytics.data.remote.openlibrary.OlWorkDto
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.BookDetails
import io.github.vitaliiholoienko.booklytics.domain.model.SeriesBook
import io.github.vitaliiholoienko.booklytics.domain.model.SeriesInfo
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

internal const val OPEN_LIBRARY_ID_PREFIX = "ol:"

internal fun OlWorkDto.toBook(coverSize: CoverSize = CoverSize.Medium): Book = Book(
    id = OPEN_LIBRARY_ID_PREFIX + key.substringAfterLast('/'),
    title = title,
    authors = authorNames.take(3),
    coverUrl = coverId?.takeIf { it > 0 }?.let { "https://covers.openlibrary.org/b/id/$it-${coverSize.suffix}.jpg" },
    pageCount = pagesMedian,
    firstPublishedYear = firstPublishYear,
)

internal enum class CoverSize(val suffix: String) { Medium("M"), Large("L") }

internal fun OlWorkDto.toDetails(ratings: OlRatingsResponse?): BookDetails = BookDetails(
    book = toBook(CoverSize.Large),
    description = description.toPlainText(),
    subjects = subjects.cleanSubjects(),
    averageRating = ratings?.summary?.average,
    ratingsCount = ratings?.summary?.count ?: 0,
    series = seriesKeys.firstOrNull()?.let { seriesKey ->
        SeriesInfo(
            key = seriesKey,
            name = seriesNames.firstOrNull() ?: title,
            position = seriesPositions.firstOrNull(),
        )
    },
)

internal fun OlWorkDto.toSeriesBook(seriesKey: String): SeriesBook {
    val index = seriesKeys.indexOf(seriesKey)
    return SeriesBook(
        book = toBook(),
        position = seriesPositions.getOrNull(index.coerceAtLeast(0)),
    )
}

internal fun List<SeriesBook>.sortedBySeriesPosition(): List<SeriesBook> =
    sortedWith(compareBy(nullsLast<Double>()) { it.position?.toDoubleOrNull() })

internal fun JsonElement?.toPlainText(): String? {
    val raw = when (this) {
        is JsonPrimitive -> contentOrNull
        is JsonObject -> (this["value"] as? JsonPrimitive)?.contentOrNull
        is JsonArray -> (firstOrNull() as? JsonPrimitive)?.contentOrNull
        else -> null
    } ?: return null
    return raw
        .substringBefore("\n----------")
        .replace(Regex("\\[([^\\]]+)]\\([^)]*\\)"), "$1")
        .replace(Regex("\\r\\n?"), "\n")
        .trim()
        .takeIf { it.isNotEmpty() }
}

private val NOISE_SUBJECTS = setOf(
    "fiction", "general", "accessible book", "protected daisy", "in library", "lending library",
    "large type books", "open library staff picks", "overdrive", "translations into english",
    "english literature", "american literature", "literature", "novel", "novels", "long now manual for civilization",
)

internal fun List<String>.cleanSubjects(limit: Int = 8): List<String> =
    asSequence()
        .map { it.trim() }
        .filter { it.length in 3..40 }
        .filterNot { ':' in it || it.lowercase() in NOISE_SUBJECTS }
        .filterNot { it.lowercase().startsWith("fiction, ") && it.count { c -> c == ',' } > 1 }
        .map { subject -> subject.replaceFirstChar { it.titlecase() } }
        .distinctBy { it.lowercase() }
        .take(limit)
        .toList()
