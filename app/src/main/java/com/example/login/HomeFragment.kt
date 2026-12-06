package com.example.login

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.android.material.imageview.ShapeableImageView
import com.google.firebase.auth.FirebaseAuth

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var addMovieLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        addMovieLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val movie = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    result.data?.getSerializableExtra("NEW_MOVIE", MovieItem::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    result.data?.getSerializableExtra("NEW_MOVIE") as? MovieItem
                }
                movie?.let { addMovieToUI(it) }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val currentUser = FirebaseAuth.getInstance().currentUser
        val intentName = activity?.intent?.getStringExtra("DISPLAY_NAME")

        val name = when {
            !intentName.isNullOrEmpty() -> intentName
            currentUser != null && !currentUser.displayName.isNullOrEmpty() -> currentUser.displayName
            else -> "User"
        }

        view.findViewById<TextView>(R.id.tvWelcome).text = "Hello, $name!"

        view.findViewById<Button>(R.id.btnAddToWatch)?.setOnClickListener {
            openAddMovieScreen("To Watch")
        }

        view.findViewById<View>(R.id.btnToRateComment)?.setOnClickListener {
            openRateCommentScreen("Watched")
        }
    }

    private fun openAddMovieScreen(category: String) {
        val intent = Intent(requireContext(), addWatchList::class.java).apply {
            putExtra("CATEGORY", category)
        }
        addMovieLauncher.launch(intent)
    }

    private fun openRateCommentScreen(category: String) {
        val intent = Intent(requireContext(), RateCommentActivity::class.java).apply {
            putExtra("CATEGORY", category)
        }
        addMovieLauncher.launch(intent)
    }

    private fun addMovieToUI(movie: MovieItem) {
        val fragmentView = view ?: return
        val containerId = when (movie.category) {
            "Watched" -> R.id.llRecentlyWatchedContainer
            "To Watch" -> R.id.llToWatchContainer
            else -> R.id.llFavoritesContainer
        }

        val container = fragmentView.findViewById<LinearLayout>(containerId) ?: return

        val density = resources.displayMetrics.density
        val widthPx = (120 * density).toInt()
        val heightPx = (150 * density).toInt()
        val marginPx = (10 * density).toInt()

        val imageView = ShapeableImageView(requireContext()).apply {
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

            shapeAppearanceModel = shapeAppearanceModel.toBuilder()
                .setAllCornerSizes(12 * density)
                .build()
        }

        imageView.setOnClickListener {
            if (movie.category == "To Watch") {
                showToWatchDialog(movie, imageView, container)
            } else {
                showWatchedDetailDialog(movie)
            }
        }

        if (movie.category == "Watched" || movie.category == "To Watch") {
            val insertIndex = maxOf(0, container.childCount - 1)
            container.addView(imageView, insertIndex)
        } else {
            container.addView(imageView)
        }
    }

    private fun showToWatchDialog(movie: MovieItem, viewToRemove: View, sourceContainer: LinearLayout) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_done_watching, null)
        val dialog = AlertDialog.Builder(requireContext())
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

        btnDoneWatching.setOnClickListener {
            llStepDoneWatching.visibility = View.GONE
            llStepRatingComment.visibility = View.VISIBLE
        }

        btnSave.setOnClickListener {
            val userComments = etComments.text.toString().trim()
            movie.rating = ratingBar.rating
            movie.comments = if (userComments.isNotEmpty()) userComments else "Watched!"
            movie.category = "Watched"

            sourceContainer.removeView(viewToRemove)
            addMovieToUI(movie)

            Toast.makeText(requireContext(), "'${movie.title}' moved to Recently Watched!", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }

    private fun showWatchedDetailDialog(movie: MovieItem) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_movie_detail, null)
        val dialog = AlertDialog.Builder(requireContext())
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
}
