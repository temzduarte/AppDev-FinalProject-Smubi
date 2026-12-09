//package com.example.login
//
//import android.os.Bundle
//import android.view.View
//import android.widget.TextView
//import androidx.fragment.app.Fragment
//import com.google.firebase.auth.FirebaseAuth
//
//class SearchFragment : Fragment(R.layout.fragment_search) {
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        val currentUser = FirebaseAuth.getInstance().currentUser
//        val intentName = activity?.intent?.getStringExtra("DISPLAY_NAME")
//
//        val name = when {
//            !intentName.isNullOrEmpty() -> intentName
//            currentUser != null && !currentUser.displayName.isNullOrEmpty() -> currentUser.displayName
//            else -> "User"
//        }
//
//        view.findViewById<TextView>(R.id.tvWelcome)?.text = "Hello, $name!"
//    }
//}

//package com.example.login
//
//import android.graphics.Color
//import android.net.Uri
//import android.os.Bundle
//import android.util.TypedValue
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.Button
//import android.widget.ImageView
//import android.widget.LinearLayout
//import android.widget.RatingBar
//import android.widget.TextView
//import androidx.appcompat.app.AlertDialog
//import androidx.appcompat.widget.SearchView
//import androidx.fragment.app.Fragment
//import com.google.android.material.card.MaterialCardView
//import com.google.android.material.imageview.ShapeableImageView
//import com.google.firebase.auth.FirebaseAuth

