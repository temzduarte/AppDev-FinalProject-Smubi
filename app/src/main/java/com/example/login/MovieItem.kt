//package com.example.login
//
//import android.content.Context
//import android.net.Uri
//import java.io.File
//import java.io.FileOutputStream
//import java.io.Serializable
//
//data class MovieItem(
//    val title: String,
//    var category: String, // "Watched", "To Watch", or "Top Favorites"
//    val imageUri: String? = null,
//    val genre: String? = null,
//    var comments: String? = null,
//    var rating: Float = 0f
//) : Serializable
//
//fun saveUriToFile(context: Context, uri: Uri): Uri? {
//    return try {
//        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
//        val file = File(context.filesDir, "media_${System.currentTimeMillis()}.jpg")
//        val outputStream = FileOutputStream(file)
//        inputStream.use { input ->
//            outputStream.use { output ->
//                input.copyTo(output)
//            }
//        }
//        Uri.fromFile(file)
//    } catch (e: Exception) {
//        e.printStackTrace()
//        null
//    }
//}
//

//package com.example.login
//
//import android.content.Context
//import android.net.Uri
//import java.io.File
//import java.io.FileOutputStream
//import java.io.Serializable
//
//data class MovieItem(
//    val title: String,
//    var category: String, // "Watched", "To Watch", or "Top Favorites"
//    val imageUri: String? = null,
//    val genre: String? = null,
//    var comments: String? = null,
//    var rating: Float = 0f,
//    val id: String = java.util.UUID.randomUUID().toString()
//) : Serializable
//
//fun saveUriToFile(context: Context, uri: Uri): Uri? {
//    return try {
//        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
//        val file = File(context.filesDir, "media_${System.currentTimeMillis()}.jpg")
//        val outputStream = FileOutputStream(file)
//        inputStream.use { input ->
//            outputStream.use { output ->
//                input.copyTo(output)
//            }
//        }
//        Uri.fromFile(file)
//    } catch (e: Exception) {
//        e.printStackTrace()
//        null
//    }
//}
//

//package com.example.login
//
//import android.content.Context
//import android.graphics.BitmapFactory
//import android.widget.ImageView
//import android.net.Uri
//import java.io.File
//import java.io.FileOutputStream
//import java.io.Serializable
//
//data class MovieItem(
//    val title: String,
//    var category: String, // "Watched", "To Watch", or "Top Favorites"
//    val imageUri: String? = null,
//    val genre: String? = null,
//    var comments: String? = null,
//    var rating: Float = 0f,
//    val id: String = java.util.UUID.randomUUID().toString(),
//    val posterBytes: ByteArray? = null
//) : Serializable
//
//fun saveUriToFile(context: Context, uri: Uri): Uri? {
//    return try {
//        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
//        val file = File(context.filesDir, "media_${System.currentTimeMillis()}.jpg")
//        val outputStream = FileOutputStream(file)
//        inputStream.use { input ->
//            outputStream.use { output ->
//                input.copyTo(output)
//            }
//        }
//        Uri.fromFile(file)
//    } catch (e: Exception) {
//        e.printStackTrace()
//        null
//    }
//}
//
//
//// Cloud posters are independent of the original device's local file URI.
//fun ImageView.showMoviePoster(movie: MovieItem) {
//    setImageResource(R.drawable.doomsday)
//    val bytes = movie.posterBytes
//    if (bytes != null) {
//        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.let { setImageBitmap(it) }
//    } else if (!movie.imageUri.isNullOrEmpty()) {
//        try {
//            setImageURI(Uri.parse(movie.imageUri))
//            if (drawable == null) setImageResource(R.drawable.doomsday)
//        } catch (_: Exception) {
//            setImageResource(R.drawable.doomsday)
//        }
//    }
//}
//



package com.example.login

import android.content.Context
import android.graphics.BitmapFactory
import android.widget.ImageView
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
    var rating: Float = 0f,
    val id: String = java.util.UUID.randomUUID().toString(),
    val posterBytes: ByteArray? = null,
    val isFavorite: Boolean = false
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


// Cloud posters are independent of the original device's local file URI.
fun ImageView.showMoviePoster(movie: MovieItem) {
    setImageResource(R.drawable.smubi_defaultposter)
    val bytes = movie.posterBytes
    if (bytes != null) {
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

