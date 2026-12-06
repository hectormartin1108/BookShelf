package com.example.bookshelf

import kotlinx.coroutines.flow.Flow

interface BookRepository {
    val savedBooksStream: Flow<List<Book>>
    suspend fun searchBooks(query: String): List<Book>
    suspend fun saveBook(book: Book)
    suspend fun updateBook(book: Book)
    suspend fun deleteBook(book: Book)
}