//class SearchFragment : Fragment(R.layout.fragment_search) {
//    private lateinit var store: MovieStore
//    private lateinit var searchView: SearchView
//    private lateinit var recentContainer: LinearLayout
//    private lateinit var resultsContainer: LinearLayout
//    private lateinit var resultsTitle: TextView
//    private lateinit var emptyMessage: TextView
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        val currentUser = FirebaseAuth.getInstance().currentUser
//        val intentName = activity?.intent?.getStringExtra("DISPLAY_NAME")
//        val name = when {
//            !intentName.isNullOrEmpty() -> intentName
//            currentUser != null && !currentUser.displayName.isNullOrEmpty() -> currentUser.displayName
//            else -> "User"
//        }
//        view.findViewById<TextView>(R.id.tvWelcome).text = "Hello, $name!"
//
//        store = MovieStore(requireContext())
//        searchView = view.findViewById(R.id.searchView)
//        recentContainer = view.findViewById(R.id.llRecentSearches)
//        resultsContainer = view.findViewById(R.id.llSearchResults)
//        resultsTitle = view.findViewById(R.id.tvSearchResults)
//        emptyMessage = view.findViewById(R.id.tvNoMovies)
//
//        renderRecent()
//        renderMovies(searchView.query.toString())
//
//        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
//            override fun onQueryTextChange(newText: String?): Boolean {
//                renderMovies(newText.orEmpty())
//                return true
//            }
//
//            override fun onQueryTextSubmit(query: String?): Boolean {
//                renderMovies(query.orEmpty())
//                searchView.clearFocus()
//                return true
//            }
//        })
//    }
//
//    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
//
//    private fun renderRecent() {
//        recentContainer.removeAllViews()
//        val recent = store.getRecentMovies()
//        if (recent.isEmpty()) {
//            recentContainer.addView(TextView(requireContext()).apply {
//                text = "No recent searches yet."
//                setTextColor(Color.parseColor("#666666"))
//                textSize = 14f
//            })
//            return
//        }
//        recent.forEach { movie ->
//            recentContainer.addView(TextView(requireContext()).apply {
//                text = movie.title
//                textSize = 16f
//                setTextColor(Color.parseColor("#333333"))
//                setPadding(dp(8), dp(10), dp(8), dp(10))
//                val ripple = TypedValue()
//                context.theme.resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)
//                if (ripple.resourceId != 0) setBackgroundResource(ripple.resourceId)
//                setOnClickListener { openMovie(movie) }
//            })
//        }
//    }
//
//    private fun renderMovies(query: String) {
//        val keyword = query.trim()
//        val movies = store.getMovies().filter { it.title.contains(keyword, ignoreCase = true) }
//        resultsTitle.text = if (keyword.isEmpty()) "Movies" else "Search Results (${movies.size})"
//        resultsContainer.removeAllViews()
//        emptyMessage.visibility = if (movies.isEmpty()) View.VISIBLE else View.GONE
//        emptyMessage.text = if (keyword.isEmpty()) "Add movies from Home to get started."
//        else "No matching movies found."
//
//        // Two movie cards per row, with a scrollable result area.
//        movies.chunked(2).forEach { pair ->
//            val row = LinearLayout(requireContext()).apply {
//                orientation = LinearLayout.HORIZONTAL
//                layoutParams = LinearLayout.LayoutParams(-1, -2)
//            }
//            pair.forEach { movie -> row.addView(createMovieCard(movie)) }
//            if (pair.size == 1) {
//                row.addView(View(requireContext()), LinearLayout.LayoutParams(0, 1, 1f).apply {
//                    setMargins(dp(5), 0, dp(5), 0)
//                })
//            }
//            resultsContainer.addView(row)
//        }
//    }
//
//    private fun createMovieCard(movie: MovieItem): View {
//        val card = MaterialCardView(requireContext()).apply {
//            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
//                setMargins(dp(5), dp(5), dp(5), dp(10))
//            }
//            radius = dp(12).toFloat()
//            cardElevation = dp(2).toFloat()
//            setCardBackgroundColor(Color.parseColor("#F8F5EB"))
//            strokeWidth = 0
//            isClickable = true
//            isFocusable = true
//        }
//        val content = LinearLayout(requireContext()).apply {
//            orientation = LinearLayout.VERTICAL
//            setPadding(dp(8), dp(8), dp(8), dp(10))
//        }
//        val poster = ShapeableImageView(requireContext()).apply {
//            layoutParams = LinearLayout.LayoutParams(-1, dp(150))
//            scaleType = ImageView.ScaleType.CENTER_CROP
//            shapeAppearanceModel = shapeAppearanceModel.toBuilder().setAllCornerSizes(dp(8).toFloat()).build()
//            contentDescription = movie.title
//        }
//        setPoster(poster, movie)
//        val title = TextView(requireContext()).apply {
//            text = movie.title
//            textSize = 15f
//            setTextColor(Color.parseColor("#333333"))
//            setTypeface(typeface, android.graphics.Typeface.BOLD)
//            setPadding(0, dp(8), 0, 0)
//        }
//        val category = TextView(requireContext()).apply {
//            text = movie.category
//            textSize = 12f
//            setTextColor(Color.parseColor("#666666"))
//        }
//        content.addView(poster)
//        content.addView(title)
//        content.addView(category)
//        card.addView(content)
//        card.setOnClickListener { openMovie(movie) }
//        return card
//    }
//
//    private fun setPoster(image: ImageView, movie: MovieItem) {
//        if (!movie.imageUri.isNullOrEmpty()) {
//            image.setImageURI(Uri.parse(movie.imageUri))
//            if (image.drawable == null) image.setImageResource(R.drawable.doomsday)
//        } else {
//            image.setImageResource(R.drawable.doomsday)
//        }
//    }
//
//    private fun openMovie(movie: MovieItem) {
//        store.recordSearch(movie)
//        renderRecent()
//        searchView.clearFocus()
//
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_movie_detail, null)
//        val dialog = AlertDialog.Builder(requireContext()).setView(dialogView).create()
//
//        dialogView.findViewById<TextView>(R.id.tvDetailTitle).text = movie.title
//        dialogView.findViewById<TextView>(R.id.tvDetailGenre).text = "Genre: ${movie.genre ?: "N/A"}"
//        dialogView.findViewById<RatingBar>(R.id.detailRatingBar).rating = movie.rating
//        dialogView.findViewById<TextView>(R.id.tvDetailComments).text =
//            if (movie.comments.isNullOrBlank()) "No comments added." else "Comments: ${movie.comments}"
//        setPoster(dialogView.findViewById(R.id.ivDetailPoster), movie)
//        dialogView.findViewById<Button>(R.id.btnDetailClose).setOnClickListener { dialog.dismiss() }
//
//        dialog.show()
//        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
//    }
//}

