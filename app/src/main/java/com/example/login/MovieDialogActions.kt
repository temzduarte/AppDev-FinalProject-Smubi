//package com.example.login
//
//import android.content.Context
//import android.view.View
//import android.widget.ImageButton
//import android.widget.Toast
//import androidx.appcompat.app.AlertDialog
//
//internal fun confirmMovieRemoval(context: Context, store: MovieStore, movie: MovieItem, details: AlertDialog) {
//    val confirmation = AlertDialog.Builder(context)
//        .setTitle("Remove from library?")
//        .setMessage("Remove \"${movie.title}\" from your library? This also removes its rating, comments and favorite status.")
//        .setNegativeButton("Cancel", null)
//        .setPositiveButton("Remove", null)
//        .create()
//    confirmation.show()
//    confirmation.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
//        confirmation.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
//        confirmation.getButton(AlertDialog.BUTTON_NEGATIVE).isEnabled = false
//        confirmation.setCancelable(false)
//        store.deleteMovie(movie.id).addOnSuccessListener {
//            confirmation.dismiss()
//            details.dismiss()
//            Toast.makeText(context.applicationContext, "Movie removed.", Toast.LENGTH_SHORT).show()
//        }.addOnFailureListener { e ->
//            confirmation.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = true
//            confirmation.getButton(AlertDialog.BUTTON_NEGATIVE).isEnabled = true
//            confirmation.setCancelable(true)
//            Toast.makeText(context.applicationContext, "Remove failed: ${e.message}", Toast.LENGTH_LONG).show()
//        }
//    }
//}
//
//internal fun bindMovieDetailActions(root: View, dialog: AlertDialog, store: MovieStore, movie: MovieItem) {
//    val remove = root.findViewById<ImageButton>(R.id.btnRemoveMovie)
//    val heart = root.findViewById<ImageButton>(R.id.btnFavoriteMovie)
//    remove.setOnClickListener { confirmMovieRemoval(root.context, store, movie, dialog) }
//    heart.visibility = if (movie.category == "Watched") View.VISIBLE else View.GONE
//    var favorite = movie.isFavorite
//    fun refreshHeart() {
//        heart.setImageResource(if (favorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_outline)
//        heart.contentDescription = if (favorite) "Remove from favorites" else "Add to favorites"
//    }
//    refreshHeart()
//    heart.setOnClickListener {
//        val next = !favorite
//        heart.isEnabled = false
//        store.setFavorite(movie.id, next).addOnSuccessListener {
//            favorite = next
//            refreshHeart()
//            heart.isEnabled = true
//            Toast.makeText(root.context.applicationContext, if (favorite) "Added to Favorites" else "Removed from Favorites", Toast.LENGTH_SHORT).show()
//        }.addOnFailureListener { e ->
//            heart.isEnabled = true
//            Toast.makeText(root.context.applicationContext, "Favorite update failed: ${e.message}", Toast.LENGTH_LONG).show()
//        }
//    }
//}

//
//package com.example.login
//
//import android.content.Context
//import android.view.LayoutInflater
//import android.view.View
//import android.widget.Button
//import android.widget.TextView
//import android.widget.ImageButton
//import android.widget.Toast
//import androidx.appcompat.app.AlertDialog
//
//internal fun confirmMovieRemoval(context: Context, store: MovieStore, movie: MovieItem, details: AlertDialog) {
//    val root = LayoutInflater.from(context).inflate(R.layout.dialog_remove_movie, null)
//    val cancel = root.findViewById<Button>(R.id.btnCancelMovieRemoval)
//    val remove = root.findViewById<Button>(R.id.btnConfirmMovieRemoval)
//    root.findViewById<TextView>(R.id.tvRemoveMovieMessage).text =
//        "Remove \"${movie.title}\" from your library? Its rating, comments and favorite status will also be removed."
//
//    val confirmation = AlertDialog.Builder(context).setView(root).create()
//    confirmation.setCanceledOnTouchOutside(false)
//    cancel.setOnClickListener { confirmation.dismiss() }
//    remove.setOnClickListener {
//        remove.isEnabled = false
//        cancel.isEnabled = false
//        confirmation.setCancelable(false)
//        store.deleteMovie(movie.id).addOnSuccessListener {
//            confirmation.dismiss()
//            details.dismiss()
//            Toast.makeText(context.applicationContext, "Movie removed.", Toast.LENGTH_SHORT).show()
//        }.addOnFailureListener { e ->
//            remove.isEnabled = true
//            cancel.isEnabled = true
//            confirmation.setCancelable(true)
//            Toast.makeText(context.applicationContext, "Remove failed: ${e.message}", Toast.LENGTH_LONG).show()
//        }
//    }
//    confirmation.show()
//    confirmation.window?.setBackgroundDrawableResource(android.R.color.transparent)
//}
//
//internal fun bindMovieDetailActions(root: View, dialog: AlertDialog, store: MovieStore, movie: MovieItem) {
//    val remove = root.findViewById<ImageButton>(R.id.btnRemoveMovie)
//    val heart = root.findViewById<ImageButton>(R.id.btnFavoriteMovie)
//    remove.setOnClickListener { confirmMovieRemoval(root.context, store, movie, dialog) }
//    heart.visibility = if (movie.category == "Watched") View.VISIBLE else View.GONE
//    var favorite = movie.isFavorite
//    fun refreshHeart() {
//        heart.setImageResource(if (favorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_outline)
//        heart.contentDescription = if (favorite) "Remove from favorites" else "Add to favorites"
//    }
//    refreshHeart()
//    heart.setOnClickListener {
//        val next = !favorite
//        heart.isEnabled = false
//        store.setFavorite(movie.id, next).addOnSuccessListener {
//            favorite = next
//            refreshHeart()
//            heart.isEnabled = true
//            Toast.makeText(root.context.applicationContext, if (favorite) "Added to Favorites" else "Removed from Favorites", Toast.LENGTH_SHORT).show()
//        }.addOnFailureListener { e ->
//            heart.isEnabled = true
//            Toast.makeText(root.context.applicationContext, "Favorite update failed: ${e.message}", Toast.LENGTH_LONG).show()
//        }
//    }
//}


