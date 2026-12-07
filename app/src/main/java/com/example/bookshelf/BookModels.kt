package com.example.bookshelf

import kotlinx.serialization.Serializable

@Serializable
data class OpenLibraryResponse(
    val docs: List<OpenLibraryDoc> = emptyList()
)
@Serializable
data class OpenLibraryDoc(
    val key: String = "",
    val title: String = "Unknown Title",
    val author_name: List<String>? = null,
    val cover_i: Int? = null
)

@Serializable
data class ImageLinksDto(
    val thumbnail: String? = null
)

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val thumbnailUrl: String,
    val isCompleted: Boolean = false
)