package io.github.vitaliiholoienko.booklytics.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val authors: List<String>,
    val coverUrl: String?,
    val pageCount: Int?,
    val firstPublishedYear: Int?,
    val subjects: List<String>,
)

@Entity(
    tableName = "library_entries",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("status"), Index("updatedAt")],
)
data class LibraryEntryEntity(
    @PrimaryKey val bookId: String,
    val status: String,
    val currentPage: Int?,
    val rating: Int?,
    val updatedAt: Long,
    val finishedAt: Long? = null,
)

data class LibraryEntryWithBook(
    @Embedded val entry: LibraryEntryEntity,
    @Relation(parentColumn = "bookId", entityColumn = "id")
    val book: BookEntity,
)
