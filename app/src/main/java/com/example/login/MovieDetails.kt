package com.example.login

import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog

// Pili ng dialog depende kung watched na o hindi.
internal fun openMovieDetails(context: android.content.Context, store: MovieStore, movie: MovieItem) {
    if (movie.category == "To Watch") showToWatchDialog(context, store, movie)
    else showWatchedDetailDialog(context, store, movie)
}

// Dialog para sa movies na nasa watchlist.
internal fun showToWatchDialog(context: android.content.Context, store: MovieStore, movie: MovieItem) {
    val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_done_watching, null)
    val dialog = AlertDialog.Builder(context)
        .setView(dialogView)
        .create()

    val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogMovieTitle)
    val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDialogPoster)
    val tvGenre = dialogView.findViewById<TextView>(R.id.tvDialogGenre)
    val llStepDoneWatching = dialogView.findViewById<LinearLayout>(R.id.llStepDoneWatching)
    val llStepRatingComment = dialogView.findViewById<LinearLayout>(R.id.llStepRatingComment)
    val btnDoneWatching = dialogView.findViewById<Button>(R.id.btnDoneWatching)
    val ratingBar = dialogView.findViewById<RatingBar>(R.id.dialogRatingBar)
    val etComments = dialogView.findViewById<EditText>(R.id.etDialogComments)
    val btnSave = dialogView.findViewById<Button>(R.id.btnSaveToRecentlyWatched)

    // Fill in yung existing movie info.
    tvTitle.text = movie.title
    tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"

    ivPoster.showMoviePoster(movie)

    val removeButton = dialogView.findViewById<android.widget.ImageButton>(R.id.btnRemoveToWatch)
    val closeButton = dialogView.findViewById<Button>(R.id.btnToWatchClose)
    // Check kung may unsaved rating or comment.
    fun dirty() = llStepRatingComment.visibility == View.VISIBLE &&
            (ratingBar.rating != 0f || etComments.text.isNotBlank())
    fun leave() {
        if (!btnSave.isEnabled) return
        if (dirty()) confirmDiscard(context) { dialog.dismiss() } else dialog.dismiss()
    }
    // Confirm muna kung may changes bago mag-remove.
    removeButton.setOnClickListener {
        if (!btnSave.isEnabled) return@setOnClickListener
        if (dirty()) confirmDiscard(context) { confirmMovieRemoval(context, store, movie, dialog) }
        else confirmMovieRemoval(context, store, movie, dialog)
    }
    closeButton.setOnClickListener { leave() }

    // Show rating and comment fields after Done Watching.
    btnDoneWatching.setOnClickListener {
        llStepDoneWatching.visibility = View.GONE
        llStepRatingComment.visibility = View.VISIBLE
        dialog.setCanceledOnTouchOutside(false)
        dialog.setOnKeyListener { _, keyCode, event ->
            if (keyCode == android.view.KeyEvent.KEYCODE_BACK && event.action == android.view.KeyEvent.ACTION_UP) {
                leave()
                true
            } else keyCode == android.view.KeyEvent.KEYCODE_BACK
        }
    }

    // Save as Watched gamit yung same movie ID.
    btnSave.setOnClickListener {
        val userComments = etComments.text.toString().trim()
        val updated = movie.copy(
            rating = ratingBar.rating,
            comments = if (userComments.isNotEmpty()) userComments else null,
            category = "Watched"
        )
        val appContext = context.applicationContext
        btnSave.isEnabled = false
        closeButton.isEnabled = false
        removeButton.isEnabled = false
        dialog.setCancelable(false)
        // Update the existing Firestore record.
        store.updateMovie(updated)
            .addOnSuccessListener {
                Toast.makeText(appContext, "'${movie.title}' moved to Recently Watched!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .addOnFailureListener { e ->
                btnSave.isEnabled = true
                closeButton.isEnabled = true
                removeButton.isEnabled = true
                dialog.setCancelable(true)
                Toast.makeText(appContext, "Update failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    dialog.show()
    dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
}

// Dialog para sa watched movies.
internal fun showWatchedDetailDialog(context: android.content.Context, store: MovieStore, movie: MovieItem) {
    val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_movie_detail, null)
    val dialog = AlertDialog.Builder(context)
        .setView(dialogView)
        .create()

    val tvTitle = dialogView.findViewById<TextView>(R.id.tvDetailTitle)
    val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDetailPoster)
    val tvGenre = dialogView.findViewById<TextView>(R.id.tvDetailGenre)
    val ratingBar = dialogView.findViewById<RatingBar>(R.id.detailRatingBar)
    val tvComments = dialogView.findViewById<TextView>(R.id.tvDetailComments)
    val btnClose = dialogView.findViewById<Button>(R.id.btnDetailClose)

    // Display yung saved title, genre, rating, at comments.
    tvTitle.text = movie.title
    tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"
    ratingBar.rating = movie.rating
    tvComments.text = if (!movie.comments.isNullOrEmpty()) "Comments: ${movie.comments}" else "No comments added."

    ivPoster.showMoviePoster(movie)

    // Bind the shared movie actions.
    bindMovieDetailActions(dialogView, dialog, store, movie)
    btnClose.setOnClickListener {
        dialog.dismiss()
    }

    dialog.show()
    dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
}
