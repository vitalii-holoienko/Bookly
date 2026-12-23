package io.github.vitaliiholoienko.booklytics.feature.home

import app.cash.turbine.test
import io.github.vitaliiholoienko.booklytics.data.fake.FakeBookRepository
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.CurrentRead
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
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

    // viewModelScope runs on Dispatchers.Main, which does not exist in a plain JVM test.
    // We replace it with a test dispatcher before each test and restore it after.
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `loads current read and three sections`() = runTest {
        val viewModel = HomeViewModel(FakeBookRepository(latencyMs = 0))

        viewModel.uiState.test {
            val state = awaitContent()
            assertEquals("The Hound of the Baskervilles", state.currentRead?.book?.title)
            assertEquals(
                listOf(SectionType.PickedForYou, SectionType.Trending, SectionType.PopularThisMonth),
                state.sections.map { it.type },
            )
        }
    }

    @Test
    fun `one failing API hides only its section`() = runTest {
        val viewModel = HomeViewModel(TestRepository(failTrending = true))

        viewModel.uiState.test {
            val state = awaitContent()
            assertEquals(listOf(SectionType.PickedForYou), state.sections.map { it.type })
        }
    }

    @Test
    fun `all APIs failing shows the error state`() = runTest {
        val viewModel = HomeViewModel(TestRepository(failAll = true))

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

    /** Skips the initial Loading emission (if any) and returns the Content state. */
    private suspend fun app.cash.turbine.ReceiveTurbine<HomeUiState>.awaitContent(): HomeUiState.Content {
        var item = awaitItem()
        if (item is HomeUiState.Loading) item = awaitItem()
        return item as HomeUiState.Content
    }

    /** Picked: one book. Popular: empty list. Trending: one book or a failure. */
    private class TestRepository(
        private val failTrending: Boolean = false,
        private val failAll: Boolean = false,
    ) : BookRepository {
        private val book = Book("id", "Title", listOf("Author"))
        override fun observeCurrentRead(): Flow<CurrentRead?> = flowOf(null)
        override suspend fun getRecommended(): List<Book> = if (failAll) error("down") else listOf(book)
        override suspend fun getPopular(): List<Book> = if (failAll) error("down") else emptyList()
        override suspend fun getTrending(): List<Book> =
            if (failAll || failTrending) error("network down") else listOf(book)
    }
}
