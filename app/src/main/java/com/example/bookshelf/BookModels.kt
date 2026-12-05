package com.example.bookshelf

import kotlinx.serialization.Serializable

@Serializable
data class GoogleBooksResponse(
    val items: List<BookVolumeDto>? = emptyList()
)

@Serializable
data class BookVolumeDto(
    val id: String,
    val volumeInfo: VolumeInfoDto
)

@Serializable
data class VolumeInfoDto(
    val title: String = "Unknown Title",
    val authors: List<String>? = null,
    val imageLinks: ImageLinksDto? = null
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