package io.github.vitaliiholoienko.booklytics.feature.search

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.testing.StubBookRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `typing quickly sends only the last query`() = runTest {
        val books = SearchBooks()
        val viewModel = SearchViewModel(books)

        viewModel.uiState.test {
            viewModel.onQueryChange("du")
            advanceTimeBy(100)
            viewModel.onQueryChange("dune")
            awaitResults<SearchResults.Found>()
            assertEquals(listOf("dune"), books.queries)
        }
    }

    @Test
    fun `one letter does not search`() = runTest {
        val books = SearchBooks()
        val viewModel = SearchViewModel(books)

        viewModel.uiState.test {
            viewModel.onQueryChange("d")
            advanceUntilIdle()
            assertEquals(SearchResults.Idle, expectMostRecentItem().results)
            assertEquals(emptyList<String>(), books.queries)
        }
    }

    @Test
    fun `empty result and error are separate states`() = runTest {
        val books = SearchBooks()
        val viewModel = SearchViewModel(books)

        viewModel.uiState.test {
            viewModel.onQueryChange("zzz")
            awaitResults<SearchResults.NothingFound>()
            viewModel.onQueryChange("boom")
            awaitResults<SearchResults.Error>()
        }
    }

    @Test
    fun `retry repeats the same query`() = runTest {
        val books = SearchBooks()
        val viewModel = SearchViewModel(books)

        viewModel.uiState.test {
            viewModel.onQueryChange("boom")
            awaitResults<SearchResults.Error>()
            viewModel.onRetry()
            awaitResults<SearchResults.Error>()
            assertEquals(listOf("boom", "boom"), books.queries)
        }
    }

    private suspend inline fun <reified T : SearchResults> ReceiveTurbine<SearchUiState>.awaitResults(): T {
        while (true) {
            val results = awaitItem().results
            if (results is T) return results
        }
    }

    private class SearchBooks : StubBookRepository() {
        val queries = mutableListOf<String>()

        override suspend fun search(query: String): List<Book> {
            queries += query
            return when (query) {
                "boom" -> error("offline")
                "zzz" -> emptyList()
                else -> listOf(Book("ol:1", "Dune", listOf("Frank Herbert")))
            }
        }
    }
}
