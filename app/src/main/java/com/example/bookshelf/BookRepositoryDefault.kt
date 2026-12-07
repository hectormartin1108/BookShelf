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
        response.items.orEmpty().map { dto ->
            val rawUrl = dto.volumeInfo.imageLinks?.thumbnail ?: ""
            val secureUrl = rawUrl.replace("http://", "https://")

            Book(
                id = dto.id,
                title = dto.volumeInfo.title,
                author = dto.volumeInfo.authors?.joinToString(", ") ?: "Unknown Author",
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