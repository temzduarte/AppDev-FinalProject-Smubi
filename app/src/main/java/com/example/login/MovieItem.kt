package com.example.login

import android.content.Context
import android.graphics.BitmapFactory
import android.widget.ImageView
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.Serializable

// Data model ng bawat movie sa library.
data class MovieItem(
    val title: String,
    var category: String, // "Watched", "To Watch", or "Top Favorites"
    val imageUri: String? = null,
    val genre: String? = null,
    var comments: String? = null,
    var rating: Float = 0f,
    // Unique ID ng movie para hindi mag-overlap yung records.
    val id: String = java.util.UUID.randomUUID().toString(),
    val posterBytes: ByteArray? = null,
    val isFavorite: Boolean = false
) : Serializable

// Copy yung selected image sa app storage.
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


// Cloud posters are independent of the original device's local file URI.
fun ImageView.showMoviePoster(movie: MovieItem) {
    // Default poster muna kung walang uploaded image.
    setImageResource(R.drawable.smubi_defaultposter)
    val bytes = movie.posterBytes
    if (bytes != null) {
        // Decode yung saved poster bytes from Firestore.
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.let { setImageBitmap(it) }
    } else if (!movie.imageUri.isNullOrEmpty()) {
        try {
            setImageURI(Uri.parse(movie.imageUri))
            if (drawable == null) setImageResource(R.drawable.smubi_defaultposter)
        } catch (_: Exception) {
            setImageResource(R.drawable.smubi_defaultposter)
        }
    }
}

