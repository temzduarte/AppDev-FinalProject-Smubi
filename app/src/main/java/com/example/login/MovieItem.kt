package com.example.login

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.Serializable

data class MovieItem(
    val title: String,
    var category: String, // "Watched", "To Watch", or "Top Favorites"
    val imageUri: String? = null,
    val genre: String? = null,
    var comments: String? = null,
    var rating: Float = 0f
) : Serializable

fun saveUriToFile(context: Context, uri: Uri): Uri? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val file = File(context.filesDir, "media_${System.currentTimeMillis()}.jpg")
        val outputStream = FileOutputStream(file)
        inputStream.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }
        Uri.fromFile(file)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

