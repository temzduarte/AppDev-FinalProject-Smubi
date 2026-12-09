//package com.example.login
//
//import android.content.Context
//import com.google.firebase.auth.FirebaseAuth
//import org.json.JSONArray
//import org.json.JSONObject
//
//// Shared local movie library and search history for the signed-in account.
//class MovieStore(context: Context) {
//    private val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
//    private val prefs = context.getSharedPreferences("smubi_movies_$uid", Context.MODE_PRIVATE)
//
//    fun getMovies(): List<MovieItem> {
//        val array = JSONArray(prefs.getString("movies", "[]") ?: "[]")
//        return (0 until array.length()).map { index ->
//            val item = array.getJSONObject(index)
//            MovieItem(
//                title = item.getString("title"),
//                category = item.getString("category"),
//                imageUri = item.optString("imageUri").takeIf { it.isNotEmpty() },
//                genre = item.optString("genre").takeIf { it.isNotEmpty() },
//                comments = item.optString("comments").takeIf { it.isNotEmpty() },
//                rating = item.optDouble("rating", 0.0).toFloat(),
//                id = item.getString("id")
//            )
//        }
//    }
//
//    fun saveMovie(movie: MovieItem) {
//        val movies = getMovies().toMutableList()
//        val index = movies.indexOfFirst { it.id == movie.id }
//        if (index == -1) movies.add(movie) else movies[index] = movie
//
//        val array = JSONArray()
//        movies.forEach { item ->
//            array.put(JSONObject().apply {
//                put("id", item.id)
//                put("title", item.title)
//                put("category", item.category)
//                put("imageUri", item.imageUri ?: "")
//                put("genre", item.genre ?: "")
//                put("comments", item.comments ?: "")
//                put("rating", item.rating.toDouble())
//            })
//        }
//        prefs.edit().putString("movies", array.toString()).apply()
//    }
//
//    private fun recentIds(): List<String> {
//        val array = JSONArray(prefs.getString("recent_searches", "[]") ?: "[]")
//        return (0 until array.length()).map { array.getString(it) }
//    }
//
//    fun getRecentMovies(): List<MovieItem> {
//        val moviesById = getMovies().associateBy { it.id }
//        return recentIds().mapNotNull { moviesById[it] }.take(5)
//    }
//
//    fun recordSearch(movie: MovieItem) {
//        val ids = (listOf(movie.id) + recentIds().filter { it != movie.id }).take(5)
//        prefs.edit().putString("recent_searches", JSONArray(ids).toString()).apply()
//    }
//}




