package io.github.vitaliiholoienko.booklytics.feature.details

import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.BookDetails
import io.github.vitaliiholoienko.booklytics.domain.model.FinishDate
import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.domain.model.LibraryEntry
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStatus
import io.github.vitaliiholoienko.booklytics.domain.model.SeriesBook
import io.github.vitaliiholoienko.booklytics.domain.model.SeriesInfo
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository
import io.github.vitaliiholoienko.booklytics.testing.FakeLibraryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class BookDetailsViewModelTest {

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private val now = Instant.parse("2026-12-26T10:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)

    private val hound = Book("ol:hound", "The Hound", listOf("Doyle"), pageCount = 256)
    private val study = Book("ol:study", "A Study in Scarlet", listOf("Doyle"))
    private val moonstone = Book("ol:moon", "The Moonstone", listOf("Collins"))

    @Test
    fun `loads details, series and similar without duplicates`() = runTest {
        val viewModel = BookDetailsViewModel("ol:hound", TestBooks(), FakeLibraryRepository())

        val state = viewModel.uiState.first { it.similar.isNotEmpty() }

        assertEquals("The Hound", state.book?.title)
        assertEquals(listOf("ol:study", "ol:hound"), state.series.map { it.book.id })
        assertEquals(2, state.seriesPosition)
        assertEquals(listOf("ol:moon"), state.similar.map { it.id })
    }

    @Test
    fun `feed book is shown immediately while details load`() {
        val viewModel = BookDetailsViewModel("ol:hound", TestBooks(peek = hound, fail = true), FakeLibraryRepository())

        assertEquals("The Hound", viewModel.uiState.value.book?.title)
        assertFalse(viewModel.uiState.value.isError)
    }

    @Test
    fun `nothing to show becomes an error`() = runTest {
        val viewModel = BookDetailsViewModel("ol:hound", TestBooks(fail = true), FakeLibraryRepository())

        assertTrue(viewModel.uiState.first { !it.isLoading }.isError)
    }

    @Test
    fun `reading status saves a clamped page with subjects`() = runTest {
        val library = FakeLibraryRepository()
        val viewModel = BookDetailsViewModel("ol:hound", TestBooks(), library)
        viewModel.uiState.first { it.details != null }

        viewModel.onStatusSelected(ReadingStatus.Reading, currentPage = 999)

        val entry = library.current.single()
        assertEquals(ReadingStatus.Reading, entry.status)
        assertEquals(256, entry.currentPage)
        assertEquals(listOf("Detective"), entry.subjects)
        assertEquals(ReadingStatus.Reading, viewModel.uiState.first { it.entry != null }.entry?.status)
    }

    @Test
    fun `finishing a book sets the last page and keeps the rating`() = runTest {
        val library = FakeLibraryRepository()
        val viewModel = BookDetailsViewModel("ol:hound", TestBooks(), library)
        viewModel.uiState.first { it.details != null }

        viewModel.onStatusSelected(ReadingStatus.Read, rating = 5)

        val entry = library.current.single()
        assertEquals(256, entry.currentPage)
        assertEquals(5, entry.rating)
    }

    @Test
    fun `finishing today stores the current time`() = runTest {
        val library = FakeLibraryRepository()
        val viewModel = BookDetailsViewModel("ol:hound", TestBooks(), library, clock)
        viewModel.uiState.first { it.details != null }

        viewModel.onStatusSelected(ReadingStatus.Read, rating = 4, finished = FinishDate.Today)

        assertEquals(now.toEpochMilli(), library.current.single().finishedAt)
    }

    @Test
    fun `a past finish date is kept and a future one is clamped to today`() = runTest {
        val library = FakeLibraryRepository()
        val viewModel = BookDetailsViewModel("ol:hound", TestBooks(), library, clock)
        viewModel.uiState.first { it.details != null }

        viewModel.onStatusSelected(ReadingStatus.Read, finished = FinishDate.On(LocalDate.of(2024, 3, 12)))
        assertEquals(LocalDate.of(2024, 3, 12), library.current.single().finishedDate())

        viewModel.onStatusSelected(ReadingStatus.Read, finished = FinishDate.On(LocalDate.of(2030, 1, 1)))
        assertEquals(LocalDate.of(2026, 12, 26), library.current.single().finishedDate())
    }

    @Test
    fun `unknown finish date and other statuses store no date`() = runTest {
        val library = FakeLibraryRepository()
        val viewModel = BookDetailsViewModel("ol:hound", TestBooks(), library, clock)
        viewModel.uiState.first { it.details != null }

        viewModel.onStatusSelected(ReadingStatus.Read, finished = FinishDate.Unknown)
        assertNull(library.current.single().finishedAt)

        viewModel.onStatusSelected(ReadingStatus.Read, finished = FinishDate.Today)
        viewModel.onStatusSelected(ReadingStatus.Reading, currentPage = 10)
        assertNull(library.current.single().finishedAt)
    }

    private fun LibraryEntry.finishedDate(): LocalDate? =
        finishedAt?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }

    @Test
    fun `remove deletes the entry`() = runTest {
        val library = FakeLibraryRepository()
        val viewModel = BookDetailsViewModel("ol:hound", TestBooks(), library)
        viewModel.uiState.first { it.details != null }
        viewModel.onStatusSelected(ReadingStatus.WantToRead)

        viewModel.onRemoveFromLibrary()

        assertTrue(library.current.isEmpty())
    }

    private inner class TestBooks(
        private val peek: Book? = null,
        private val fail: Boolean = false,
    ) : BookRepository {
        override suspend fun getRecommended(subjects: List<String>): List<Book> = emptyList()
        override suspend fun getTrending(): List<Book> = emptyList()
        override suspend fun getTopInGenre(genre: Genre): List<Book> = emptyList()
        override suspend fun getMostWanted(): List<Book> = emptyList()
        override suspend fun getNewThisYear(): List<Book> = emptyList()
        override fun peekBook(bookId: String): Book? = peek
        override suspend fun getBookDetails(bookId: String): BookDetails =
            if (fail) {
                error("offline")
            } else {
                BookDetails(hound, "Desc", listOf("Detective"), 4.0, 10, SeriesInfo("sh", "Sherlock Holmes", "2"))
            }
        override suspend fun getSeriesBooks(seriesKey: String): List<SeriesBook> =
            listOf(SeriesBook(study, "1"), SeriesBook(hound, "2"))
        override suspend fun getSimilar(details: BookDetails): List<Book> = listOf(study, moonstone)
        override suspend fun search(query: String): List<Book> = emptyList()
        override suspend fun findByIsbn(isbn: String): Book? = null
    }
}