//package com.example.login
//
//import android.graphics.Color
//import android.os.Bundle
//import android.util.TypedValue
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.Button
//import android.widget.ImageView
//import android.widget.LinearLayout
//import android.widget.RatingBar
//import android.widget.TextView
//import androidx.appcompat.app.AlertDialog
//import androidx.appcompat.widget.SearchView
//import androidx.fragment.app.Fragment
//import com.google.android.material.card.MaterialCardView
//import com.google.android.material.imageview.ShapeableImageView
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.firestore.ListenerRegistration
//
//class SearchFragment : Fragment(R.layout.fragment_search) {
//    private lateinit var store: MovieStore
//    private var movieListener: ListenerRegistration? = null
//    private lateinit var searchView: SearchView
//    private lateinit var recentContainer: LinearLayout
//    private lateinit var resultsContainer: LinearLayout
//    private lateinit var resultsTitle: TextView
//    private lateinit var emptyMessage: TextView
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        val currentUser = FirebaseAuth.getInstance().currentUser
//        val intentName = activity?.intent?.getStringExtra("DISPLAY_NAME")
//        val name = when {
//            !intentName.isNullOrEmpty() -> intentName
//            currentUser != null && !currentUser.displayName.isNullOrEmpty() -> currentUser.displayName
//            else -> "User"
//        }
//        view.findViewById<TextView>(R.id.tvWelcome).text = "Hello, $name!"
//
//        store = MovieStore(requireContext())
//        searchView = view.findViewById(R.id.searchView)
//        recentContainer = view.findViewById(R.id.llRecentSearches)
//        resultsContainer = view.findViewById(R.id.llSearchResults)
//        resultsTitle = view.findViewById(R.id.tvSearchResults)
//        emptyMessage = view.findViewById(R.id.tvNoMovies)
//
//        emptyMessage.visibility = View.VISIBLE
//        emptyMessage.text = "Loading movies..."
//        movieListener = store.observeMovies(
//            onChanged = {
//                if (this.view != null) {
//                    renderRecent()
//                    renderMovies(searchView.query.toString())
//                }
//            },
//            onError = { e ->
//                if (this.view != null) {
//                    emptyMessage.visibility = View.VISIBLE
//                    emptyMessage.text = "Could not load movies: ${e.message}"
//                }
//            }
//        )
//
//        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
//            override fun onQueryTextChange(newText: String?): Boolean {
//                renderMovies(newText.orEmpty())
//                return true
//            }
//
//            override fun onQueryTextSubmit(query: String?): Boolean {
//                renderMovies(query.orEmpty())
//                searchView.clearFocus()
//                return true
//            }
//        })
//    }
//
//    override fun onDestroyView() {
//        movieListener?.remove()
//        movieListener = null
//        searchView.setOnQueryTextListener(null)
//        super.onDestroyView()
//    }
//
//    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
//
//    private fun renderRecent() {
//        recentContainer.removeAllViews()
//        val recent = store.getRecentMovies()
//        if (recent.isEmpty()) {
//            recentContainer.addView(TextView(requireContext()).apply {
//                text = "No recent searches yet."
//                setTextColor(Color.parseColor("#666666"))
//                textSize = 14f
//            })
//            return
//        }
//        recent.forEach { movie ->
//            recentContainer.addView(TextView(requireContext()).apply {
//                text = movie.title
//                textSize = 16f
//                setTextColor(Color.parseColor("#333333"))
//                setPadding(dp(8), dp(10), dp(8), dp(10))
//                val ripple = TypedValue()
//                context.theme.resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)
//                if (ripple.resourceId != 0) setBackgroundResource(ripple.resourceId)
//                setOnClickListener { openMovie(movie) }
//            })
//        }
//    }
//
//    private fun renderMovies(query: String) {
//        val keyword = query.trim()
//        val movies = store.getMovies().filter { it.title.contains(keyword, ignoreCase = true) }
//        resultsTitle.text = if (keyword.isEmpty()) "Movies" else "Search Results (${movies.size})"
//        resultsContainer.removeAllViews()
//        emptyMessage.visibility = if (movies.isEmpty()) View.VISIBLE else View.GONE
//        emptyMessage.text = if (keyword.isEmpty()) "Add movies from Home to get started."
//        else "No matching movies found."
//
//        // Two movie cards per row, with a scrollable result area.
//        movies.chunked(2).forEach { pair ->
//            val row = LinearLayout(requireContext()).apply {
//                orientation = LinearLayout.HORIZONTAL
//                layoutParams = LinearLayout.LayoutParams(-1, -2)
//            }
//            pair.forEach { movie -> row.addView(createMovieCard(movie)) }
//            if (pair.size == 1) {
//                row.addView(View(requireContext()), LinearLayout.LayoutParams(0, 1, 1f).apply {
//                    setMargins(dp(5), 0, dp(5), 0)
//                })
//            }
//            resultsContainer.addView(row)
//        }
//    }
//
//    private fun createMovieCard(movie: MovieItem): View {
//        val card = MaterialCardView(requireContext()).apply {
//            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
//                setMargins(dp(5), dp(5), dp(5), dp(10))
//            }
//            radius = dp(12).toFloat()
//            cardElevation = dp(2).toFloat()
//            setCardBackgroundColor(Color.parseColor("#F8F5EB"))
//            strokeWidth = 0
//            isClickable = true
//            isFocusable = true
//        }
//        val content = LinearLayout(requireContext()).apply {
//            orientation = LinearLayout.VERTICAL
//            setPadding(dp(8), dp(8), dp(8), dp(10))
//        }
//        val poster = ShapeableImageView(requireContext()).apply {
//            layoutParams = LinearLayout.LayoutParams(-1, dp(150))
//            scaleType = ImageView.ScaleType.CENTER_CROP
//            shapeAppearanceModel = shapeAppearanceModel.toBuilder().setAllCornerSizes(dp(8).toFloat()).build()
//            contentDescription = movie.title
//        }
//        setPoster(poster, movie)
//        val title = TextView(requireContext()).apply {
//            text = movie.title
//            textSize = 15f
//            setTextColor(Color.parseColor("#333333"))
//            setTypeface(typeface, android.graphics.Typeface.BOLD)
//            setPadding(0, dp(8), 0, 0)
//        }
//        val category = TextView(requireContext()).apply {
//            text = movie.category
//            textSize = 12f
//            setTextColor(Color.parseColor("#666666"))
//        }
//        content.addView(poster)
//        content.addView(title)
//        content.addView(category)
//        card.addView(content)
//        card.setOnClickListener { openMovie(movie) }
//        return card
//    }
//
//    private fun setPoster(image: ImageView, movie: MovieItem) {
//        image.showMoviePoster(movie)
//    }
//
//    private fun openMovie(movie: MovieItem) {
//        store.recordSearch(movie)
//        renderRecent()
//        searchView.clearFocus()
//
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_movie_detail, null)
//        val dialog = AlertDialog.Builder(requireContext()).setView(dialogView).create()
//
//        dialogView.findViewById<TextView>(R.id.tvDetailTitle).text = movie.title
//        dialogView.findViewById<TextView>(R.id.tvDetailGenre).text = "Genre: ${movie.genre ?: "N/A"}"
//        dialogView.findViewById<RatingBar>(R.id.detailRatingBar).rating = movie.rating
//        dialogView.findViewById<TextView>(R.id.tvDetailComments).text =
//            if (movie.comments.isNullOrBlank()) "No comments added." else "Comments: ${movie.comments}"
//        setPoster(dialogView.findViewById(R.id.ivDetailPoster), movie)
//        dialogView.findViewById<Button>(R.id.btnDetailClose).setOnClickListener { dialog.dismiss() }
//
//        dialog.show()
//        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
//    }
//}


