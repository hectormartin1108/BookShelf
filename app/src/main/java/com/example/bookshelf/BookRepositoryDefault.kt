package com.example.bookshelf

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class BookRepositoryDefault(
    private val apiService: BookApiService,
    private val bookDao: BookDao
) : BookRepository {

    override val savedBooksStream: Flow<List<Book>> = bookDao.getAllBooks()
        .map { entities -> entities.map { it.toBook() } }

    override suspend fun searchBooks(query: String): List<Book> = withContext(Dispatchers.IO) {
        val response = apiService.searchBooks(query)
        response.docs.take(20).map { doc ->
            val secureUrl = doc.cover_i?.let {
                "https://covers.openlibrary.org/b/id/$it-M.jpg"
            } ?: ""

            Book(
                id = doc.key.removePrefix("/works/"),
                title = doc.title,
                author = doc.author_name?.joinToString(separator = ", ") ?: "Unknown Author",
                thumbnailUrl = secureUrl
            )
        }
    }

    override suspend fun saveBook(book: Book) = withContext(Dispatchers.IO) {
        bookDao.insertBook(book.toEntity())
    }

    override suspend fun updateBook(book: Book) = withContext(Dispatchers.IO) {
        bookDao.updateBook(book.toEntity())
    }

    override suspend fun deleteBook(book: Book) = withContext(Dispatchers.IO) {
        bookDao.deleteBook(book.toEntity())
    }
}