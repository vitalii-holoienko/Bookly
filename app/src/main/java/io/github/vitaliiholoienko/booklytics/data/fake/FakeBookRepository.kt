package io.github.vitaliiholoienko.booklytics.data.fake

import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.CurrentRead
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory data so we can build and polish the UI before the network layer exists.
 * Public-domain classics only, so no real-world data is invented here.
 *
 * The artificial [delay] makes the loading state visible, so we can see and design it.
 */
class FakeBookRepository(
    private val latencyMs: Long = 600,
) : BookRepository {

    private val currentRead = MutableStateFlow<CurrentRead?>(
        CurrentRead(book = Books.hound, currentPage = 142),
    )

    override fun observeCurrentRead(): Flow<CurrentRead?> = currentRead.asStateFlow()

    override suspend fun getRecommended(): List<Book> {
        delay(latencyMs)
        return listOf(Books.moonstone, Books.dracula, Books.timeMachine, Books.frankenstein, Books.womanInWhite)
    }

    override suspend fun getPopular(): List<Book> {
        delay(latencyMs)
        return listOf(Books.prideAndPrejudice, Books.janeEyre, Books.greatExpectations, Books.mobyDick)
    }

    override suspend fun getTrending(): List<Book> {
        delay(latencyMs)
        return listOf(Books.dorianGray, Books.walden, Books.odyssey, Books.warOfTheWorlds, Books.emma)
    }

    private object Books {
        val hound = Book("OL-hound", "The Hound of the Baskervilles", listOf("Arthur Conan Doyle"), pageCount = 380, firstPublishedYear = 1902)
        val moonstone = Book("OL-moonstone", "The Moonstone", listOf("Wilkie Collins"), pageCount = 528, firstPublishedYear = 1868)
        val dracula = Book("OL-dracula", "Dracula", listOf("Bram Stoker"), pageCount = 418, firstPublishedYear = 1897)
        val timeMachine = Book("OL-time", "The Time Machine", listOf("H. G. Wells"), pageCount = 118, firstPublishedYear = 1895)
        val frankenstein = Book("OL-frank", "Frankenstein", listOf("Mary Shelley"), pageCount = 280, firstPublishedYear = 1818)
        val womanInWhite = Book("OL-white", "The Woman in White", listOf("Wilkie Collins"), pageCount = 720, firstPublishedYear = 1859)
        val prideAndPrejudice = Book("OL-pride", "Pride and Prejudice", listOf("Jane Austen"), pageCount = 432, firstPublishedYear = 1813)
        val janeEyre = Book("OL-eyre", "Jane Eyre", listOf("Charlotte Brontë"), pageCount = 532, firstPublishedYear = 1847)
        val greatExpectations = Book("OL-expect", "Great Expectations", listOf("Charles Dickens"), pageCount = 544, firstPublishedYear = 1861)
        val mobyDick = Book("OL-moby", "Moby-Dick", listOf("Herman Melville"), pageCount = 635, firstPublishedYear = 1851)
        val dorianGray = Book("OL-dorian", "The Picture of Dorian Gray", listOf("Oscar Wilde"), pageCount = 254, firstPublishedYear = 1890)
        val walden = Book("OL-walden", "Walden", listOf("Henry David Thoreau"), pageCount = 352, firstPublishedYear = 1854)
        val odyssey = Book("OL-odyssey", "The Odyssey", listOf("Homer"), pageCount = 541)
        val warOfTheWorlds = Book("OL-war", "The War of the Worlds", listOf("H. G. Wells"), pageCount = 192, firstPublishedYear = 1898)
        val emma = Book("OL-emma", "Emma", listOf("Jane Austen"), pageCount = 474, firstPublishedYear = 1815)
    }
}
