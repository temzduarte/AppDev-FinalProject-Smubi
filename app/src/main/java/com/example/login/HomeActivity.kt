package com.example.login

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.imageview.ShapeableImageView
import com.google.firebase.auth.FirebaseAuth

class HomeActivity : AppCompatActivity() {

    private lateinit var addMovieLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Register Activity Result Launcher for receiving newly added movies
        addMovieLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK && result.data != null) {
                val movie = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    result.data?.getSerializableExtra("NEW_MOVIE", MovieItem::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    result.data?.getSerializableExtra("NEW_MOVIE") as? MovieItem
                }
                movie?.let { addMovieToUI(it) }
            }
        }

        val currentUser = FirebaseAuth.getInstance().currentUser
        val intentName = intent.getStringExtra("DISPLAY_NAME")

        val name = when {
            !intentName.isNullOrEmpty() -> intentName
            currentUser != null && !currentUser.displayName.isNullOrEmpty() -> currentUser.displayName
            else -> "User"
        }

        findViewById<TextView>(R.id.tvWelcome).text = "Hello, $name!"

        // Set click listeners for '+' buttons (Note: Recently Watched has no '+' card as requested)
        findViewById<Button>(R.id.btnAddToWatch)?.setOnClickListener {
            openAddMovieScreen("To Watch")
        }

        setupNavigationBar()
    }

    private fun openAddMovieScreen(category: String) {
        val intent = Intent(this, addWatchList::class.java).apply {
            putExtra("CATEGORY", category)
        }
        addMovieLauncher.launch(intent)
    }

    private fun addMovieToUI(movie: MovieItem) {
        val containerId = when (movie.category) {
            "Watched" -> R.id.llRecentlyWatchedContainer
            "To Watch" -> R.id.llToWatchContainer
            else -> R.id.llFavoritesContainer
        }

        val container = findViewById<LinearLayout>(containerId) ?: return

        val density = resources.displayMetrics.density
        val widthPx = (120 * density).toInt()
        val heightPx = (150 * density).toInt()
        val marginPx = (10 * density).toInt()

        val imageView = ShapeableImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(widthPx, heightPx).apply {
                marginEnd = marginPx
            }
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = movie.title

            if (!movie.imageUri.isNullOrEmpty()) {
                setImageURI(Uri.parse(movie.imageUri))
            } else {
                setImageResource(R.drawable.doomsday)
            }

            // Apply 12dp rounded corners
            shapeAppearanceModel = shapeAppearanceModel.toBuilder()
                .setAllCornerSizes(12 * density)
                .build()
        }

        // Add click listener on the movie poster
        imageView.setOnClickListener {
            if (movie.category == "To Watch") {
                showToWatchDialog(movie, imageView, container)
            } else {
                showWatchedDetailDialog(movie)
            }
        }

        if (movie.category == "Watched") {
            // Recently Watched has no '+' card, add directly to end
            container.addView(imageView)
        } else {
            // Add before the '+' button at the end of the row
            val insertIndex = maxOf(0, container.childCount - 1)
            container.addView(imageView, insertIndex)
        }
    }

    private fun showToWatchDialog(movie: MovieItem, viewToRemove: View, sourceContainer: LinearLayout) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_done_watching, null)
        val dialog = AlertDialog.Builder(this)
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

        tvTitle.text = movie.title
        tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"

        if (!movie.imageUri.isNullOrEmpty()) {
            ivPoster.setImageURI(Uri.parse(movie.imageUri))
        } else {
            ivPoster.setImageResource(R.drawable.doomsday)
        }

        // Step 1: User clicks "Done Watching"
        btnDoneWatching.setOnClickListener {
            llStepDoneWatching.visibility = View.GONE
            llStepRatingComment.visibility = View.VISIBLE
        }

        // Step 2: User rates (1 to 5 stars) and adds comments, then saves to Recently Watched
        btnSave.setOnClickListener {
            val userComments = etComments.text.toString().trim()
            movie.rating = ratingBar.rating
            movie.comments = if (userComments.isNotEmpty()) userComments else "Watched!"
            movie.category = "Watched"

            // Remove from "To Watch" section
            sourceContainer.removeView(viewToRemove)

            // Add to "Recently Watched" section
            addMovieToUI(movie)

            Toast.makeText(this, "'${movie.title}' moved to Recently Watched!", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }

    private fun showWatchedDetailDialog(movie: MovieItem) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_movie_detail, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDetailTitle)
        val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDetailPoster)
        val tvGenre = dialogView.findViewById<TextView>(R.id.tvDetailGenre)
        val ratingBar = dialogView.findViewById<RatingBar>(R.id.detailRatingBar)
        val tvComments = dialogView.findViewById<TextView>(R.id.tvDetailComments)
        val btnClose = dialogView.findViewById<Button>(R.id.btnDetailClose)

        tvTitle.text = movie.title
        tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"
        ratingBar.rating = if (movie.rating > 0) movie.rating else 5.0f
        tvComments.text = if (!movie.comments.isNullOrEmpty()) "Comments: ${movie.comments}" else "No comments added."

        if (!movie.imageUri.isNullOrEmpty()) {
            ivPoster.setImageURI(Uri.parse(movie.imageUri))
        } else {
            ivPoster.setImageResource(R.drawable.doomsday)
        }

        btnClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }

    private fun setupNavigationBar() {
        val btnSearch = findViewById<ImageButton>(R.id.btnSearch)
        val btnHome = findViewById<ImageButton>(R.id.btnHome)
        val btnProfile = findViewById<ImageButton>(R.id.btnProfile)

        btnHome?.isSelected = true
        btnSearch?.isSelected = false
        btnProfile?.isSelected = false

        btnSearch?.setOnClickListener {
            btnSearch.isSelected = true
            btnHome?.isSelected = false
            btnProfile?.isSelected = false
            val intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
        }

        btnHome?.setOnClickListener {
            btnHome.isSelected = true
            btnSearch?.isSelected = false
            btnProfile?.isSelected = false
        }

        btnProfile?.setOnClickListener {
            btnProfile.isSelected = true
            btnSearch?.isSelected = false
            btnHome?.isSelected = false
        }
    }
}