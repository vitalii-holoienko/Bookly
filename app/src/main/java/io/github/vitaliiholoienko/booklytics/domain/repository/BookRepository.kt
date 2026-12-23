package io.github.vitaliiholoienko.booklytics.domain.repository

import io.github.vitaliiholoienko.booklytics.domain.model.Book
import io.github.vitaliiholoienko.booklytics.domain.model.CurrentRead
import kotlinx.coroutines.flow.Flow

/**
 * The contract the UI layer depends on. It says WHAT data exists, not WHERE it comes from.
 *
 * Today the implementation is [io.github.vitaliiholoienko.booklytics.data.fake.FakeBookRepository].
 * In step 3 it becomes a real one (Room + APIs) and no screen code changes — only one line in Koin.
 */
interface BookRepository {

    /**
     * A Flow, because this value changes while the screen is open
     * (the user updates their page on another screen → Home updates by itself).
     */
    fun observeCurrentRead(): Flow<CurrentRead?>

    /** One-shot loads: a suspend function returns once, there is nothing to observe. */
    suspend fun getRecommended(): List<Book>
    suspend fun getPopular(): List<Book>
    suspend fun getTrending(): List<Book>
}
