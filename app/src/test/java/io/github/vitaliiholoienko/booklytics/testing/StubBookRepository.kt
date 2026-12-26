package io.github.vitaliiholoienko.booklytics.testing

import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.BookDetails
import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.domain.model.SeriesBook
import io.github.vitaliiholoienko.booklytics.domain.repository.BookRepository

open class StubBookRepository : BookRepository {
    override suspend fun getRecommended(subjects: List<String>): List<Book> = emptyList()
    override suspend fun getTrending(): List<Book> = emptyList()
    override suspend fun getTopInGenre(genre: Genre): List<Book> = emptyList()
    override suspend fun getMostWanted(): List<Book> = emptyList()
    override suspend fun getNewThisYear(): List<Book> = emptyList()
    override fun peekBook(bookId: String): Book? = null
    override suspend fun getBookDetails(bookId: String): BookDetails = error("not stubbed")
    override suspend fun getSeriesBooks(seriesKey: String): List<SeriesBook> = emptyList()
    override suspend fun getSimilar(details: BookDetails): List<Book> = emptyList()
    override suspend fun search(query: String): List<Book> = emptyList()
    override suspend fun findByIsbn(isbn: String): Book? = null
}
