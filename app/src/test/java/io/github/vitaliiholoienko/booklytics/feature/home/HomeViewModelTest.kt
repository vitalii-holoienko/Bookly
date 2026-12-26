package io.github.vitaliiholoienko.booklytics.feature.home

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.BookDetails
import io.github.vitaliiholoienko.booklytics.domain.model.CurrentRead
import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.domain.model.LibraryEntry
import io.github.vitaliiholoienko.booklytics.domain.model.ReadingStatus
import io.github.vitaliiholoienko.booklytics.domain.model.SeriesBook
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository
import io.github.vitaliiholoienko.booklytics.testing.FakeLibraryRepository
import io.github.vitaliiholoienko.booklytics.testing.FakeUserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `with favourite genres the first row is personal and genre row starts on a favourite`() = runTest {
        val repository = TestRepository()
        val viewModel = HomeViewModel(repository, FakeLibraryRepository(), FakeUserPreferencesRepository(setOf(Genre.Horror)))

        viewModel.uiState.test {
            val state = awaitContent()
            assertEquals(
                listOf("PickedForYou", "Trending", "genre_top", "MostWanted", "NewThisYear"),
                state.rows.map { it.key },
            )
            assertEquals(Genre.Horror, state.genreRow().selected)
            assertEquals(Genre.Horror, state.genreRow().genres.first())
            assertEquals(listOf(Genre.Horror.subject), repository.lastRecommendedSubjects)
        }
    }

    @Test
    fun `without genres the first row is honest popular picks`() = runTest {
        val viewModel = HomeViewModel(TestRepository(), FakeLibraryRepository(), FakeUserPreferencesRepository())

        viewModel.uiState.test {
            val first = awaitContent().rows.first() as HomeRow.Books
            assertEquals(SectionType.PopularPicks, first.section.type)
        }
    }

    @Test
    fun `selecting a chip loads that genre`() = runTest {
        val repository = TestRepository()
        val viewModel = HomeViewModel(repository, FakeLibraryRepository(), FakeUserPreferencesRepository())

        viewModel.onGenreSelected(Genre.Romance)

        viewModel.uiState.test {
            val row = awaitContent().genreRow()
            assertEquals(Genre.Romance, row.selected)
            assertEquals("Romance", row.books?.single()?.title)
        }
    }

    @Test
    fun `one failing API hides only its section`() = runTest {
        val viewModel = HomeViewModel(TestRepository(failTrending = true), FakeLibraryRepository(), FakeUserPreferencesRepository())

        viewModel.uiState.test {
            val keys = awaitContent().rows.map { it.key }
            assertTrue("Trending" !in keys)
            assertTrue("PopularPicks" in keys)
        }
    }

    @Test
    fun `all APIs failing shows the error state`() = runTest {
        val viewModel = HomeViewModel(TestRepository(failAll = true), FakeLibraryRepository(), FakeUserPreferencesRepository())

        viewModel.uiState.test {
            var state = awaitItem()
            if (state is HomeUiState.Loading) state = awaitItem()
            assertEquals(HomeUiState.Error, state)
        }
    }

    @Test
    fun `progress is clamped and null without page count`() {
        val book = Book("id", "Title", emptyList(), pageCount = 100)
        assertEquals(0.5f, CurrentRead(book, currentPage = 50).progress)
        assertEquals(1f, CurrentRead(book, currentPage = 150).progress)
        assertEquals(null, CurrentRead(book.copy(pageCount = null), currentPage = 10).progress)
    }

    @Test
    fun `greeting depends on the hour`() {
        assertEquals(greetingFor(8), greetingFor(11))
        assertTrue(greetingFor(8) != greetingFor(20))
        assertEquals(greetingFor(2), greetingFor(23))
    }

    private suspend fun ReceiveTurbine<HomeUiState>.awaitContent(): HomeUiState.Content {
        var item = awaitItem()
        while (item !is HomeUiState.Content || item.rows.any { it is HomeRow.GenreTop && it.isLoading }) {
            item = awaitItem()
        }
        return item
    }

    private fun HomeUiState.Content.genreRow(): HomeRow.GenreTop =
        rows.filterIsInstance<HomeRow.GenreTop>().single()

    @Test
    fun `continue reading comes from the library`() = runTest {
        val book = Book("ol:1", "Dune", listOf("Frank Herbert"), pageCount = 400)
        val library = FakeLibraryRepository()
        library.setStatus(book, ReadingStatus.Reading, emptyList(), currentPage = 100)
        val viewModel = HomeViewModel(TestRepository(), library, FakeUserPreferencesRepository())

        viewModel.uiState.test {
            val current = awaitContent().currentReads.single()
            assertEquals("Dune", current.book.title)
            assertEquals(0.25f, current.progress)
        }
    }

    @Test
    fun `several books in progress are all shown, latest first`() = runTest {
        val library = FakeLibraryRepository()
        library.setStatus(Book("ol:1", "Dune", emptyList()), ReadingStatus.Reading, emptyList(), currentPage = 10)
        library.setStatus(Book("ol:2", "Emma", emptyList()), ReadingStatus.Reading, emptyList(), currentPage = 20)
        library.setStatus(Book("ol:3", "Ulysses", emptyList()), ReadingStatus.Read, emptyList())
        val viewModel = HomeViewModel(TestRepository(), library, FakeUserPreferencesRepository())

        viewModel.uiState.test {
            assertEquals(listOf("Emma", "Dune"), awaitContent().currentReads.map { it.book.title })
        }
    }

    @Test
    fun `shelf subjects come first and books already in the library are hidden`() = runTest {
        val library = FakeLibraryRepository()
        library.setStatus(Book("Picked", "Picked", emptyList()), ReadingStatus.Read, listOf("Space opera"), rating = 5)
        val repository = TestRepository()
        val viewModel = HomeViewModel(repository, library, FakeUserPreferencesRepository(setOf(Genre.Horror)))

        viewModel.uiState.test {
            val rows = awaitContent().rows
            assertEquals(listOf("space opera", Genre.Horror.subject), repository.lastRecommendedSubjects)
            assertTrue(rows.none { it is HomeRow.Books && it.section.type == SectionType.PickedForYou })
        }
    }

    @Test
    fun `dropped and low-rated books do not shape recommendations`() {
        val entries = listOf(
            LibraryEntry(Book("1", "A", emptyList()), ReadingStatus.Dropped, null, null, listOf("Horror"), 1),
            LibraryEntry(Book("2", "B", emptyList()), ReadingStatus.Read, null, 2, listOf("Romance"), 2),
        )
        assertEquals(emptyList<String>(), HomeViewModel.recommendationSubjects(emptySet(), entries))
    }

    private class TestRepository(
        private val failTrending: Boolean = false,
        private val failAll: Boolean = false,
    ) : BookRepository {
        var lastRecommendedSubjects: List<String>? = null

        private fun book(title: String) = Book(title, title, listOf("Author"))
        private fun orFail(title: String): List<Book> = if (failAll) error("down") else listOf(book(title))

        override suspend fun getRecommended(subjects: List<String>): List<Book> {
            lastRecommendedSubjects = subjects
            return orFail("Picked")
        }
        override suspend fun getTrending(): List<Book> = if (failTrending) error("down") else orFail("Trending")
        override suspend fun getTopInGenre(genre: Genre): List<Book> = orFail(genre.name)
        override suspend fun getMostWanted(): List<Book> = orFail("Wanted")
        override suspend fun getNewThisYear(): List<Book> = orFail("New")
        override fun peekBook(bookId: String): Book? = null
        override suspend fun getBookDetails(bookId: String): BookDetails = error("unused")
        override suspend fun getSeriesBooks(seriesKey: String): List<SeriesBook> = emptyList()
        override suspend fun getSimilar(details: BookDetails): List<Book> = emptyList()
        override suspend fun search(query: String): List<Book> = emptyList()
        override suspend fun findByIsbn(isbn: String): Book? = null
    }
}
