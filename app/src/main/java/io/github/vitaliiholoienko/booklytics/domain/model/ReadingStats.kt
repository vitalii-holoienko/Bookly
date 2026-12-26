package io.github.vitaliiholoienko.booklytics.domain.model

import java.time.Instant
import java.time.ZoneId

data class ReadingStats(
    val year: Int,
    val readThisYear: Int,
    val pagesThisYear: Int,
    val readingNow: Int,
    val wantToRead: Int,
    val totalBooks: Int,
    val averageRating: Double?,
    val topSubjects: List<String>,
) {
    companion object {
        fun from(entries: List<LibraryEntry>, year: Int, zone: ZoneId): ReadingStats {
            val finishedThisYear = entries.filter { entry ->
                val finishedAt = entry.finishedAt
                entry.status == ReadingStatus.Read &&
                    finishedAt != null &&
                    Instant.ofEpochMilli(finishedAt).atZone(zone).year == year
            }
            val pagesFromReading = entries
                .filter { it.status == ReadingStatus.Reading || it.status == ReadingStatus.Paused }
                .sumOf { it.currentPage ?: 0 }
            return ReadingStats(
                year = year,
                readThisYear = finishedThisYear.size,
                pagesThisYear = finishedThisYear.sumOf { it.book.pageCount ?: it.currentPage ?: 0 } + pagesFromReading,
                readingNow = entries.count { it.status == ReadingStatus.Reading },
                wantToRead = entries.count { it.status == ReadingStatus.WantToRead },
                totalBooks = entries.size,
                averageRating = entries.mapNotNull { it.rating }.takeIf { it.isNotEmpty() }?.average(),
                topSubjects = entries
                    .filter { it.status != ReadingStatus.Dropped }
                    .flatMap { it.subjects.take(3) }
                    .groupingBy { it }
                    .eachCount()
                    .entries
                    .sortedByDescending { it.value }
                    .take(3)
                    .map { it.key },
            )
        }
    }
}