//package com.example.login
//
//import android.content.Context
//import android.graphics.Bitmap
//import android.graphics.BitmapFactory
//import android.net.Uri
//import com.google.android.gms.tasks.Task
//import com.google.android.gms.tasks.Tasks
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.firestore.Blob
//import com.google.firebase.firestore.FieldValue
//import com.google.firebase.firestore.FirebaseFirestore
//import com.google.firebase.firestore.ListenerRegistration
//import org.json.JSONArray
//import java.io.ByteArrayOutputStream
//import java.io.IOException
//import java.util.concurrent.Callable
//import java.util.concurrent.Executors
//
//// Each instance is scoped to the signed-in Firebase account.
//class MovieStore(context: Context) {
//    private val appContext = context.applicationContext
//    private val auth = FirebaseAuth.getInstance()
//    private val uid = auth.currentUser?.uid
//    private val db = FirebaseFirestore.getInstance()
//    private val collection = uid?.let { db.collection("users").document(it).collection("movies") }
//    private val prefs = uid?.let { appContext.getSharedPreferences("smubi_movies_$it", Context.MODE_PRIVATE) }
//    private var movies: List<MovieItem> = emptyList()
//
//    companion object {
//        private val imageExecutor = Executors.newSingleThreadExecutor()
//    }
//
//    private fun isCurrentAccount() = uid != null && auth.currentUser?.uid == uid
//    private fun signedOutError() = IllegalStateException("Please sign in again.")
//
//    fun observeMovies(onChanged: () -> Unit, onError: (Exception) -> Unit): ListenerRegistration? {
//        val ref = collection
//        if (ref == null || !isCurrentAccount()) {
//            onError(signedOutError())
//            return null
//        }
//        return ref.addSnapshotListener { snapshot, error ->
//            if (!isCurrentAccount()) {
//                movies = emptyList()
//                onChanged()
//            } else if (error != null) {
//                onError(error)
//            } else if (snapshot != null) {
//                movies = snapshot.documents.mapNotNull { doc ->
//                    val title = doc.getString("title") ?: return@mapNotNull null
//                    MovieItem(
//                        title = title,
//                        category = doc.getString("category") ?: "To Watch",
//                        genre = doc.getString("genre"),
//                        comments = doc.getString("comments"),
//                        rating = doc.getDouble("rating")?.toFloat() ?: 0f,
//                        id = doc.id,
//                        posterBytes = doc.getBlob("poster")?.toBytes()
//                    ) to (doc.getTimestamp("createdAt")?.seconds ?: Long.MAX_VALUE)
//                }.sortedByDescending { it.second }.map { it.first }
//                onChanged()
//            }
//        }
//    }
//
//    fun getMovies(): List<MovieItem> = if (isCurrentAccount()) movies else emptyList()
//
//    private fun fields(movie: MovieItem): HashMap<String, Any?> = hashMapOf(
//        "title" to movie.title,
//        "category" to movie.category,
//        "genre" to movie.genre,
//        "comments" to movie.comments,
//        "rating" to movie.rating.toDouble(),
//        "updatedAt" to FieldValue.serverTimestamp()
//    )
//
//    private fun prepareNewMovie(movie: MovieItem): Task<HashMap<String, Any?>> =
//        Tasks.call(imageExecutor, Callable {
//            val bytes = movie.posterBytes ?: movie.imageUri?.let { compressPoster(Uri.parse(it)) }
//            fields(movie).apply {
//                put("poster", bytes?.let { Blob.fromBytes(it) })
//                put("createdAt", FieldValue.serverTimestamp())
//            }
//        })
//
//    fun saveMovie(movie: MovieItem): Task<Void> {
//        val ref = collection ?: return Tasks.forException(signedOutError())
//        if (!isCurrentAccount()) return Tasks.forException(signedOutError())
//        return prepareNewMovie(movie).continueWithTask { task ->
//            if (!isCurrentAccount()) return@continueWithTask Tasks.forException<Void>(signedOutError())
//            if (!task.isSuccessful) return@continueWithTask Tasks.forException<Void>(task.exception ?: IOException("Could not prepare movie."))
//            ref.document(movie.id).set(task.result)
//        }
//    }
//
//    // Updating watch status must not replace the stored poster or creation date.
//    fun updateMovie(movie: MovieItem): Task<Void> {
//        val ref = collection ?: return Tasks.forException(signedOutError())
//        if (!isCurrentAccount()) return Tasks.forException(signedOutError())
//        return ref.document(movie.id).update(fields(movie))
//    }
//
//    // Resize and compress custom posters well below Firestore's 1 MiB document limit.
//    private fun compressPoster(uri: Uri): ByteArray {
//        val resolver = appContext.contentResolver
//        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
//        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
//        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Cannot read movie poster.")
//        var sample = 1
//        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1200) sample *= 2
//        val options = BitmapFactory.Options().apply { inSampleSize = sample }
//        val original = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
//            ?: throw IOException("Cannot decode movie poster.")
//        val scale = minOf(1f, 600f / maxOf(original.width, original.height))
//        val bitmap = if (scale < 1f) Bitmap.createScaledBitmap(original,
//            maxOf(1, (original.width * scale).toInt()), maxOf(1, (original.height * scale).toInt()), true) else original
//        try {
//            for (quality in listOf(85, 65, 45, 25)) {
//                val output = ByteArrayOutputStream()
//                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)) throw IOException("Could not compress poster.")
//                if (output.size() <= 300 * 1024) return output.toByteArray()
//            }
//            throw IOException("Poster is too large. Choose another image.")
//        } finally {
//            if (bitmap !== original) bitmap.recycle()
//            original.recycle()
//        }
//    }
//
//    // Import movies from the earlier SharedPreferences version without replacing
//    // a newer cloud copy. Retain local records until all imports are confirmed.
//    fun migrateLocalMovies(onError: (Exception) -> Unit) {
//        val ref = collection ?: return
//        val localPrefs = prefs ?: return
//        if (!isCurrentAccount() || !localPrefs.contains("movies")) return
//        val legacy = try {
//            val array = JSONArray(localPrefs.getString("movies", "[]") ?: "[]")
//            (0 until array.length()).map { index ->
//                val item = array.getJSONObject(index)
//                MovieItem(
//                    title = item.getString("title"),
//                    category = item.getString("category"),
//                    imageUri = item.optString("imageUri").takeIf { it.isNotEmpty() },
//                    genre = item.optString("genre").takeIf { it.isNotEmpty() },
//                    comments = item.optString("comments").takeIf { it.isNotEmpty() },
//                    rating = item.optDouble("rating", 0.0).toFloat(),
//                    id = item.getString("id")
//                )
//            }
//        } catch (e: Exception) {
//            onError(e)
//            return
//        }
//        if (legacy.isEmpty()) {
//            localPrefs.edit().remove("movies").apply()
//            return
//        }
//        val imports = legacy.map { movie ->
//            prepareNewMovie(movie).continueWithTask { task ->
//                if (!isCurrentAccount()) return@continueWithTask Tasks.forException<Boolean>(signedOutError())
//                if (!task.isSuccessful) return@continueWithTask Tasks.forException<Boolean>(task.exception ?: IOException("Could not import movie."))
//                val data = task.result
//                val doc = ref.document(movie.id)
//                db.runTransaction { transaction ->
//                    if (!transaction.get(doc).exists()) transaction.set(doc, data)
//                    true
//                }
//            }
//        }
//        Tasks.whenAll(imports).addOnSuccessListener {
//            localPrefs.edit().remove("movies").apply()
//        }.addOnFailureListener { onError(it) }
//    }
//
//    private fun recentIds(): List<String> {
//        val array = JSONArray(prefs?.getString("recent_searches", "[]") ?: "[]")
//        return (0 until array.length()).map { array.getString(it) }
//    }
//
//    fun getRecentMovies(): List<MovieItem> {
//        val moviesById = getMovies().associateBy { it.id }
//        return recentIds().mapNotNull { moviesById[it] }.take(5)
//    }
//
//    fun recordSearch(movie: MovieItem) {
//        if (!isCurrentAccount()) return
//        val ids = (listOf(movie.id) + recentIds().filter { it != movie.id }).take(5)
//        prefs?.edit()?.putString("recent_searches", JSONArray(ids).toString())?.apply()
//    }
//}



