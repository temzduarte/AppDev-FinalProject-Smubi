package com.example.login

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.HorizontalScrollView
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.google.android.material.imageview.ShapeableImageView
import com.google.firebase.firestore.ListenerRegistration
import java.util.Locale

class AnalyticsActivity : AppCompatActivity() {
    private lateinit var store: MovieStore
    private lateinit var content: LinearLayout
    private var listener: ListenerRegistration? = null
    private val red = Color.parseColor("#982C2C")
    private val dark = Color.parseColor("#333333")
    private val muted = Color.parseColor("#666666")
    private val cream = Color.parseColor("#F9F6ED")
    // Convert dp to pixels para sakto sa screen density.
    private fun dp(v: Int) = (v * resources.displayMetrics.density + 0.5f).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analytics)
        content = findViewById(R.id.llAnalyticsContent)
        findViewById<TextView>(R.id.tvViewAnalytics).setOnClickListener { finish() }
        store = MovieStore(this)
    }
    // Listen sa movie records habang open ang analytics.
    override fun onStart() {
        super.onStart()
        content.removeAllViews()
        content.addView(label("Loading your movie analytics…", 14f, muted))
        listener = store.observeMovies({ render(store.getMovies()) }, { e ->
            content.removeAllViews()
            content.addView(label("Unable to load analytics: ${e.message}", 14f, muted))
        })
    }
    // Stop listening kapag umalis na sa page.
    override fun onStop() {
        listener?.remove()
        listener = null
        super.onStop()
    }
    // Helper para consistent ang text styles.
    private fun label(value: String, size: Float, color: Int = dark, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }
    // Pang-rounded background ng cards at bars.
    private fun rounded(color: Int, radius: Int = 12) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }
    // Reusable container para sa analytics cards.
    private fun panel() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cream)
        setPadding(dp(14), dp(14), dp(14), dp(14))
    }
    private fun section(name: String) {
        content.addView(label(name, 20f, dark, true), LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(16); bottomMargin = dp(10)
        })
    }
    // Gumagawa ng row ng stats cards.
    private fun statsRow(vararg stats: Pair<String, String>) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        stats.forEach { (name, value) ->
            val card = panel()
            card.addView(label(value, 26f, red, true))
            card.addView(label(name, 14f, muted))
            row.addView(card, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) })
        }
        content.addView(row)
    }
    // Recompute lahat ng stats gamit ang current library.
    private fun render(movies: List<MovieItem>) {
        content.removeAllViews()
        val watched = movies.filter { it.category == "Watched" }
        val favorites = watched.filter { it.isFavorite }
        // Exclude yung movies na wala pang rating.
        val rated = watched.filter { it.rating > 0f }
        val avg = if (rated.isEmpty()) "—" else String.format(Locale.US, "%.1f / 5", rated.map { it.rating }.average())
        section("Your Movie Journey")
        statsRow("Movies Watched" to watched.size.toString(), "To Watch" to movies.count { it.category == "To Watch" }.toString())
        statsRow("Favorites" to favorites.size.toString(), "Average Rating" to avg)
        section("Watchlist Progress")
        // Compute kung ilang percent ng library ang watched.
        val total = watched.size + movies.count { it.category == "To Watch" }
        val progress = if (total == 0) 0 else (watched.size * 100.0 / total).toInt()
        val progressPanel = panel()
        progressPanel.addView(label(if (total == 0) "Add movies from Home to track your progress." else "$progress% · ${watched.size} of $total movies watched", 15f, dark, true))
        val progressBar = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100; this.progress = progress
            progressTintList = android.content.res.ColorStateList.valueOf(red)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#E6DFD2"))
        }
        progressPanel.addView(progressBar, LinearLayout.LayoutParams(-1, dp(16)).apply { topMargin = dp(8) })
        content.addView(progressPanel)
        section("Top Genres")
        // Count per genre, then kunin yung top 5.
        val genres = watched.mapNotNull { it.genre?.trim()?.takeIf { g -> g.isNotEmpty() } }
            .groupingBy { it }.eachCount().entries.sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key }).take(5)
        val genrePanel = panel()
        genrePanel.addView(label("Based on watched movies", 13f, muted))
        if (genres.isEmpty()) genrePanel.addView(label("Watch movies with a genre to see your top genres.", 14f, muted))
        genres.forEach { entry ->
            // Width ng bar depende sa share ng genre.
            val pct = entry.value * 100.0 / watched.size
            genrePanel.addView(label("${entry.key} · ${entry.value} movies (${String.format(Locale.US, "%.0f", pct)}%)", 14f, dark, true), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
            val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; background = rounded(Color.parseColor("#E6DFD2"), 5) }
            val share = entry.value.toFloat() / watched.size
            bar.addView(View(this).apply { background = rounded(red, 5) }, LinearLayout.LayoutParams(0, dp(8), share))
            if (share < 1f) bar.addView(View(this), LinearLayout.LayoutParams(0, dp(8), 1f - share))
            genrePanel.addView(bar, LinearLayout.LayoutParams(-1, dp(8)).apply { topMargin = dp(6) })
        }
        content.addView(genrePanel)
        section("Top Rated Movies")
        // Rank by actual rating, hindi favorite status.
        val topRated = rated.sortedWith(compareByDescending<MovieItem> { it.rating }.thenBy { it.title.lowercase() }).take(5)
        val rankedPanel = panel()
        if (topRated.isEmpty()) rankedPanel.addView(label("Rate a watched movie to see it here.", 14f, muted))
        topRated.forEachIndexed { index, movie ->
            val row = label("${index + 1}. ${movie.title}  ·  ★ ${movie.rating}", 15f, dark, true).apply {
                minHeight = dp(48); gravity = android.view.Gravity.CENTER_VERTICAL
                setOnClickListener { showDetails(movie) }; isFocusable = true
            }
            rankedPanel.addView(row)
        }
        content.addView(rankedPanel)
        // Show yung favorites sa horizontal list.
        section("Your Favorites (${favorites.size})")
        if (favorites.isEmpty()) content.addView(label("Tap the heart on a watched movie to add it here.", 14f, muted))
        else {
            val scroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            favorites.forEach { movie ->
                val card = panel().apply { setPadding(dp(6), dp(6), dp(6), dp(8)) }
                val poster = ShapeableImageView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(-1, dp(150))
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    shapeAppearanceModel = shapeAppearanceModel.toBuilder().setAllCornerSizes(dp(8).toFloat()).build()
                    contentDescription = movie.title
                    showMoviePoster(movie)
                }
                card.addView(poster)
                card.addView(label(movie.title, 14f, dark, true))
                card.addView(label(if (movie.rating > 0) "★ ${movie.rating}" else "Not rated", 12f, red))
                card.setOnClickListener { showDetails(movie) }
                row.addView(card, LinearLayout.LayoutParams(dp(130), -2).apply { marginEnd = dp(10) })
            }
            scroll.addView(row)
            content.addView(scroll)
        }
    }
    // Open the same movie details dialog.
    private fun showDetails(movie: MovieItem) { openMovieDetails(this, store, movie) }
}
