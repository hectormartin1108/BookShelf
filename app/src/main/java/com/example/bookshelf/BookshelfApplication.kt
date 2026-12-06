package com.example.bookshelf

import android.app.Application
import com.example.bookshelf.AppContainer

class BookShelfApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}