//package com.example.login
//
//import android.content.Context
//import android.graphics.Bitmap
//import android.graphics.BitmapFactory
//import android.net.Uri
//import com.google.android.gms.tasks.Task
//import com.google.android.gms.tasks.Tasks
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.firestore.Blob
//import com.google.firebase.firestore.FieldValue
//import com.google.firebase.firestore.FirebaseFirestore
//import com.google.firebase.firestore.ListenerRegistration
//import org.json.JSONArray
//import java.io.ByteArrayOutputStream
//import java.io.IOException
//import java.util.concurrent.Callable
//import java.util.concurrent.Executors
//
//// Each instance is scoped to the signed-in Firebase account.
//class MovieStore(context: Context) {
//    private val appContext = context.applicationContext
//    private val auth = FirebaseAuth.getInstance()
//    private val uid = auth.currentUser?.uid
//    private val db = FirebaseFirestore.getInstance()
//    private val collection = uid?.let { db.collection("users").document(it).collection("movies") }
//    private val prefs = uid?.let { appContext.getSharedPreferences("smubi_movies_$it", Context.MODE_PRIVATE) }
//    private var movies: List<MovieItem> = emptyList()
//
//    companion object {
//        private val imageExecutor = Executors.newSingleThreadExecutor()
//    }
//
//    private fun isCurrentAccount() = uid != null && auth.currentUser?.uid == uid
//    private fun signedOutError() = IllegalStateException("Please sign in again.")
//
//    fun observeMovies(onChanged: () -> Unit, onError: (Exception) -> Unit): ListenerRegistration? {
//        val ref = collection
//        if (ref == null || !isCurrentAccount()) {
//            onError(signedOutError())
//            return null
//        }
//        return ref.addSnapshotListener { snapshot, error ->
//            if (!isCurrentAccount()) {
//                movies = emptyList()
//                onChanged()
//            } else if (error != null) {
//                onError(error)
//            } else if (snapshot != null) {
//                movies = snapshot.documents.mapNotNull { doc ->
//                    val title = doc.getString("title") ?: return@mapNotNull null
//                    MovieItem(
//                        title = title,
//                        category = if (doc.getString("category") == "Top Favorites") "Watched" else doc.getString("category") ?: "To Watch",
//                        genre = doc.getString("genre"),
//                        comments = doc.getString("comments"),
//                        rating = doc.getDouble("rating")?.toFloat() ?: 0f,
//                        id = doc.id,
//                        posterBytes = doc.getBlob("poster")?.toBytes(),
//                        isFavorite = doc.getBoolean("isFavorite") ?: (doc.getString("category") == "Top Favorites")
//                    ) to (doc.getTimestamp("createdAt")?.seconds ?: Long.MAX_VALUE)
//                }.sortedByDescending { it.second }.map { it.first }
//                onChanged()
//            }
//        }
//    }
//
//    fun getMovies(): List<MovieItem> = if (isCurrentAccount()) movies else emptyList()
//
//    private fun fields(movie: MovieItem): HashMap<String, Any?> = hashMapOf(
//        "title" to movie.title,
//        "category" to movie.category,
//        "genre" to movie.genre,
//        "comments" to movie.comments,
//        "rating" to movie.rating.toDouble(),
//        "isFavorite" to movie.isFavorite,
//        "updatedAt" to FieldValue.serverTimestamp()
//    )
//
//    private fun prepareNewMovie(movie: MovieItem): Task<HashMap<String, Any?>> =
//        Tasks.call(imageExecutor, Callable {
//            val bytes = movie.posterBytes ?: movie.imageUri?.let { compressPoster(Uri.parse(it)) }
//            fields(movie).apply {
//                put("poster", bytes?.let { Blob.fromBytes(it) })
//                put("createdAt", FieldValue.serverTimestamp())
//            }
//        })
//
//    fun saveMovie(movie: MovieItem): Task<Void> {
//        val ref = collection ?: return Tasks.forException(signedOutError())
//        if (!isCurrentAccount()) return Tasks.forException(signedOutError())
//        return prepareNewMovie(movie).continueWithTask { task ->
//            if (!isCurrentAccount()) return@continueWithTask Tasks.forException<Void>(signedOutError())
//            if (!task.isSuccessful) return@continueWithTask Tasks.forException<Void>(task.exception ?: IOException("Could not prepare movie."))
//            ref.document(movie.id).set(task.result)
//        }
//    }
//
//    // Updating watch status must not replace the stored poster or creation date.
//    fun updateMovie(movie: MovieItem): Task<Void> {
//        val ref = collection ?: return Tasks.forException(signedOutError())
//        if (!isCurrentAccount()) return Tasks.forException(signedOutError())
//        return ref.document(movie.id).update(fields(movie).apply { remove("isFavorite") })
//    }
//
//    fun deleteMovie(movieId: String): Task<Void> {
//        val ref = collection ?: return Tasks.forException(signedOutError())
//        if (!isCurrentAccount()) return Tasks.forException(signedOutError())
//        return ref.document(movieId).delete().addOnSuccessListener {
//            // Remove deleted IDs from local search history and pending legacy imports.
//            prefs?.let { p ->
//                p.edit().putString("recent_searches", JSONArray(recentIds().filter { it != movieId }).toString()).apply()
//                if (p.contains("movies")) {
//                    val old = JSONArray(p.getString("movies", "[]") ?: "[]")
//                    val kept = JSONArray()
//                    for (i in 0 until old.length()) {
//                        val item = old.optJSONObject(i) ?: continue
//                        if (item.optString("id") != movieId) kept.put(item)
//                    }
//                    p.edit().putString("movies", kept.toString()).apply()
//                }
//            }
//        }
//    }
//
//    fun setFavorite(movieId: String, favorite: Boolean): Task<Void> {
//        val ref = collection ?: return Tasks.forException(signedOutError())
//        if (!isCurrentAccount()) return Tasks.forException(signedOutError())
//        return ref.document(movieId).update(mapOf("isFavorite" to favorite, "updatedAt" to FieldValue.serverTimestamp()))
//    }
//
//    // Resize and compress custom posters well below Firestore's 1 MiB document limit.
//    private fun compressPoster(uri: Uri): ByteArray {
//        val resolver = appContext.contentResolver
//        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
//        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
//        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Cannot read movie poster.")
//        var sample = 1
//        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1200) sample *= 2
//        val options = BitmapFactory.Options().apply { inSampleSize = sample }
//        val original = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
//            ?: throw IOException("Cannot decode movie poster.")
//        val scale = minOf(1f, 600f / maxOf(original.width, original.height))
//        val bitmap = if (scale < 1f) Bitmap.createScaledBitmap(original,
//            maxOf(1, (original.width * scale).toInt()), maxOf(1, (original.height * scale).toInt()), true) else original
//        try {
//            for (quality in listOf(85, 65, 45, 25)) {
//                val output = ByteArrayOutputStream()
//                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)) throw IOException("Could not compress poster.")
//                if (output.size() <= 300 * 1024) return output.toByteArray()
//            }
//            throw IOException("Poster is too large. Choose another image.")
//        } finally {
//            if (bitmap !== original) bitmap.recycle()
//            original.recycle()
//        }
//    }
//
//    // Import movies from the earlier SharedPreferences version without replacing
//    // a newer cloud copy. Retain local records until all imports are confirmed.
//    fun migrateLocalMovies(onError: (Exception) -> Unit) {
//        val ref = collection ?: return
//        val localPrefs = prefs ?: return
//        if (!isCurrentAccount() || !localPrefs.contains("movies")) return
//        val legacy = try {
//            val array = JSONArray(localPrefs.getString("movies", "[]") ?: "[]")
//            (0 until array.length()).map { index ->
//                val item = array.getJSONObject(index)
//                MovieItem(
//                    title = item.getString("title"),
//                    category = if (item.getString("category") == "Top Favorites") "Watched" else item.getString("category"),
//                    imageUri = item.optString("imageUri").takeIf { it.isNotEmpty() },
//                    genre = item.optString("genre").takeIf { it.isNotEmpty() },
//                    comments = item.optString("comments").takeIf { it.isNotEmpty() },
//                    rating = item.optDouble("rating", 0.0).toFloat(),
//                    id = item.getString("id"),
//                    isFavorite = item.getString("category") == "Top Favorites"
//                )
//            }
//        } catch (e: Exception) {
//            onError(e)
//            return
//        }
//        if (legacy.isEmpty()) {
//            localPrefs.edit().remove("movies").apply()
//            return
//        }
//        val imports = legacy.map { movie ->
//            prepareNewMovie(movie).continueWithTask { task ->
//                if (!isCurrentAccount()) return@continueWithTask Tasks.forException<Boolean>(signedOutError())
//                if (!task.isSuccessful) return@continueWithTask Tasks.forException<Boolean>(task.exception ?: IOException("Could not import movie."))
//                val data = task.result
//                val doc = ref.document(movie.id)
//                db.runTransaction { transaction ->
//                    if (!transaction.get(doc).exists()) transaction.set(doc, data)
//                    true
//                }
//            }
//        }
//        Tasks.whenAll(imports).addOnSuccessListener {
//            localPrefs.edit().remove("movies").apply()
//        }.addOnFailureListener { onError(it) }
//    }
//
//    private fun recentIds(): List<String> {
//        val array = JSONArray(prefs?.getString("recent_searches", "[]") ?: "[]")
//        return (0 until array.length()).map { array.getString(it) }
//    }
//
//    fun getRecentMovies(): List<MovieItem> {
//        val moviesById = getMovies().associateBy { it.id }
//        return recentIds().mapNotNull { moviesById[it] }.take(5)
//    }
//
//    fun recordSearch(movie: MovieItem) {
//        if (!isCurrentAccount()) return
//        val ids = (listOf(movie.id) + recentIds().filter { it != movie.id }).take(5)
//        prefs?.edit()?.putString("recent_searches", JSONArray(ids).toString())?.apply()
//    }
//}


