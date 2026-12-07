package com.example.bookshelf

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val thumbnailUrl: String,
    val isCompleted: Boolean = false
) {
    fun toBook(): Book = Book(
        id = id,
        title = title,
        author = author,
        thumbnailUrl = thumbnailUrl,
        isCompleted = isCompleted
    )
}

fun Book.toEntity(): BookEntity = BookEntity(
    id = id,
    title = title,
    author = author,
    thumbnailUrl = thumbnailUrl,
    isCompleted = isCompleted
)