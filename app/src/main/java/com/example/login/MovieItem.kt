package com.example.login

import java.io.Serializable

data class MovieItem(
    val title: String,
    var category: String, // "Watched", "To Watch", or "Top Favorites"
    val imageUri: String? = null,
    val genre: String? = null,
    var comments: String? = null,
    var rating: Float = 0f
) : Serializable
