package io.github.vitaliiholoienko.booklytics.domain.repository

import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.BookDetails
import io.github.vitaliiholoienko.booklytics.domain.model.Genre
import io.github.vitaliiholoienko.booklytics.domain.model.SeriesBook

interface BookRepository {

    suspend fun getRecommended(subjects: List<String>): List<Book>
    suspend fun getTrending(): List<Book>
    suspend fun getTopInGenre(genre: Genre): List<Book>
    suspend fun getMostWanted(): List<Book>
    suspend fun getNewThisYear(): List<Book>

    fun peekBook(bookId: String): Book?
    suspend fun getBookDetails(bookId: String): BookDetails
    suspend fun getSeriesBooks(seriesKey: String): List<SeriesBook>
    suspend fun getSimilar(details: BookDetails): List<Book>

    suspend fun search(query: String): List<Book>
    suspend fun findByIsbn(isbn: String): Book?
}
