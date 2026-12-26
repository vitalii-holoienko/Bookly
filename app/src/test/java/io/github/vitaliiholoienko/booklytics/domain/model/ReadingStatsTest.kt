package io.github.vitaliiholoienko.booklytics.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class ReadingStatsTest {

    private val zone = ZoneOffset.UTC

    private fun millis(year: Int, month: Int = 6, day: Int = 1) =
        LocalDate.of(year, month, day).atStartOfDay(zone).toInstant().toEpochMilli()

    private fun entry(
        id: String,
        status: ReadingStatus,
        finishedAt: Long? = millis(2026),
        pages: Int? = 300,
        currentPage: Int? = null,
        rating: Int? = null,
        subjects: List<String> = emptyList(),
    ) = LibraryEntry(
        book = Book(id = id, title = id, authors = emptyList(), pageCount = pages),
        status = status,
        currentPage = currentPage,
        rating = rating,
        subjects = subjects,
        updatedAt = millis(2026, 12, 20),
        finishedAt = finishedAt.takeIf { status == ReadingStatus.Read },
    )

    @Test
    fun `empty library gives zeros and no rating`() {
        val stats = ReadingStats.from(emptyList(), 2026, zone)
        assertEquals(0, stats.readThisYear)
        assertEquals(0, stats.pagesThisYear)
        assertEquals(0, stats.totalBooks)
        assertNull(stats.averageRating)
    }

    @Test
    fun `only books finished this year count toward the goal`() {
        val stats = ReadingStats.from(
            listOf(
                entry("a", ReadingStatus.Read),
                entry("b", ReadingStatus.Read, finishedAt = millis(2025, 12, 31)),
                entry("c", ReadingStatus.Read, finishedAt = millis(2026, 1, 1)),
                entry("d", ReadingStatus.Reading),
            ),
            2026,
            zone,
        )
        assertEquals(2, stats.readThisYear)
        assertEquals(1, stats.readingNow)
        assertEquals(4, stats.totalBooks)
    }

    @Test
    fun `a book read years ago and added today does not count this year`() {
        val stats = ReadingStats.from(
            listOf(
                entry("old", ReadingStatus.Read, finishedAt = millis(2024, 3, 12)),
                entry("forgotten", ReadingStatus.Read, finishedAt = null),
            ),
            2026,
            zone,
        )
        assertEquals(0, stats.readThisYear)
        assertEquals(0, stats.pagesThisYear)
        assertEquals(2, stats.totalBooks)
    }

    @Test
    fun `pages add finished books and current progress`() {
        val stats = ReadingStats.from(
            listOf(
                entry("a", ReadingStatus.Read, pages = 200),
                entry("b", ReadingStatus.Read, pages = null, currentPage = 150),
                entry("c", ReadingStatus.Reading, currentPage = 40),
                entry("d", ReadingStatus.Paused, currentPage = 10),
                entry("e", ReadingStatus.WantToRead),
            ),
            2026,
            zone,
        )
        assertEquals(200 + 150 + 40 + 10, stats.pagesThisYear)
        assertEquals(1, stats.wantToRead)
    }

    @Test
    fun `average rating ignores unrated books`() {
        val stats = ReadingStats.from(
            listOf(
                entry("a", ReadingStatus.Read, rating = 5),
                entry("b", ReadingStatus.Read, rating = 3),
                entry("c", ReadingStatus.Read),
            ),
            2026,
            zone,
        )
        assertEquals(4.0, stats.averageRating!!, 0.001)
    }

    @Test
    fun `top subjects skip dropped books`() {
        val stats = ReadingStats.from(
            listOf(
                entry("a", ReadingStatus.Read, subjects = listOf("Fantasy", "Magic")),
                entry("b", ReadingStatus.Reading, subjects = listOf("Fantasy")),
                entry("c", ReadingStatus.Dropped, subjects = listOf("Horror", "Horror")),
            ),
            2026,
            zone,
        )
        assertEquals(listOf("Fantasy", "Magic"), stats.topSubjects)
    }
}
