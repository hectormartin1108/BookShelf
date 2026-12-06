package com.example.bookshelf

import android.content.Context
import com.example.bookshelf.BookRepository
import com.example.bookshelf.BookRepositoryFake

class AppContainer(context: Context) {
    val bookRepository: BookRepository by lazy {
        BookRepositoryFake()
    }
}