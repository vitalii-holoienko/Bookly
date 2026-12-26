package io.github.vitaliiholoienko.booklytics.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
abstract class LibraryDao {

    @Transaction
    @Query("SELECT * FROM library_entries ORDER BY updatedAt DESC")
    abstract fun observeAll(): Flow<List<LibraryEntryWithBook>>

    @Transaction
    @Query("SELECT * FROM library_entries WHERE bookId = :bookId")
    abstract fun observeByBookId(bookId: String): Flow<LibraryEntryWithBook?>

    @Transaction
    @Query("SELECT * FROM library_entries WHERE status = :status ORDER BY updatedAt DESC")
    abstract fun observeWithStatus(status: String): Flow<List<LibraryEntryWithBook>>

    @Upsert
    abstract suspend fun upsertBook(book: BookEntity)

    @Upsert
    abstract suspend fun upsertEntry(entry: LibraryEntryEntity)

    @Transaction
    open suspend fun upsert(book: BookEntity, entry: LibraryEntryEntity) {
        upsertBook(book)
        upsertEntry(entry)
    }

    @Query("DELETE FROM library_entries WHERE bookId = :bookId")
    abstract suspend fun deleteEntry(bookId: String)
}
