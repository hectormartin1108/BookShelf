package com.example.bookshelf

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.time.Duration.Companion.milliseconds

class BookRepositoryFake : BookRepository {
    private val _savedBooks = MutableStateFlow<List<Book>>(emptyList())
    override val savedBooksStream: Flow<List<Book>> = _savedBooks

    var shouldThrowError = false

    var catalog = listOf(
        Book("1", "The Fellowship Of The Ring", "J.R.R. Tolkien", ""),
        Book("2", "", "", ""),
        Book("3", "", "", "")
    )

    override suspend fun searchBooks(query: String): List<Book> {
        delay(300.milliseconds)
        if (shouldThrowError) throw RuntimeException("")
        return catalog.filter {
            it.title.contains(query, ignoreCase = true) ||
                    it.author.contains(query, ignoreCase = true)
        }
    }

    override suspend fun saveBook(book: Book) {
        if (_savedBooks.value.none { it.id == book.id }) {
            _savedBooks.value += book
        }
    }

    override suspend fun updateBook(book: Book) {
        _savedBooks.value = _savedBooks.value.map {
            if (it.id == book.id) book else it
        }
    }

    override suspend fun deleteBook(book: Book) {
        _savedBooks.value = _savedBooks.value.filterNot { it.id == book.id }
    }
}