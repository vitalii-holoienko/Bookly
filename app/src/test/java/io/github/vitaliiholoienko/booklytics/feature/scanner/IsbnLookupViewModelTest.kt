package io.github.vitaliiholoienko.booklytics.feature.scanner

import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.testing.StubBookRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class IsbnLookupViewModelTest {

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `found isbn gives the book id`() {
        val books = object : StubBookRepository() {
            override suspend fun findByIsbn(isbn: String): Book? = Book("ol:OL1W", "Dune", emptyList())
        }
        assertEquals(IsbnLookupUiState.Found("ol:OL1W"), IsbnLookupViewModel("9780441013593", books).uiState.value)
    }

    @Test
    fun `unknown isbn is not found, failure is an error`() {
        assertEquals(IsbnLookupUiState.NotFound, IsbnLookupViewModel("9780441013593", StubBookRepository()).uiState.value)

        val failing = object : StubBookRepository() {
            override suspend fun findByIsbn(isbn: String): Book? = error("offline")
        }
        assertEquals(IsbnLookupUiState.Error, IsbnLookupViewModel("9780441013593", failing).uiState.value)
    }
}