package com.example.login

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import org.json.JSONArray
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.Callable
import java.util.concurrent.Executors

// Each instance is scoped to the signed-in Firebase account.
class MovieStore(context: Context) {
    private val appContext = context.applicationContext
    private val auth = FirebaseAuth.getInstance()
    private val uid = auth.currentUser?.uid
    private val db = FirebaseFirestore.getInstance()
    private val collection = uid?.let { db.collection("users").document(it).collection("movies") }
    private val prefs = uid?.let { appContext.getSharedPreferences("smubi_movies_$it", Context.MODE_PRIVATE) }
    private var movies: List<MovieItem> = emptyList()

    companion object {
        private val imageExecutor = Executors.newSingleThreadExecutor()
    }

    private fun isCurrentAccount() = uid != null && auth.currentUser?.uid == uid
    private fun signedOutError() = IllegalStateException("Please sign in again.")

    fun observeMovies(onChanged: () -> Unit, onError: (Exception) -> Unit): ListenerRegistration? {
        val ref = collection
        if (ref == null || !isCurrentAccount()) {
            onError(signedOutError())
            return null
        }
        return ref.addSnapshotListener { snapshot, error ->
            if (!isCurrentAccount()) {
                movies = emptyList()
                onChanged()
            } else if (error != null) {
                onError(error)
            } else if (snapshot != null) {
                movies = snapshot.documents.mapNotNull { doc ->
                    val title = doc.getString("title") ?: return@mapNotNull null
                    MovieItem(
                        title = title,
                        category = if (doc.getString("category") == "Top Favorites") "Watched" else doc.getString("category") ?: "To Watch",
                        genre = doc.getString("genre"),
                        comments = doc.getString("comments"),
                        rating = doc.getDouble("rating")?.toFloat() ?: 0f,
                        id = doc.id,
                        posterBytes = doc.getBlob("poster")?.toBytes(),
                        isFavorite = doc.getBoolean("isFavorite") ?: (doc.getString("category") == "Top Favorites")
                    ) to (doc.getTimestamp("createdAt")?.seconds ?: Long.MAX_VALUE)
                }.sortedByDescending { it.second }.map { it.first }
                onChanged()
            }
        }
    }