package com.example.login

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

internal fun confirmMovieRemoval(context: Context, store: MovieStore, movie: MovieItem, details: AlertDialog) {
    val root = LayoutInflater.from(context).inflate(R.layout.dialog_remove_movie, null)
    val cancel = root.findViewById<Button>(R.id.btnCancelMovieRemoval)
    val remove = root.findViewById<Button>(R.id.btnConfirmMovieRemoval)
    root.findViewById<TextView>(R.id.tvRemoveMovieMessage).text =
        "Remove \"${movie.title}\" from your library? Its rating, comments and favorite status will also be removed."

    val confirmation = AlertDialog.Builder(context).setView(root).create()
    confirmation.setCanceledOnTouchOutside(false)
    cancel.setOnClickListener { confirmation.dismiss() }
    remove.setOnClickListener {
        remove.isEnabled = false
        cancel.isEnabled = false
        confirmation.setCancelable(false)
        store.removeWithBackup(movie.id).addOnSuccessListener { backup ->
            confirmation.dismiss()
            details.dismiss()
            showMovieSnackbar(context, "Movie removed", "Undo") {
                store.restoreMovie(movie.id, backup).addOnSuccessListener {
                    showMovieSnackbar(context, "Movie restored")
                }.addOnFailureListener { e -> showMovieSnackbar(context, "Could not restore: ${e.message}") }
            }
        }.addOnFailureListener { e ->
            remove.isEnabled = true
            cancel.isEnabled = true
            confirmation.setCancelable(true)
            Toast.makeText(context.applicationContext, "Remove failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    confirmation.show()
    confirmation.window?.setBackgroundDrawableResource(android.R.color.transparent)
}

internal fun bindMovieDetailActions(root: View, dialog: AlertDialog, store: MovieStore, movie: MovieItem) {
    val remove = root.findViewById<ImageButton>(R.id.btnRemoveMovie)
    val heart = root.findViewById<ImageButton>(R.id.btnFavoriteMovie)
    remove.setOnClickListener { confirmMovieRemoval(root.context, store, movie, dialog) }
    heart.visibility = if (movie.category == "Watched") View.VISIBLE else View.GONE
    var favorite = movie.isFavorite
    fun refreshHeart() {
        heart.setImageResource(if (favorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_outline)
        heart.contentDescription = if (favorite) "Remove from favorites" else "Add to favorites"
    }
    refreshHeart()
    heart.setOnClickListener {
        val next = !favorite
        heart.isEnabled = false
        store.setFavorite(movie.id, next).addOnSuccessListener {
            favorite = next
            refreshHeart()
            heart.isEnabled = true
            Toast.makeText(root.context.applicationContext, if (favorite) "Added to Favorites" else "Removed from Favorites", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener { e ->
            heart.isEnabled = true
            Toast.makeText(root.context.applicationContext, "Favorite update failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

internal fun showMovieSnackbar(context: Context, message: String, action: String? = null, onAction: () -> Unit = {}) {
    var current = context
    while (current is android.content.ContextWrapper && current !is android.app.Activity) {
        current = current.baseContext
    }
    val activity = current as? android.app.Activity ?: return
    if (activity.isFinishing || activity.isDestroyed) return
    val anchor = activity.findViewById<View>(android.R.id.content) ?: return
    val bar = com.google.android.material.snackbar.Snackbar.make(anchor, message, com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
    activity.findViewById<View>(R.id.bottomNavInclude)?.let { bar.setAnchorView(it) }
    bar.setBackgroundTint(android.graphics.Color.parseColor("#333333"))
    bar.setTextColor(android.graphics.Color.WHITE)
    bar.setActionTextColor(android.graphics.Color.parseColor("#F0D6A0"))
    if (action != null) { bar.duration = 8000; bar.setAction(action) { onAction() } }
    bar.show()
}
