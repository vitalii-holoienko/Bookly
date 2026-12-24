package io.github.vitaliiholoienko.booklytics.data.fake

import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.BookDetails
import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.domain.model.SeriesBook
import io.github.vitaliiholoienko.booklytics.domain.model.SeriesInfo
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository
import kotlinx.coroutines.delay

class FakeBookRepository(
    private val latencyMs: Long = 600,
) : BookRepository {
    override suspend fun getRecommended(subjects: List<String>): List<Book> {
        delay(latencyMs)
        return listOf(Books.moonstone, Books.dracula, Books.timeMachine, Books.frankenstein, Books.womanInWhite)
    }

    override suspend fun getTrending(): List<Book> {
        delay(latencyMs)
        return listOf(Books.dorianGray, Books.walden, Books.odyssey, Books.warOfTheWorlds, Books.emma)
    }

    override suspend fun getTopInGenre(genre: Genre): List<Book> {
        delay(latencyMs)
        return listOf(Books.dracula, Books.frankenstein, Books.moonstone)
    }

    override suspend fun getMostWanted(): List<Book> {
        delay(latencyMs)
        return listOf(Books.prideAndPrejudice, Books.janeEyre, Books.greatExpectations, Books.mobyDick)
    }

    override suspend fun getNewThisYear(): List<Book> {
        delay(latencyMs)
        return listOf(Books.emma, Books.walden)
    }

    override fun peekBook(bookId: String): Book? = null

    override suspend fun getBookDetails(bookId: String): BookDetails {
        delay(latencyMs)
        return BookDetails(
            book = Books.hound,
            description = "Sherlock Holmes and Dr Watson investigate the legend of a supernatural hound.",
            subjects = listOf("Detective", "Mystery", "Classics"),
            averageRating = 4.1,
            ratingsCount = 120,
            series = SeriesInfo("sherlock", "Sherlock Holmes", "5"),
        )
    }

    override suspend fun getSeriesBooks(seriesKey: String): List<SeriesBook> {
        delay(latencyMs)
        return listOf(SeriesBook(Books.hound, "5"))
    }

    override suspend fun getSimilar(details: BookDetails): List<Book> {
        delay(latencyMs)
        return listOf(Books.moonstone, Books.womanInWhite)
    }

    override suspend fun search(query: String): List<Book> {
        delay(latencyMs)
        return listOf(Books.hound, Books.moonstone).filter { it.title.contains(query, ignoreCase = true) }
    }

    override suspend fun findByIsbn(isbn: String): Book? {
        delay(latencyMs)
        return Books.hound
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