//package com.example.login
//
//import android.graphics.Color
//import android.os.Bundle
//import android.util.TypedValue
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.Button
//import android.widget.ImageView
//import android.widget.LinearLayout
//import android.widget.RatingBar
//import android.widget.TextView
//import androidx.appcompat.app.AlertDialog
//import androidx.appcompat.widget.SearchView
//import androidx.fragment.app.Fragment
//import com.google.android.material.card.MaterialCardView
//import com.google.android.material.imageview.ShapeableImageView
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.firestore.ListenerRegistration
//
//class SearchFragment : Fragment(R.layout.fragment_search) {
//    private lateinit var store: MovieStore
//    private var movieListener: ListenerRegistration? = null
//    private lateinit var searchView: SearchView
//    private lateinit var recentContainer: LinearLayout
//    private lateinit var resultsContainer: LinearLayout
//    private lateinit var resultsTitle: TextView
//    private lateinit var emptyMessage: TextView
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        refreshWelcome()
//
//        store = MovieStore(requireContext())
//        searchView = view.findViewById(R.id.searchView)
//        recentContainer = view.findViewById(R.id.llRecentSearches)
//        resultsContainer = view.findViewById(R.id.llSearchResults)
//        resultsTitle = view.findViewById(R.id.tvSearchResults)
//        emptyMessage = view.findViewById(R.id.tvNoMovies)
//
//        emptyMessage.visibility = View.VISIBLE
//        emptyMessage.text = "Loading movies..."
//        movieListener = store.observeMovies(
//            onChanged = {
//                if (this.view != null) {
//                    renderRecent()
//                    renderMovies(searchView.query.toString())
//                }
//            },
//            onError = { e ->
//                if (this.view != null) {
//                    emptyMessage.visibility = View.VISIBLE
//                    emptyMessage.text = "Could not load movies: ${e.message}"
//                }
//            }
//        )
//
//        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
//            override fun onQueryTextChange(newText: String?): Boolean {
//                renderMovies(newText.orEmpty())
//                return true
//            }
//
//            override fun onQueryTextSubmit(query: String?): Boolean {
//                renderMovies(query.orEmpty())
//                searchView.clearFocus()
//                return true
//            }
//        })
//    }
//
//    override fun onResume() {
//        super.onResume()
//        refreshWelcome()
//        FirebaseAuth.getInstance().currentUser?.reload()?.addOnSuccessListener { refreshWelcome() }
//    }
//
//    private fun refreshWelcome() {
//        val name = FirebaseAuth.getInstance().currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "User"
//        view?.findViewById<TextView>(R.id.tvWelcome)?.text = "Hello, $name!"
//    }
//
//    override fun onDestroyView() {
//        movieListener?.remove()
//        movieListener = null
//        searchView.setOnQueryTextListener(null)
//        super.onDestroyView()
//    }
//
//    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
//
//    private fun renderRecent() {
//        recentContainer.removeAllViews()
//        val recent = store.getRecentMovies()
//        if (recent.isEmpty()) {
//            recentContainer.addView(TextView(requireContext()).apply {
//                text = "No recent searches yet."
//                setTextColor(Color.parseColor("#666666"))
//                textSize = 14f
//            })
//            return
//        }
//        recent.forEach { movie ->
//            recentContainer.addView(TextView(requireContext()).apply {
//                text = movie.title
//                textSize = 16f
//                setTextColor(Color.parseColor("#333333"))
//                setPadding(dp(8), dp(10), dp(8), dp(10))
//                val ripple = TypedValue()
//                context.theme.resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)
//                if (ripple.resourceId != 0) setBackgroundResource(ripple.resourceId)
//                setOnClickListener { openMovie(movie) }
//            })
//        }
//    }
//
//    private fun renderMovies(query: String) {
//        val keyword = query.trim()
//        val movies = store.getMovies().filter { it.title.contains(keyword, ignoreCase = true) }
//        resultsTitle.text = if (keyword.isEmpty()) "Movies" else "Search Results (${movies.size})"
//        resultsContainer.removeAllViews()
//        emptyMessage.visibility = if (movies.isEmpty()) View.VISIBLE else View.GONE
//        emptyMessage.text = if (keyword.isEmpty()) "Add movies from Home to get started."
//        else "No matching movies found."
//
//        // Two movie cards per row, with a scrollable result area.
//        movies.chunked(2).forEach { pair ->
//            val row = LinearLayout(requireContext()).apply {
//                orientation = LinearLayout.HORIZONTAL
//                layoutParams = LinearLayout.LayoutParams(-1, -2)
//            }
//            pair.forEach { movie -> row.addView(createMovieCard(movie)) }
//            if (pair.size == 1) {
//                row.addView(View(requireContext()), LinearLayout.LayoutParams(0, 1, 1f).apply {
//                    setMargins(dp(5), 0, dp(5), 0)
//                })
//            }
//            resultsContainer.addView(row)
//        }
//    }
//
//    private fun createMovieCard(movie: MovieItem): View {
//        val card = MaterialCardView(requireContext()).apply {
//            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
//                setMargins(dp(5), dp(5), dp(5), dp(10))
//            }
//            radius = dp(12).toFloat()
//            cardElevation = dp(2).toFloat()
//            setCardBackgroundColor(Color.parseColor("#F8F5EB"))
//            strokeWidth = 0
//            isClickable = true
//            isFocusable = true
//        }
//        val content = LinearLayout(requireContext()).apply {
//            orientation = LinearLayout.VERTICAL
//            setPadding(dp(8), dp(8), dp(8), dp(10))
//        }
//        val poster = ShapeableImageView(requireContext()).apply {
//            layoutParams = LinearLayout.LayoutParams(-1, dp(150))
//            scaleType = ImageView.ScaleType.CENTER_CROP
//            shapeAppearanceModel = shapeAppearanceModel.toBuilder().setAllCornerSizes(dp(8).toFloat()).build()
//            contentDescription = movie.title
//        }
//        setPoster(poster, movie)
//        val title = TextView(requireContext()).apply {
//            text = movie.title
//            textSize = 15f
//            setTextColor(Color.parseColor("#333333"))
//            setTypeface(typeface, android.graphics.Typeface.BOLD)
//            setPadding(0, dp(8), 0, 0)
//        }
//        val category = TextView(requireContext()).apply {
//            text = movie.category
//            textSize = 12f
//            setTextColor(Color.parseColor("#666666"))
//        }
//        content.addView(poster)
//        content.addView(title)
//        content.addView(category)
//        card.addView(content)
//        card.setOnClickListener { openMovie(movie) }
//        return card
//    }
//
//    private fun setPoster(image: ImageView, movie: MovieItem) {
//        image.showMoviePoster(movie)
//    }
//
//    private fun openMovie(movie: MovieItem) {
//        store.recordSearch(movie)
//        renderRecent()
//        searchView.clearFocus()
//
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_movie_detail, null)
//        val dialog = AlertDialog.Builder(requireContext()).setView(dialogView).create()
//
//        dialogView.findViewById<TextView>(R.id.tvDetailTitle).text = movie.title
//        dialogView.findViewById<TextView>(R.id.tvDetailGenre).text = "Genre: ${movie.genre ?: "N/A"}"
//        dialogView.findViewById<RatingBar>(R.id.detailRatingBar).rating = movie.rating
//        dialogView.findViewById<TextView>(R.id.tvDetailComments).text =
//            if (movie.comments.isNullOrBlank()) "No comments added." else "Comments: ${movie.comments}"
//        setPoster(dialogView.findViewById(R.id.ivDetailPoster), movie)
//        bindMovieDetailActions(dialogView, dialog, store, movie)
//        dialogView.findViewById<Button>(R.id.btnDetailClose).setOnClickListener { dialog.dismiss() }
//
//        dialog.show()
//        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
//    }
//}


