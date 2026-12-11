package com.example.login

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

// Reusable remove confirmation para sa movie dialogs.
internal fun confirmMovieRemoval(context: Context, store: MovieStore, movie: MovieItem, details: AlertDialog) {
    val root = LayoutInflater.from(context).inflate(R.layout.dialog_remove_movie, null)
    val cancel = root.findViewById<Button>(R.id.btnCancelMovieRemoval)
    val remove = root.findViewById<Button>(R.id.btnConfirmMovieRemoval)
    root.findViewById<TextView>(R.id.tvRemoveMovieMessage).text =
        "Remove \"${movie.title}\" from your library? Its rating, comments and favorite status will also be removed."

    val confirmation = AlertDialog.Builder(context).setView(root).create()
    confirmation.setCanceledOnTouchOutside(false)
    cancel.setOnClickListener { confirmation.dismiss() }
    // Disable buttons habang nagde-delete.
    remove.setOnClickListener {
        remove.isEnabled = false
        cancel.isEnabled = false
        confirmation.setCancelable(false)
        // Keep a backup para pwede i-undo yung deletion.
        store.removeWithBackup(movie.id).addOnSuccessListener { backup ->
            confirmation.dismiss()
            details.dismiss()
            // Undo restores the original movie data.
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

// Setup ng trash at heart buttons.
internal fun bindMovieDetailActions(root: View, dialog: AlertDialog, store: MovieStore, movie: MovieItem) {
    val remove = root.findViewById<ImageButton>(R.id.btnRemoveMovie)
    val heart = root.findViewById<ImageButton>(R.id.btnFavoriteMovie)
    remove.setOnClickListener { confirmMovieRemoval(root.context, store, movie, dialog) }
    // Heart is for watched movies only.
    heart.visibility = if (movie.category == "Watched") View.VISIBLE else View.GONE
    var favorite = movie.isFavorite
    // Palit ng heart icon depende sa favorite status.
    fun refreshHeart() {
        heart.setImageResource(if (favorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_outline)
        heart.contentDescription = if (favorite) "Remove from favorites" else "Add to favorites"
    }
    // Update favorite status sa Firestore.
    refreshHeart()
    heart.setOnClickListener {
        val next = !favorite
        heart.isEnabled = false
        store.setFavorite(movie.id, next).addOnSuccessListener {
            favorite = next
            refreshHeart()
            heart.isEnabled = true
            Toast.makeText(root.context.applicationContext, if (favorite) "Added to Favorites" else "Removed from Favorites", Toast.LENGTH_SHORT).show()
            // Enable ulit yung heart kung failed ang update.
        }.addOnFailureListener { e ->
            heart.isEnabled = true
            Toast.makeText(root.context.applicationContext, "Favorite update failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

// Reusable Snackbar para sa action feedback.
internal fun showMovieSnackbar(context: Context, message: String, action: String? = null, onAction: () -> Unit = {}) {
    var current = context
    while (current is android.content.ContextWrapper && current !is android.app.Activity) {
        current = current.baseContext
    }
    // Find yung activity na paglalagyan ng Snackbar.
    val activity = current as? android.app.Activity ?: return
    if (activity.isFinishing || activity.isDestroyed) return
    val anchor = activity.findViewById<View>(android.R.id.content) ?: return
    val bar = com.google.android.material.snackbar.Snackbar.make(anchor, message, com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
    // Anchor above the nav bar kung meron.
    activity.findViewById<View>(R.id.bottomNavInclude)?.let { bar.setAnchorView(it) }
    bar.setBackgroundTint(android.graphics.Color.parseColor("#333333"))
    bar.setTextColor(android.graphics.Color.WHITE)
    bar.setActionTextColor(android.graphics.Color.parseColor("#F0D6A0"))
    // Give the user 8 seconds to Undo.
    if (action != null) { bar.duration = 8000; bar.setAction(action) { onAction() } }
    bar.show()
}
