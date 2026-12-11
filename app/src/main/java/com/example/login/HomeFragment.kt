package com.example.login

import android.app.Activity
import android.content.Intent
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
import com.google.firebase.firestore.ListenerRegistration

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var store: MovieStore
    private var movieListener: ListenerRegistration? = null

    private lateinit var addMovieLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Check kung successful yung add movie screen.
        addMovieLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                context?.let { showMovieSnackbar(it, "Movie saved") }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        refreshWelcome()

        // Pang-See All ng bawat movie category.
        val sections = listOf(
            Triple(R.id.tvSeeWatched, "Watched", R.id.tvEmptyWatched),
            Triple(R.id.tvSeeWatchlist, "To Watch", R.id.tvEmptyWatchlist),
            Triple(R.id.tvSeeFavorites, "Favorites", R.id.tvEmptyFavorites)
        )
        sections.forEach { (see, filter, _) ->
            view.findViewById<View>(see).setOnClickListener { (activity as? HomeActivity)?.openLibrary(filter) }
        }
        // Listen sa Firestore para auto-update yung movie cards.
        store = MovieStore(requireContext())
        movieListener = store.observeMovies(
            onChanged = { renderMovies() },
            onError = { e -> this.view?.findViewById<TextView>(R.id.tvEmptyWatched)?.apply {
                visibility = View.VISIBLE; text = "Could not load movies. Check your connection and reopen Home."
            } }
        )
        // Import old local movies kung meron pa.
        store.migrateLocalMovies { e ->
            context?.let { Toast.makeText(it, "Local movie import incomplete: ${e.message}", Toast.LENGTH_LONG).show() }
        }

        // Style ng plus icon at Add movie label.
        listOf(R.id.btnAddToWatch, R.id.btnToRateComment).forEach { id ->
            view.findViewById<Button>(id)?.apply {
                val label = android.text.SpannableString("+\nAdd movie")
                label.setSpan(android.text.style.AbsoluteSizeSpan(48, true), 0, 1, 0)
                text = label
                isAllCaps = false
                contentDescription = if (id == R.id.btnAddToWatch) "Add to watchlist" else "Add watched movie"
            }
        }
        // Open yung form para mag-add sa watchlist.
        view.findViewById<Button>(R.id.btnAddToWatch)?.setOnClickListener {
            openAddMovieScreen("To Watch")
        }

        // Open yung form para sa watched movie.
        view.findViewById<View>(R.id.btnToRateComment)?.setOnClickListener {
            openRateCommentScreen("Watched")
        }
    }

    // Refresh yung greeting pag bumalik sa Home.
    override fun onResume() {
        super.onResume()
        refreshWelcome()
        FirebaseAuth.getInstance().currentUser?.reload()?.addOnSuccessListener { refreshWelcome() }
    }

    private fun refreshWelcome() {
        val name = FirebaseAuth.getInstance().currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "User"
        view?.findViewById<TextView>(R.id.tvWelcome)?.text = "Hello, $name!"
    }

    // Remove listener para walang updates sa destroyed view.
    override fun onDestroyView() {
        movieListener?.remove()
        movieListener = null
        super.onDestroyView()
    }

    private fun renderMovies() {
        val root = view ?: return
        // Keep the original + buttons and replace only the movie cards.
        listOf(R.id.llRecentlyWatchedContainer, R.id.llToWatchContainer, R.id.llFavoritesContainer).forEach { id ->
            val container = root.findViewById<LinearLayout>(id)
            for (i in container.childCount - 1 downTo 0) {
                val child = container.getChildAt(i)
                if (child.id != R.id.btnToRateComment && child.id != R.id.btnAddToWatch) container.removeViewAt(i)
            }
        }
        // Count ng movies per section.
        val movies = store.getMovies()
        val watched = movies.count { it.category == "Watched" }
        val toWatch = movies.count { it.category == "To Watch" }
        val favorites = movies.count { it.category == "Watched" && it.isFavorite }
        root.findViewById<TextView>(R.id.tvRecentlyWatched).text = "Recently Watched ($watched)"
        root.findViewById<TextView>(R.id.tvToWatch).text = "To Watch ($toWatch)"
        root.findViewById<TextView>(R.id.tvFavorites).text = "Favorites ($favorites)"
        // Show guide kung walang laman yung section.
        listOf(Triple(R.id.tvEmptyWatched, watched, "Add a watched movie using the + button."),
            Triple(R.id.tvEmptyWatchlist, toWatch, "Add a movie you want to watch."),
            Triple(R.id.tvEmptyFavorites, favorites, "Tap the heart on a watched movie to add it here.")).forEach { (id, count, message) ->
            root.findViewById<TextView>(id).apply { text = message; visibility = if (count == 0) View.VISIBLE else View.GONE }
        }
        // Pang-shortcut papunta sa next action ng empty section.
        root.findViewById<TextView>(R.id.tvEmptyWatched).setOnClickListener { openRateCommentScreen("Watched") }
        root.findViewById<TextView>(R.id.tvEmptyWatchlist).setOnClickListener { openAddMovieScreen("To Watch") }
        root.findViewById<TextView>(R.id.tvEmptyFavorites).setOnClickListener { (activity as? HomeActivity)?.openLibrary("Watched") }
        // Favorites stay in Recently Watched din.
        movies.forEach { movie ->
            addMovieToUI(movie)
            if (movie.isFavorite && movie.category == "Watched") addMovieToUI(movie, true)
        }
    }

    // Pass yung category sa add-watchlist screen.
    private fun openAddMovieScreen(category: String) {
        val intent = Intent(requireContext(), addWatchList::class.java).apply {
            putExtra("CATEGORY", category)
        }
        addMovieLauncher.launch(intent)
    }

    // Open rating and comment form.
    private fun openRateCommentScreen(category: String) {
        val intent = Intent(requireContext(), RateCommentActivity::class.java).apply {
            putExtra("CATEGORY", category)
        }
        addMovieLauncher.launch(intent)
    }

    // Gawa ng card at pili kung saang section ilalagay.
    private fun addMovieToUI(movie: MovieItem, favoriteSection: Boolean = false) {
        val fragmentView = view ?: return
        val containerId = if (favoriteSection) R.id.llFavoritesContainer else when (movie.category) {
            "Watched" -> R.id.llRecentlyWatchedContainer
            "To Watch" -> R.id.llToWatchContainer
            else -> R.id.llFavoritesContainer
        }

        val container = fragmentView.findViewById<LinearLayout>(containerId) ?: return

        val density = resources.displayMetrics.density
        val widthPx = (120 * density).toInt()
        val heightPx = (150 * density).toInt()
        val marginPx = (10 * density).toInt()

        // Container ng poster, title, at rating.
        val card = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(widthPx, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                marginEnd = marginPx
            }
            gravity = android.view.Gravity.CENTER_HORIZONTAL
        }

        // Display yung poster with rounded corners.
        val imageView = ShapeableImageView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(widthPx, heightPx)
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = movie.title

            showMoviePoster(movie)

            shapeAppearanceModel = shapeAppearanceModel.toBuilder()
                .setAllCornerSizes(12 * density)
                .build()
        }

        // Pang-title sa ilalim ng poster.
        val titleView = TextView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = (6 * density).toInt()
            }
            text = movie.title
            textSize = 14f
            setTextColor(android.graphics.Color.parseColor("#333333"))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = android.view.Gravity.CENTER
            minLines = 2
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
        }
        card.addView(imageView)
        card.addView(titleView)
        // Show rating for watched movies only.
        if (movie.category == "Watched") card.addView(TextView(requireContext()).apply {
            text = if (movie.rating > 0f) "★ ${movie.rating}" else "Not rated"
            textSize = 13f
            setTextColor(android.graphics.Color.parseColor("#982C2C"))
            gravity = android.view.Gravity.CENTER
        })

        card.isFocusable = true
        // Open details pag pinindot yung movie card.
        card.setOnClickListener {
            openMovieDetails(requireContext(), store, movie)
        }

        // The + button is already the first child in the Home layout.
        // Append movie cards after it, preserving the movie order.
        container.addView(card)
    }

}