    fun getMovies(): List<MovieItem> = if (isCurrentAccount()) movies else emptyList()

    private fun fields(movie: MovieItem): HashMap<String, Any?> = hashMapOf(
        "title" to movie.title,
        "category" to movie.category,
        "genre" to movie.genre,
        "comments" to movie.comments,
        "rating" to movie.rating.toDouble(),
        "isFavorite" to movie.isFavorite,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun prepareNewMovie(movie: MovieItem): Task<HashMap<String, Any?>> =
        Tasks.call(imageExecutor, Callable {
            val bytes = movie.posterBytes ?: movie.imageUri?.let { compressPoster(Uri.parse(it)) }
            fields(movie).apply {
                put("poster", bytes?.let { Blob.fromBytes(it) })
                put("createdAt", FieldValue.serverTimestamp())
            }
        })

    fun saveMovie(movie: MovieItem): Task<Void> {
        val ref = collection ?: return Tasks.forException(signedOutError())
        if (!isCurrentAccount()) return Tasks.forException(signedOutError())
        return prepareNewMovie(movie).continueWithTask { task ->
            if (!isCurrentAccount()) return@continueWithTask Tasks.forException<Void>(signedOutError())
            if (!task.isSuccessful) return@continueWithTask Tasks.forException<Void>(task.exception ?: IOException("Could not prepare movie."))
            ref.document(movie.id).set(task.result)
        }
    }

    // Updating watch status must not replace the stored poster or creation date.
    fun updateMovie(movie: MovieItem): Task<Void> {
        val ref = collection ?: return Tasks.forException(signedOutError())
        if (!isCurrentAccount()) return Tasks.forException(signedOutError())
        return ref.document(movie.id).update(fields(movie).apply { remove("isFavorite") })
    }

    fun findDuplicate(title: String): Task<Boolean> {
        val ref = collection ?: return Tasks.forException(signedOutError())
        if (!isCurrentAccount()) return Tasks.forException(signedOutError())
        fun normalized(value: String) = value.trim().replace(Regex("\\s+"), " ").lowercase(java.util.Locale.ROOT)
        return ref.get(com.google.firebase.firestore.Source.SERVER).continueWith { task ->
            if (!isCurrentAccount()) throw signedOutError()
            if (!task.isSuccessful) throw task.exception ?: IOException("Could not check library.")
            task.result.documents.any { normalized(it.getString("title").orEmpty()) == normalized(title) }
        }
    }

    fun clearRecent() { if (isCurrentAccount()) prefs?.edit()?.remove("recent_searches")?.apply() }

    fun removeWithBackup(movieId: String): Task<Map<String, Any>> {
        val ref = collection ?: return Tasks.forException(signedOutError())
        if (!isCurrentAccount()) return Tasks.forException(signedOutError())
        val doc = ref.document(movieId)
        return db.runTransaction { tx ->
            if (!isCurrentAccount()) throw signedOutError()
            val data = tx.get(doc).data ?: throw IllegalStateException("Movie no longer exists.")
            tx.delete(doc)
            data
        }.addOnSuccessListener {
            // Also prevent deleted movies in the old local library from being imported again.
            prefs?.let { p ->
                p.edit().putString("recent_searches", JSONArray(recentIds().filter { it != movieId }).toString()).apply()
                if (p.contains("movies")) {
                    val old = JSONArray(p.getString("movies", "[]") ?: "[]")
                    val kept = JSONArray()
                    for (i in 0 until old.length()) {
                        val item = old.optJSONObject(i) ?: continue
                        if (item.optString("id") != movieId) kept.put(item)
                    }
                    p.edit().putString("movies", kept.toString()).apply()
                }
            }
        }
    }

    fun restoreMovie(movieId: String, data: Map<String, Any>): Task<Void> {
        val ref = collection ?: return Tasks.forException(signedOutError())
        if (!isCurrentAccount()) return Tasks.forException(signedOutError())
        val doc = ref.document(movieId)
        return db.runTransaction<Void> { tx ->
            if (!isCurrentAccount()) throw signedOutError()
            if (tx.get(doc).exists()) throw IllegalStateException("Movie already exists.")
            tx.set(doc, data)
            null
        }
    }

    fun deleteMovie(movieId: String): Task<Void> {
        val ref = collection ?: return Tasks.forException(signedOutError())
        if (!isCurrentAccount()) return Tasks.forException(signedOutError())
        return ref.document(movieId).delete().addOnSuccessListener {
            // Remove deleted IDs from local search history and pending legacy imports.
            prefs?.let { p ->
                p.edit().putString("recent_searches", JSONArray(recentIds().filter { it != movieId }).toString()).apply()
                if (p.contains("movies")) {
                    val old = JSONArray(p.getString("movies", "[]") ?: "[]")
                    val kept = JSONArray()
                    for (i in 0 until old.length()) {
                        val item = old.optJSONObject(i) ?: continue
                        if (item.optString("id") != movieId) kept.put(item)
                    }
                    p.edit().putString("movies", kept.toString()).apply()
                }
            }
        }
    }

    fun setFavorite(movieId: String, favorite: Boolean): Task<Void> {
        val ref = collection ?: return Tasks.forException(signedOutError())
        if (!isCurrentAccount()) return Tasks.forException(signedOutError())
        return ref.document(movieId).update(mapOf("isFavorite" to favorite, "updatedAt" to FieldValue.serverTimestamp()))
    }

    // Resize and compress custom posters well below Firestore's 1 MiB document limit.
    private fun compressPoster(uri: Uri): ByteArray {
        val resolver = appContext.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Cannot read movie poster.")
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1200) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val original = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IOException("Cannot decode movie poster.")
        val scale = minOf(1f, 600f / maxOf(original.width, original.height))
        val bitmap = if (scale < 1f) Bitmap.createScaledBitmap(original,
            maxOf(1, (original.width * scale).toInt()), maxOf(1, (original.height * scale).toInt()), true) else original
        try {
            for (quality in listOf(85, 65, 45, 25)) {
                val output = ByteArrayOutputStream()
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)) throw IOException("Could not compress poster.")
                if (output.size() <= 300 * 1024) return output.toByteArray()
            }
            throw IOException("Poster is too large. Choose another image.")
        } finally {
            if (bitmap !== original) bitmap.recycle()
            original.recycle()
        }
    }

    // Import movies from the earlier SharedPreferences version without replacing
    // a newer cloud copy. Retain local records until all imports are confirmed.
    fun migrateLocalMovies(onError: (Exception) -> Unit) {
        val ref = collection ?: return
        val localPrefs = prefs ?: return
        if (!isCurrentAccount() || !localPrefs.contains("movies")) return
        val legacy = try {
            val array = JSONArray(localPrefs.getString("movies", "[]") ?: "[]")
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                MovieItem(
                    title = item.getString("title"),
                    category = if (item.getString("category") == "Top Favorites") "Watched" else item.getString("category"),
                    imageUri = item.optString("imageUri").takeIf { it.isNotEmpty() },
                    genre = item.optString("genre").takeIf { it.isNotEmpty() },
                    comments = item.optString("comments").takeIf { it.isNotEmpty() },
                    rating = item.optDouble("rating", 0.0).toFloat(),
                    id = item.getString("id"),
                    isFavorite = item.getString("category") == "Top Favorites"
                )
            }
        } catch (e: Exception) {
            onError(e)
            return
        }
        if (legacy.isEmpty()) {
            localPrefs.edit().remove("movies").apply()
            return
        }
        val imports = legacy.map { movie ->
            prepareNewMovie(movie).continueWithTask { task ->
                if (!isCurrentAccount()) return@continueWithTask Tasks.forException<Boolean>(signedOutError())
                if (!task.isSuccessful) return@continueWithTask Tasks.forException<Boolean>(task.exception ?: IOException("Could not import movie."))
                val data = task.result
                val doc = ref.document(movie.id)
                db.runTransaction { transaction ->
                    if (!transaction.get(doc).exists()) transaction.set(doc, data)
                    true
                }
            }
        }
        Tasks.whenAll(imports).addOnSuccessListener {
            localPrefs.edit().remove("movies").apply()
        }.addOnFailureListener { onError(it) }
    }

    private fun recentIds(): List<String> {
        val array = JSONArray(prefs?.getString("recent_searches", "[]") ?: "[]")
        return (0 until array.length()).map { array.getString(it) }
    }

    fun getRecentMovies(): List<MovieItem> {
        val moviesById = getMovies().associateBy { it.id }
        return recentIds().mapNotNull { moviesById[it] }.take(5)
    }

    fun recordSearch(movie: MovieItem) {
        if (!isCurrentAccount()) return
        val ids = (listOf(movie.id) + recentIds().filter { it != movie.id }).take(5)
        prefs?.edit()?.putString("recent_searches", JSONArray(ids).toString())?.apply()
    }
}