package com.example.login

import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView
import com.google.android.material.imageview.ShapeableImageView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration

class SearchFragment : Fragment(R.layout.fragment_search) {
    private lateinit var store: MovieStore
    private var movieListener: ListenerRegistration? = null
    private lateinit var searchView: SearchView
    private lateinit var recentContainer: LinearLayout
    private lateinit var resultsContainer: LinearLayout
    private lateinit var resultsTitle: TextView
    private lateinit var emptyMessage: TextView

    private var filter = "All"
    private var sort = 0
    private var loaded = false
    private lateinit var filters: LinearLayout
    private lateinit var emptyAction: Button

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        refreshWelcome()

        store = MovieStore(requireContext())
        searchView = view.findViewById(R.id.searchView)
        recentContainer = view.findViewById(R.id.llRecentSearches)
        resultsContainer = view.findViewById(R.id.llSearchResults)
        resultsTitle = view.findViewById(R.id.tvSearchResults)
        emptyMessage = view.findViewById(R.id.tvNoMovies)

        loaded = false
        filter = arguments?.getString("FILTER") ?: "All"
        filters = view.findViewById(R.id.llSearchFilters)
        emptyAction = view.findViewById(R.id.btnSearchEmptyAction)
        renderFilters()
        val spinner = view.findViewById<android.widget.Spinner>(R.id.spMovieSort)
        spinner.adapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item,
            listOf("Recently added", "Highest rating", "Title A–Z"))
        spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, item: View?, position: Int, id: Long) {
                sort = position; renderMovies(searchView.query.toString())
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
        view.findViewById<View>(R.id.btnClearRecent).setOnClickListener { store.clearRecent(); renderRecent() }
        emptyMessage.visibility = View.VISIBLE
        emptyMessage.text = "Loading movies..."
        movieListener = store.observeMovies(
            onChanged = {
                if (this.view != null) {
                    loaded = true
                    renderRecent()
                    renderMovies(searchView.query.toString())
                }
            },
            onError = { e ->
                if (this.view != null) {
                    loaded = false
                    emptyAction.visibility = View.GONE
                    emptyMessage.visibility = View.VISIBLE
                    emptyMessage.text = "Could not load movies. Check your connection and reopen Search."
                }
            }
        )

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextChange(newText: String?): Boolean {
                renderMovies(newText.orEmpty())
                return true
            }

            override fun onQueryTextSubmit(query: String?): Boolean {
                renderMovies(query.orEmpty())
                searchView.clearFocus()
                return true
            }
        })
    }

    override fun onResume() {
        super.onResume()
        refreshWelcome()
        FirebaseAuth.getInstance().currentUser?.reload()?.addOnSuccessListener { refreshWelcome() }
    }

    private fun refreshWelcome() {
        val name = FirebaseAuth.getInstance().currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "User"
        view?.findViewById<TextView>(R.id.tvWelcome)?.text = "Hello, $name!"
    }

    override fun onDestroyView() {
        movieListener?.remove()
        movieListener = null
        searchView.setOnQueryTextListener(null)
        super.onDestroyView()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun renderFilters() {
        filters.removeAllViews()
        listOf("All", "Watched", "To Watch", "Favorites").forEach { value ->
            filters.addView(TextView(requireContext()).apply {
                text = value; textSize = 13f; gravity = android.view.Gravity.CENTER
                setPadding(dp(12), 0, dp(12), 0)
                setTextColor(Color.parseColor(if (filter == value) "#FFFFFF" else "#333333"))
                background = android.graphics.drawable.GradientDrawable().apply {
                    cornerRadius = dp(24).toFloat()
                    setColor(Color.parseColor(if (filter == value) "#982C2C" else "#E1DBCD"))
                }
                isSelected = filter == value; isFocusable = true
                setOnClickListener { filter = value; renderFilters(); renderMovies(searchView.query.toString()) }
            }, LinearLayout.LayoutParams(-2, dp(48)).apply { marginEnd = dp(6) })
        }
    }

    private fun renderRecent() {
        recentContainer.removeAllViews()
        val recent = store.getRecentMovies()
        view?.findViewById<View>(R.id.btnClearRecent)?.visibility = if (recent.isEmpty()) View.GONE else View.VISIBLE
        if (recent.isEmpty()) {
            recentContainer.addView(TextView(requireContext()).apply {
                text = "Open a movie to see it here."
                setTextColor(Color.parseColor("#666666"))
                textSize = 14f
            })
            return
        }
        recent.forEach { movie ->
            recentContainer.addView(TextView(requireContext()).apply {
                text = movie.title
                textSize = 16f
                setTextColor(Color.parseColor("#333333"))
                setPadding(dp(8), dp(10), dp(8), dp(10))
                val ripple = TypedValue()
                context.theme.resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)
                if (ripple.resourceId != 0) setBackgroundResource(ripple.resourceId)
                setOnClickListener { openMovie(movie) }
            })
        }
    }

    private fun renderMovies(query: String) {
        val keyword = query.trim()
        val showRecent = keyword.isEmpty() && filter == "All"
        view?.findViewById<View>(R.id.llRecentHeader)?.visibility = if (showRecent) View.VISIBLE else View.GONE
        recentContainer.visibility = if (showRecent) View.VISIBLE else View.GONE
        if (!loaded) return
        val all = store.getMovies()
        val matching = all.filter { it.title.contains(keyword, ignoreCase = true) && when (filter) {
            "Favorites" -> it.category == "Watched" && it.isFavorite
            "All" -> true
            else -> it.category == filter
        } }
        val movies = when (sort) {
            1 -> matching.sortedWith(compareByDescending<MovieItem> { it.rating }.thenBy { it.title.lowercase() })
            2 -> matching.sortedBy { it.title.lowercase() }
            else -> matching
        }
        resultsTitle.text = "${if (filter == "All") "Movies" else filter} (${movies.size})"
        resultsContainer.removeAllViews()
        emptyMessage.visibility = if (movies.isEmpty()) View.VISIBLE else View.GONE
        emptyMessage.text = when {
            all.isEmpty() -> "Your library is empty. Add a movie from Home to get started."
            filter == "Favorites" && keyword.isEmpty() -> "No favorites yet. Tap the heart on a watched movie."
            else -> "No matching movies. Try another title or clear filters."
        }
        emptyAction.visibility = if (movies.isEmpty()) View.VISIBLE else View.GONE
        emptyAction.text = if (all.isEmpty()) "Go to Home" else "Clear filters"
        emptyAction.setOnClickListener {
            if (all.isEmpty()) activity?.findViewById<View>(R.id.btnHome)?.performClick()
            else { filter = "All"; renderFilters(); searchView.setQuery("", false); renderMovies("") }
        }

        // Two movie cards per row, with a scrollable result area.
        movies.chunked(2).forEach { pair ->
            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(-1, -2)
            }
            pair.forEach { movie -> row.addView(createMovieCard(movie)) }
            if (pair.size == 1) {
                row.addView(View(requireContext()), LinearLayout.LayoutParams(0, 1, 1f).apply {
                    setMargins(dp(5), 0, dp(5), 0)
                })
            }
            resultsContainer.addView(row)
        }
    }

    private fun createMovieCard(movie: MovieItem): View {
        val card = MaterialCardView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(dp(5), dp(5), dp(5), dp(10))
            }
            radius = dp(12).toFloat()
            cardElevation = dp(2).toFloat()
            setCardBackgroundColor(Color.parseColor("#F8F5EB"))
            strokeWidth = 0
            isClickable = true
            isFocusable = true
        }
        val content = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(10))
        }
        val poster = ShapeableImageView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(-1, dp(150))
            scaleType = ImageView.ScaleType.CENTER_CROP
            shapeAppearanceModel = shapeAppearanceModel.toBuilder().setAllCornerSizes(dp(8).toFloat()).build()
            contentDescription = movie.title
        }
        setPoster(poster, movie)
        val title = TextView(requireContext()).apply {
            text = movie.title
            textSize = 15f
            setTextColor(Color.parseColor("#333333"))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, dp(8), 0, 0)
        }
        val category = TextView(requireContext()).apply {
            text = listOfNotNull(movie.genre, movie.category, if (movie.category == "Watched" && movie.rating > 0) "★ ${movie.rating}" else null, if (movie.isFavorite) "♥" else null).joinToString(" · ")
            textSize = 12f
            setTextColor(Color.parseColor("#666666"))
        }
        content.addView(poster)
        content.addView(title)
        content.addView(category)
        card.addView(content)
        card.setOnClickListener { openMovie(movie) }
        return card
    }

    private fun setPoster(image: ImageView, movie: MovieItem) {
        image.showMoviePoster(movie)
    }

    private fun openMovie(movie: MovieItem) {
        store.recordSearch(movie)
        renderRecent()
        searchView.clearFocus()

        openMovieDetails(requireContext(), store, movie)
    }
}
