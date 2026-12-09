////package com.example.login
////
////import android.app.Activity
////import android.content.Intent
////import android.net.Uri
////import android.os.Build
////import android.os.Bundle
////import android.view.LayoutInflater
////import android.view.View
////import android.widget.Button
////import android.widget.EditText
////import android.widget.ImageView
////import android.widget.LinearLayout
////import android.widget.RatingBar
////import android.widget.TextView
////import android.widget.Toast
////import androidx.activity.result.ActivityResultLauncher
////import androidx.activity.result.contract.ActivityResultContracts
////import androidx.appcompat.app.AlertDialog
////import androidx.fragment.app.Fragment
////import com.google.android.material.imageview.ShapeableImageView
////import com.google.firebase.auth.FirebaseAuth
////
////class HomeFragment : Fragment(R.layout.fragment_home) {
////
////    private lateinit var addMovieLauncher: ActivityResultLauncher<Intent>
////
////    override fun onCreate(savedInstanceState: Bundle?) {
////        super.onCreate(savedInstanceState)
////        addMovieLauncher = registerForActivityResult(
////            ActivityResultContracts.StartActivityForResult()
////        ) { result ->
////            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
////                val movie = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
////                    result.data?.getSerializableExtra("NEW_MOVIE", MovieItem::class.java)
////                } else {
////                    @Suppress("DEPRECATION")
////                    result.data?.getSerializableExtra("NEW_MOVIE") as? MovieItem
////                }
////                movie?.let { addMovieToUI(it) }
////            }
////        }
////    }
////
////    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
////        super.onViewCreated(view, savedInstanceState)
////
////        val currentUser = FirebaseAuth.getInstance().currentUser
////        val intentName = activity?.intent?.getStringExtra("DISPLAY_NAME")
////
////        val name = when {
////            !intentName.isNullOrEmpty() -> intentName
////            currentUser != null && !currentUser.displayName.isNullOrEmpty() -> currentUser.displayName
////            else -> "User"
////        }
////
////        view.findViewById<TextView>(R.id.tvWelcome).text = "Hello, $name!"
////
////        view.findViewById<Button>(R.id.btnAddToWatch)?.setOnClickListener {
////            openAddMovieScreen("To Watch")
////        }
////
////        view.findViewById<View>(R.id.btnToRateComment)?.setOnClickListener {
////            openRateCommentScreen("Watched")
////        }
////    }
////
////    private fun openAddMovieScreen(category: String) {
////        val intent = Intent(requireContext(), addWatchList::class.java).apply {
////            putExtra("CATEGORY", category)
////        }
////        addMovieLauncher.launch(intent)
////    }
////
////    private fun openRateCommentScreen(category: String) {
////        val intent = Intent(requireContext(), RateCommentActivity::class.java).apply {
////            putExtra("CATEGORY", category)
////        }
////        addMovieLauncher.launch(intent)
////    }
////
////    private fun addMovieToUI(movie: MovieItem) {
////        val fragmentView = view ?: return
////        val containerId = when (movie.category) {
////            "Watched" -> R.id.llRecentlyWatchedContainer
////            "To Watch" -> R.id.llToWatchContainer
////            else -> R.id.llFavoritesContainer
////        }
////
////        val container = fragmentView.findViewById<LinearLayout>(containerId) ?: return
////
////        val density = resources.displayMetrics.density
////        val widthPx = (120 * density).toInt()
////        val heightPx = (150 * density).toInt()
////        val marginPx = (10 * density).toInt()
////
////        val imageView = ShapeableImageView(requireContext()).apply {
////            layoutParams = LinearLayout.LayoutParams(widthPx, heightPx).apply {
////                marginEnd = marginPx
////            }
////            scaleType = ImageView.ScaleType.CENTER_CROP
////            contentDescription = movie.title
////
////            if (!movie.imageUri.isNullOrEmpty()) {
////                setImageURI(Uri.parse(movie.imageUri))
////            } else {
////                setImageResource(R.drawable.doomsday)
////            }
////
////            shapeAppearanceModel = shapeAppearanceModel.toBuilder()
////                .setAllCornerSizes(12 * density)
////                .build()
////        }
////
////        imageView.setOnClickListener {
////            if (movie.category == "To Watch") {
////                showToWatchDialog(movie, imageView, container)
////            } else {
////                showWatchedDetailDialog(movie)
////            }
////        }
////
////        if (movie.category == "Watched" || movie.category == "To Watch") {
////            val insertIndex = maxOf(0, container.childCount - 1)
////            container.addView(imageView, insertIndex)
////        } else {
////            container.addView(imageView)
////        }
////    }
////
////    private fun showToWatchDialog(movie: MovieItem, viewToRemove: View, sourceContainer: LinearLayout) {
////        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_done_watching, null)
////        val dialog = AlertDialog.Builder(requireContext())
////            .setView(dialogView)
////            .create()
////
////        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogMovieTitle)
////        val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDialogPoster)
////        val tvGenre = dialogView.findViewById<TextView>(R.id.tvDialogGenre)
////        val llStepDoneWatching = dialogView.findViewById<LinearLayout>(R.id.llStepDoneWatching)
////        val llStepRatingComment = dialogView.findViewById<LinearLayout>(R.id.llStepRatingComment)
////        val btnDoneWatching = dialogView.findViewById<Button>(R.id.btnDoneWatching)
////        val ratingBar = dialogView.findViewById<RatingBar>(R.id.dialogRatingBar)
////        val etComments = dialogView.findViewById<EditText>(R.id.etDialogComments)
////        val btnSave = dialogView.findViewById<Button>(R.id.btnSaveToRecentlyWatched)
////
////        tvTitle.text = movie.title
////        tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"
////
////        if (!movie.imageUri.isNullOrEmpty()) {
////            ivPoster.setImageURI(Uri.parse(movie.imageUri))
////        } else {
////            ivPoster.setImageResource(R.drawable.doomsday)
////        }
////
////        btnDoneWatching.setOnClickListener {
////            llStepDoneWatching.visibility = View.GONE
////            llStepRatingComment.visibility = View.VISIBLE
////        }
////
////        btnSave.setOnClickListener {
////            val userComments = etComments.text.toString().trim()
////            movie.rating = ratingBar.rating
////            movie.comments = if (userComments.isNotEmpty()) userComments else "Watched!"
////            movie.category = "Watched"
////
////            sourceContainer.removeView(viewToRemove)
////            addMovieToUI(movie)
////
////            Toast.makeText(requireContext(), "'${movie.title}' moved to Recently Watched!", Toast.LENGTH_SHORT).show()
////            dialog.dismiss()
////        }
////
////        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
////        dialog.show()
////    }
////
////    private fun showWatchedDetailDialog(movie: MovieItem) {
////        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_movie_detail, null)
////        val dialog = AlertDialog.Builder(requireContext())
////            .setView(dialogView)
////            .create()
////
////        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDetailTitle)
////        val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDetailPoster)
////        val tvGenre = dialogView.findViewById<TextView>(R.id.tvDetailGenre)
////        val ratingBar = dialogView.findViewById<RatingBar>(R.id.detailRatingBar)
////        val tvComments = dialogView.findViewById<TextView>(R.id.tvDetailComments)
////        val btnClose = dialogView.findViewById<Button>(R.id.btnDetailClose)
////
////        tvTitle.text = movie.title
////        tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"
////        ratingBar.rating = if (movie.rating > 0) movie.rating else 5.0f
////        tvComments.text = if (!movie.comments.isNullOrEmpty()) "Comments: ${movie.comments}" else "No comments added."
////
////        if (!movie.imageUri.isNullOrEmpty()) {
////            ivPoster.setImageURI(Uri.parse(movie.imageUri))
////        } else {
////            ivPoster.setImageResource(R.drawable.doomsday)
////        }
////
////        btnClose.setOnClickListener {
////            dialog.dismiss()
////        }
////
////        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
////        dialog.show()
////    }
////}
//
//
//package com.example.login
//
//import android.app.Activity
//import android.content.Intent
//import android.net.Uri
//import android.os.Build
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.widget.Button
//import android.widget.EditText
//import android.widget.ImageView
//import android.widget.LinearLayout
//import android.widget.RatingBar
//import android.widget.TextView
//import android.widget.Toast
//import androidx.activity.result.ActivityResultLauncher
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.appcompat.app.AlertDialog
//import androidx.fragment.app.Fragment
//import com.google.android.material.imageview.ShapeableImageView
//import com.google.firebase.auth.FirebaseAuth
//
//class HomeFragment : Fragment(R.layout.fragment_home) {
//
//    private lateinit var addMovieLauncher: ActivityResultLauncher<Intent>
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        addMovieLauncher = registerForActivityResult(
//            ActivityResultContracts.StartActivityForResult()
//        ) { result ->
//            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
//                val movie = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//                    result.data?.getSerializableExtra("NEW_MOVIE", MovieItem::class.java)
//                } else {
//                    @Suppress("DEPRECATION")
//                    result.data?.getSerializableExtra("NEW_MOVIE") as? MovieItem
//                }
//                movie?.let {
//                    MovieStore(requireContext()).saveMovie(it)
//                    addMovieToUI(it)
//                }
//            }
//        }
//    }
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
//        view.findViewById<TextView>(R.id.tvWelcome).text = "Hello, $name!"
//
//        MovieStore(requireContext()).getMovies().forEach { addMovieToUI(it) }
//
//        view.findViewById<Button>(R.id.btnAddToWatch)?.setOnClickListener {
//            openAddMovieScreen("To Watch")
//        }
//
//        view.findViewById<View>(R.id.btnToRateComment)?.setOnClickListener {
//            openRateCommentScreen("Watched")
//        }
//    }
//
//    private fun openAddMovieScreen(category: String) {
//        val intent = Intent(requireContext(), addWatchList::class.java).apply {
//            putExtra("CATEGORY", category)
//        }
//        addMovieLauncher.launch(intent)
//    }
//
//    private fun openRateCommentScreen(category: String) {
//        val intent = Intent(requireContext(), RateCommentActivity::class.java).apply {
//            putExtra("CATEGORY", category)
//        }
//        addMovieLauncher.launch(intent)
//    }
//
//    private fun addMovieToUI(movie: MovieItem) {
//        val fragmentView = view ?: return
//        val containerId = when (movie.category) {
//            "Watched" -> R.id.llRecentlyWatchedContainer
//            "To Watch" -> R.id.llToWatchContainer
//            else -> R.id.llFavoritesContainer
//        }
//
//        val container = fragmentView.findViewById<LinearLayout>(containerId) ?: return
//
//        val density = resources.displayMetrics.density
//        val widthPx = (120 * density).toInt()
//        val heightPx = (150 * density).toInt()
//        val marginPx = (10 * density).toInt()
//
//        val imageView = ShapeableImageView(requireContext()).apply {
//            layoutParams = LinearLayout.LayoutParams(widthPx, heightPx).apply {
//                marginEnd = marginPx
//            }
//            scaleType = ImageView.ScaleType.CENTER_CROP
//            contentDescription = movie.title
//
//            if (!movie.imageUri.isNullOrEmpty()) {
//                setImageURI(Uri.parse(movie.imageUri))
//            } else {
//                setImageResource(R.drawable.doomsday)
//            }
//
//            shapeAppearanceModel = shapeAppearanceModel.toBuilder()
//                .setAllCornerSizes(12 * density)
//                .build()
//        }
//
//        imageView.setOnClickListener {
//            if (movie.category == "To Watch") {
//                showToWatchDialog(movie, imageView, container)
//            } else {
//                showWatchedDetailDialog(movie)
//            }
//        }
//
//        if (movie.category == "Watched" || movie.category == "To Watch") {
//            val insertIndex = maxOf(0, container.childCount - 1)
//            container.addView(imageView, insertIndex)
//        } else {
//            container.addView(imageView)
//        }
//    }
//
//    private fun showToWatchDialog(movie: MovieItem, viewToRemove: View, sourceContainer: LinearLayout) {
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_done_watching, null)
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogMovieTitle)
//        val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDialogPoster)
//        val tvGenre = dialogView.findViewById<TextView>(R.id.tvDialogGenre)
//        val llStepDoneWatching = dialogView.findViewById<LinearLayout>(R.id.llStepDoneWatching)
//        val llStepRatingComment = dialogView.findViewById<LinearLayout>(R.id.llStepRatingComment)
//        val btnDoneWatching = dialogView.findViewById<Button>(R.id.btnDoneWatching)
//        val ratingBar = dialogView.findViewById<RatingBar>(R.id.dialogRatingBar)
//        val etComments = dialogView.findViewById<EditText>(R.id.etDialogComments)
//        val btnSave = dialogView.findViewById<Button>(R.id.btnSaveToRecentlyWatched)
//
//        tvTitle.text = movie.title
//        tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"
//
//        if (!movie.imageUri.isNullOrEmpty()) {
//            ivPoster.setImageURI(Uri.parse(movie.imageUri))
//        } else {
//            ivPoster.setImageResource(R.drawable.doomsday)
//        }
//
//        btnDoneWatching.setOnClickListener {
//            llStepDoneWatching.visibility = View.GONE
//            llStepRatingComment.visibility = View.VISIBLE
//        }
//
//        btnSave.setOnClickListener {
//            val userComments = etComments.text.toString().trim()
//            movie.rating = ratingBar.rating
//            movie.comments = if (userComments.isNotEmpty()) userComments else "Watched!"
//            movie.category = "Watched"
//            MovieStore(requireContext()).saveMovie(movie)
//
//            sourceContainer.removeView(viewToRemove)
//            addMovieToUI(movie)
//
//            Toast.makeText(requireContext(), "'${movie.title}' moved to Recently Watched!", Toast.LENGTH_SHORT).show()
//            dialog.dismiss()
//        }
//
//        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
//        dialog.show()
//    }
//
//    private fun showWatchedDetailDialog(movie: MovieItem) {
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_movie_detail, null)
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDetailTitle)
//        val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDetailPoster)
//        val tvGenre = dialogView.findViewById<TextView>(R.id.tvDetailGenre)
//        val ratingBar = dialogView.findViewById<RatingBar>(R.id.detailRatingBar)
//        val tvComments = dialogView.findViewById<TextView>(R.id.tvDetailComments)
//        val btnClose = dialogView.findViewById<Button>(R.id.btnDetailClose)
//
//        tvTitle.text = movie.title
//        tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"
//        ratingBar.rating = movie.rating
//        tvComments.text = if (!movie.comments.isNullOrEmpty()) "Comments: ${movie.comments}" else "No comments added."
//
//        if (!movie.imageUri.isNullOrEmpty()) {
//            ivPoster.setImageURI(Uri.parse(movie.imageUri))
//        } else {
//            ivPoster.setImageResource(R.drawable.doomsday)
//        }
//
//        btnClose.setOnClickListener {
//            dialog.dismiss()
//        }
//
//        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
//        dialog.show()
//    }
//}

//package com.example.login
//
//import android.app.Activity
//import android.content.Intent
//import android.net.Uri
//import android.os.Build
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.widget.Button
//import android.widget.EditText
//import android.widget.ImageView
//import android.widget.LinearLayout
//import android.widget.RatingBar
//import android.widget.TextView
//import android.widget.Toast
//import androidx.activity.result.ActivityResultLauncher
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.appcompat.app.AlertDialog
//import androidx.fragment.app.Fragment
//import com.google.android.material.imageview.ShapeableImageView
//import com.google.firebase.auth.FirebaseAuth
//
//class HomeFragment : Fragment(R.layout.fragment_home) {
//
//    private lateinit var addMovieLauncher: ActivityResultLauncher<Intent>
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        addMovieLauncher = registerForActivityResult(
//            ActivityResultContracts.StartActivityForResult()
//        ) { result ->
//            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
//                val movie = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//                    result.data?.getSerializableExtra("NEW_MOVIE", MovieItem::class.java)
//                } else {
//                    @Suppress("DEPRECATION")
//                    result.data?.getSerializableExtra("NEW_MOVIE") as? MovieItem
//                }
//                movie?.let {
//                    MovieStore(requireContext()).saveMovie(it)
//                    addMovieToUI(it)
//                }
//            }
//        }
//    }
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
//        view.findViewById<TextView>(R.id.tvWelcome).text = "Hello, $name!"
//
//        MovieStore(requireContext()).getMovies().forEach { addMovieToUI(it) }
//
//        view.findViewById<Button>(R.id.btnAddToWatch)?.setOnClickListener {
//            openAddMovieScreen("To Watch")
//        }
//
//        view.findViewById<View>(R.id.btnToRateComment)?.setOnClickListener {
//            openRateCommentScreen("Watched")
//        }
//    }
//
//    private fun openAddMovieScreen(category: String) {
//        val intent = Intent(requireContext(), addWatchList::class.java).apply {
//            putExtra("CATEGORY", category)
//        }
//        addMovieLauncher.launch(intent)
//    }
//
//    private fun openRateCommentScreen(category: String) {
//        val intent = Intent(requireContext(), RateCommentActivity::class.java).apply {
//            putExtra("CATEGORY", category)
//        }
//        addMovieLauncher.launch(intent)
//    }
//
//    private fun addMovieToUI(movie: MovieItem) {
//        val fragmentView = view ?: return
//        val containerId = when (movie.category) {
//            "Watched" -> R.id.llRecentlyWatchedContainer
//            "To Watch" -> R.id.llToWatchContainer
//            else -> R.id.llFavoritesContainer
//        }
//
//        val container = fragmentView.findViewById<LinearLayout>(containerId) ?: return
//
//        val density = resources.displayMetrics.density
//        val widthPx = (120 * density).toInt()
//        val heightPx = (150 * density).toInt()
//        val marginPx = (10 * density).toInt()
//
//        val imageView = ShapeableImageView(requireContext()).apply {
//            layoutParams = LinearLayout.LayoutParams(widthPx, heightPx).apply {
//                marginEnd = marginPx
//            }
//            scaleType = ImageView.ScaleType.CENTER_CROP
//            contentDescription = movie.title
//
//            if (!movie.imageUri.isNullOrEmpty()) {
//                setImageURI(Uri.parse(movie.imageUri))
//            } else {
//                setImageResource(R.drawable.doomsday)
//            }
//
//            shapeAppearanceModel = shapeAppearanceModel.toBuilder()
//                .setAllCornerSizes(12 * density)
//                .build()
//        }
//
//        imageView.setOnClickListener {
//            if (movie.category == "To Watch") {
//                showToWatchDialog(movie, imageView, container)
//            } else {
//                showWatchedDetailDialog(movie)
//            }
//        }
//
//        if (movie.category == "Watched" || movie.category == "To Watch") {
//            val insertIndex = maxOf(0, container.childCount - 1)
//            container.addView(imageView, insertIndex)
//        } else {
//            container.addView(imageView)
//        }
//    }
//
//    private fun showToWatchDialog(movie: MovieItem, viewToRemove: View, sourceContainer: LinearLayout) {
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_done_watching, null)
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogMovieTitle)
//        val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDialogPoster)
//        val tvGenre = dialogView.findViewById<TextView>(R.id.tvDialogGenre)
//        val llStepDoneWatching = dialogView.findViewById<LinearLayout>(R.id.llStepDoneWatching)
//        val llStepRatingComment = dialogView.findViewById<LinearLayout>(R.id.llStepRatingComment)
//        val btnDoneWatching = dialogView.findViewById<Button>(R.id.btnDoneWatching)
//        val ratingBar = dialogView.findViewById<RatingBar>(R.id.dialogRatingBar)
//        val etComments = dialogView.findViewById<EditText>(R.id.etDialogComments)
//        val btnSave = dialogView.findViewById<Button>(R.id.btnSaveToRecentlyWatched)
//
//        tvTitle.text = movie.title
//        tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"
//
//        if (!movie.imageUri.isNullOrEmpty()) {
//            ivPoster.setImageURI(Uri.parse(movie.imageUri))
//        } else {
//            ivPoster.setImageResource(R.drawable.doomsday)
//        }
//
//        btnDoneWatching.setOnClickListener {
//            llStepDoneWatching.visibility = View.GONE
//            llStepRatingComment.visibility = View.VISIBLE
//        }
//
//        btnSave.setOnClickListener {
//            val userComments = etComments.text.toString().trim()
//            movie.rating = ratingBar.rating
//            movie.comments = if (userComments.isNotEmpty()) userComments else "Watched!"
//            movie.category = "Watched"
//            MovieStore(requireContext()).saveMovie(movie)
//
//            sourceContainer.removeView(viewToRemove)
//            addMovieToUI(movie)
//
//            Toast.makeText(requireContext(), "'${movie.title}' moved to Recently Watched!", Toast.LENGTH_SHORT).show()
//            dialog.dismiss()
//        }
//
//        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
//        dialog.show()
//    }
//
//    private fun showWatchedDetailDialog(movie: MovieItem) {
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_movie_detail, null)
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDetailTitle)
//        val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDetailPoster)
//        val tvGenre = dialogView.findViewById<TextView>(R.id.tvDetailGenre)
//        val ratingBar = dialogView.findViewById<RatingBar>(R.id.detailRatingBar)
//        val tvComments = dialogView.findViewById<TextView>(R.id.tvDetailComments)
//        val btnClose = dialogView.findViewById<Button>(R.id.btnDetailClose)
//
//        tvTitle.text = movie.title
//        tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"
//        ratingBar.rating = movie.rating
//        tvComments.text = if (!movie.comments.isNullOrEmpty()) "Comments: ${movie.comments}" else "No comments added."
//
//        if (!movie.imageUri.isNullOrEmpty()) {
//            ivPoster.setImageURI(Uri.parse(movie.imageUri))
//        } else {
//            ivPoster.setImageResource(R.drawable.doomsday)
//        }
//
//        btnClose.setOnClickListener {
//            dialog.dismiss()
//        }
//
//        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
//        dialog.show()
//    }
//}

//package com.example.login
//
//import android.app.Activity
//import android.content.Intent
//import android.os.Build
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.widget.Button
//import android.widget.EditText
//import android.widget.ImageView
//import android.widget.LinearLayout
//import android.widget.RatingBar
//import android.widget.TextView
//import android.widget.Toast
//import androidx.activity.result.ActivityResultLauncher
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.appcompat.app.AlertDialog
//import androidx.fragment.app.Fragment
//import com.google.android.material.imageview.ShapeableImageView
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.firestore.ListenerRegistration
//
//class HomeFragment : Fragment(R.layout.fragment_home) {
//
//    private lateinit var store: MovieStore
//    private var movieListener: ListenerRegistration? = null
//
//    private lateinit var addMovieLauncher: ActivityResultLauncher<Intent>
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        addMovieLauncher = registerForActivityResult(
//            ActivityResultContracts.StartActivityForResult()
//        ) { result ->
//            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
//                val movie = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//                    result.data?.getSerializableExtra("NEW_MOVIE", MovieItem::class.java)
//                } else {
//                    @Suppress("DEPRECATION")
//                    result.data?.getSerializableExtra("NEW_MOVIE") as? MovieItem
//                }
//                movie?.let {
//                    val appContext = requireContext().applicationContext
//                    Toast.makeText(appContext, "Saving movie to Firebase...", Toast.LENGTH_SHORT).show()
//                    MovieStore(appContext).saveMovie(it)
//                        .addOnSuccessListener {
//                            Toast.makeText(appContext, "Movie saved!", Toast.LENGTH_SHORT).show()
//                        }
//                        .addOnFailureListener { e ->
//                            Toast.makeText(appContext, "Movie not saved: ${e.message}", Toast.LENGTH_LONG).show()
//                        }
//                }
//            }
//        }
//    }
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
//        view.findViewById<TextView>(R.id.tvWelcome).text = "Hello, $name!"
//
//        store = MovieStore(requireContext())
//        movieListener = store.observeMovies(
//            onChanged = { renderMovies() },
//            onError = { e -> context?.let { Toast.makeText(it, "Could not load movies: ${e.message}", Toast.LENGTH_LONG).show() } }
//        )
//        store.migrateLocalMovies { e ->
//            context?.let { Toast.makeText(it, "Local movie import incomplete: ${e.message}", Toast.LENGTH_LONG).show() }
//        }
//
//        view.findViewById<Button>(R.id.btnAddToWatch)?.setOnClickListener {
//            openAddMovieScreen("To Watch")
//        }
//
//        view.findViewById<View>(R.id.btnToRateComment)?.setOnClickListener {
//            openRateCommentScreen("Watched")
//        }
//    }
//
//    override fun onDestroyView() {
//        movieListener?.remove()
//        movieListener = null
//        super.onDestroyView()
//    }
//
//    private fun renderMovies() {
//        val root = view ?: return
//        // Keep the original + buttons and replace only the movie cards.
//        listOf(R.id.llRecentlyWatchedContainer, R.id.llToWatchContainer, R.id.llFavoritesContainer).forEach { id ->
//            val container = root.findViewById<LinearLayout>(id)
//            for (i in container.childCount - 1 downTo 0) {
//                val child = container.getChildAt(i)
//                if (child.id != R.id.btnToRateComment && child.id != R.id.btnAddToWatch) container.removeViewAt(i)
//            }
//        }
//        store.getMovies().forEach { addMovieToUI(it) }
//    }
//
//    private fun openAddMovieScreen(category: String) {
//        val intent = Intent(requireContext(), addWatchList::class.java).apply {
//            putExtra("CATEGORY", category)
//        }
//        addMovieLauncher.launch(intent)
//    }
//
//    private fun openRateCommentScreen(category: String) {
//        val intent = Intent(requireContext(), RateCommentActivity::class.java).apply {
//            putExtra("CATEGORY", category)
//        }
//        addMovieLauncher.launch(intent)
//    }
//
//    private fun addMovieToUI(movie: MovieItem) {
//        val fragmentView = view ?: return
//        val containerId = when (movie.category) {
//            "Watched" -> R.id.llRecentlyWatchedContainer
//            "To Watch" -> R.id.llToWatchContainer
//            else -> R.id.llFavoritesContainer
//        }
//
//        val container = fragmentView.findViewById<LinearLayout>(containerId) ?: return
//
//        val density = resources.displayMetrics.density
//        val widthPx = (120 * density).toInt()
//        val heightPx = (150 * density).toInt()
//        val marginPx = (10 * density).toInt()
//
//        val imageView = ShapeableImageView(requireContext()).apply {
//            layoutParams = LinearLayout.LayoutParams(widthPx, heightPx).apply {
//                marginEnd = marginPx
//            }
//            scaleType = ImageView.ScaleType.CENTER_CROP
//            contentDescription = movie.title
//
//            showMoviePoster(movie)
//
//            shapeAppearanceModel = shapeAppearanceModel.toBuilder()
//                .setAllCornerSizes(12 * density)
//                .build()
//        }
//
//        imageView.setOnClickListener {
//            if (movie.category == "To Watch") {
//                showToWatchDialog(movie)
//            } else {
//                showWatchedDetailDialog(movie)
//            }
//        }
//
//        if (movie.category == "Watched" || movie.category == "To Watch") {
//            val insertIndex = maxOf(0, container.childCount - 1)
//            container.addView(imageView, insertIndex)
//        } else {
//            container.addView(imageView)
//        }
//    }
//
//    private fun showToWatchDialog(movie: MovieItem) {
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_done_watching, null)
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogMovieTitle)
//        val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDialogPoster)
//        val tvGenre = dialogView.findViewById<TextView>(R.id.tvDialogGenre)
//        val llStepDoneWatching = dialogView.findViewById<LinearLayout>(R.id.llStepDoneWatching)
//        val llStepRatingComment = dialogView.findViewById<LinearLayout>(R.id.llStepRatingComment)
//        val btnDoneWatching = dialogView.findViewById<Button>(R.id.btnDoneWatching)
//        val ratingBar = dialogView.findViewById<RatingBar>(R.id.dialogRatingBar)
//        val etComments = dialogView.findViewById<EditText>(R.id.etDialogComments)
//        val btnSave = dialogView.findViewById<Button>(R.id.btnSaveToRecentlyWatched)
//
//        tvTitle.text = movie.title
//        tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"
//
//        ivPoster.showMoviePoster(movie)
//
//        btnDoneWatching.setOnClickListener {
//            llStepDoneWatching.visibility = View.GONE
//            llStepRatingComment.visibility = View.VISIBLE
//        }
//
//        btnSave.setOnClickListener {
//            val userComments = etComments.text.toString().trim()
//            val updated = movie.copy(
//                rating = ratingBar.rating,
//                comments = if (userComments.isNotEmpty()) userComments else "Watched!",
//                category = "Watched"
//            )
//            val appContext = requireContext().applicationContext
//            btnSave.isEnabled = false
//            store.updateMovie(updated)
//                .addOnSuccessListener {
//                    Toast.makeText(appContext, "'${movie.title}' moved to Recently Watched!", Toast.LENGTH_SHORT).show()
//                    dialog.dismiss()
//                }
//                .addOnFailureListener { e ->
//                    btnSave.isEnabled = true
//                    Toast.makeText(appContext, "Update failed: ${e.message}", Toast.LENGTH_LONG).show()
//                }
//        }
//
//        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
//        dialog.show()
//    }
//
//    private fun showWatchedDetailDialog(movie: MovieItem) {
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_movie_detail, null)
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDetailTitle)
//        val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDetailPoster)
//        val tvGenre = dialogView.findViewById<TextView>(R.id.tvDetailGenre)
//        val ratingBar = dialogView.findViewById<RatingBar>(R.id.detailRatingBar)
//        val tvComments = dialogView.findViewById<TextView>(R.id.tvDetailComments)
//        val btnClose = dialogView.findViewById<Button>(R.id.btnDetailClose)
//
//        tvTitle.text = movie.title
//        tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"
//        ratingBar.rating = movie.rating
//        tvComments.text = if (!movie.comments.isNullOrEmpty()) "Comments: ${movie.comments}" else "No comments added."
//
//        ivPoster.showMoviePoster(movie)
//
//        btnClose.setOnClickListener {
//            dialog.dismiss()
//        }
//
//        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
//        dialog.show()
//    }
//}
//

//
//package com.example.login
//
//import android.app.Activity
//import android.content.Intent
//import android.os.Build
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.widget.Button
//import android.widget.EditText
//import android.widget.ImageView
//import android.widget.LinearLayout
//import android.widget.RatingBar
//import android.widget.TextView
//import android.widget.Toast
//import androidx.activity.result.ActivityResultLauncher
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.appcompat.app.AlertDialog
//import androidx.fragment.app.Fragment
//import com.google.android.material.imageview.ShapeableImageView
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.firestore.ListenerRegistration
//
//class HomeFragment : Fragment(R.layout.fragment_home) {
//
//    private lateinit var store: MovieStore
//    private var movieListener: ListenerRegistration? = null
//
//    private lateinit var addMovieLauncher: ActivityResultLauncher<Intent>
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        addMovieLauncher = registerForActivityResult(
//            ActivityResultContracts.StartActivityForResult()
//        ) { result ->
//            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
//                val movie = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//                    result.data?.getSerializableExtra("NEW_MOVIE", MovieItem::class.java)
//                } else {
//                    @Suppress("DEPRECATION")
//                    result.data?.getSerializableExtra("NEW_MOVIE") as? MovieItem
//                }
//                movie?.let {
//                    val appContext = requireContext().applicationContext
//                    Toast.makeText(appContext, "Saving movie to Firebase...", Toast.LENGTH_SHORT).show()
//                    MovieStore(appContext).saveMovie(it)
//                        .addOnSuccessListener {
//                            Toast.makeText(appContext, "Movie saved!", Toast.LENGTH_SHORT).show()
//                        }
//                        .addOnFailureListener { e ->
//                            Toast.makeText(appContext, "Movie not saved: ${e.message}", Toast.LENGTH_LONG).show()
//                        }
//                }
//            }
//        }
//    }
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        refreshWelcome()
//
//        store = MovieStore(requireContext())
//        movieListener = store.observeMovies(
//            onChanged = { renderMovies() },
//            onError = { e -> context?.let { Toast.makeText(it, "Could not load movies: ${e.message}", Toast.LENGTH_LONG).show() } }
//        )
//        store.migrateLocalMovies { e ->
//            context?.let { Toast.makeText(it, "Local movie import incomplete: ${e.message}", Toast.LENGTH_LONG).show() }
//        }
//
//        view.findViewById<Button>(R.id.btnAddToWatch)?.setOnClickListener {
//            openAddMovieScreen("To Watch")
//        }
//
//        view.findViewById<View>(R.id.btnToRateComment)?.setOnClickListener {
//            openRateCommentScreen("Watched")
//        }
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
//        super.onDestroyView()
//    }
//
//    private fun renderMovies() {
//        val root = view ?: return
//        // Keep the original + buttons and replace only the movie cards.
//        listOf(R.id.llRecentlyWatchedContainer, R.id.llToWatchContainer, R.id.llFavoritesContainer).forEach { id ->
//            val container = root.findViewById<LinearLayout>(id)
//            for (i in container.childCount - 1 downTo 0) {
//                val child = container.getChildAt(i)
//                if (child.id != R.id.btnToRateComment && child.id != R.id.btnAddToWatch) container.removeViewAt(i)
//            }
//        }
//        store.getMovies().forEach { movie ->
//            addMovieToUI(movie)
//            if (movie.isFavorite && movie.category == "Watched") addMovieToUI(movie, true)
//        }
//    }
//
//    private fun openAddMovieScreen(category: String) {
//        val intent = Intent(requireContext(), addWatchList::class.java).apply {
//            putExtra("CATEGORY", category)
//        }
//        addMovieLauncher.launch(intent)
//    }
//
//    private fun openRateCommentScreen(category: String) {
//        val intent = Intent(requireContext(), RateCommentActivity::class.java).apply {
//            putExtra("CATEGORY", category)
//        }
//        addMovieLauncher.launch(intent)
//    }
//
//    private fun addMovieToUI(movie: MovieItem, favoriteSection: Boolean = false) {
//        val fragmentView = view ?: return
//        val containerId = if (favoriteSection) R.id.llFavoritesContainer else when (movie.category) {
//            "Watched" -> R.id.llRecentlyWatchedContainer
//            "To Watch" -> R.id.llToWatchContainer
//            else -> R.id.llFavoritesContainer
//        }
//
//        val container = fragmentView.findViewById<LinearLayout>(containerId) ?: return
//
//        val density = resources.displayMetrics.density
//        val widthPx = (120 * density).toInt()
//        val heightPx = (150 * density).toInt()
//        val marginPx = (10 * density).toInt()
//
//        val imageView = ShapeableImageView(requireContext()).apply {
//            layoutParams = LinearLayout.LayoutParams(widthPx, heightPx).apply {
//                marginEnd = marginPx
//            }
//            scaleType = ImageView.ScaleType.CENTER_CROP
//            contentDescription = movie.title
//
//            showMoviePoster(movie)
//
//            shapeAppearanceModel = shapeAppearanceModel.toBuilder()
//                .setAllCornerSizes(12 * density)
//                .build()
//        }
//
//        imageView.setOnClickListener {
//            if (movie.category == "To Watch") {
//                showToWatchDialog(movie)
//            } else {
//                showWatchedDetailDialog(movie)
//            }
//        }
//
//        if (!favoriteSection && (movie.category == "Watched" || movie.category == "To Watch")) {
//            val insertIndex = maxOf(0, container.childCount - 1)
//            container.addView(imageView, insertIndex)
//        } else {
//            container.addView(imageView)
//        }
//    }
//
//    private fun showToWatchDialog(movie: MovieItem) {
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_done_watching, null)
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogMovieTitle)
//        val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDialogPoster)
//        val tvGenre = dialogView.findViewById<TextView>(R.id.tvDialogGenre)
//        val llStepDoneWatching = dialogView.findViewById<LinearLayout>(R.id.llStepDoneWatching)
//        val llStepRatingComment = dialogView.findViewById<LinearLayout>(R.id.llStepRatingComment)
//        val btnDoneWatching = dialogView.findViewById<Button>(R.id.btnDoneWatching)
//        val ratingBar = dialogView.findViewById<RatingBar>(R.id.dialogRatingBar)
//        val etComments = dialogView.findViewById<EditText>(R.id.etDialogComments)
//        val btnSave = dialogView.findViewById<Button>(R.id.btnSaveToRecentlyWatched)
//
//        tvTitle.text = movie.title
//        tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"
//
//        ivPoster.showMoviePoster(movie)
//
//        dialogView.findViewById<android.widget.ImageButton>(R.id.btnRemoveToWatch).setOnClickListener {
//            confirmMovieRemoval(requireContext(), store, movie, dialog)
//        }
//        dialogView.findViewById<Button>(R.id.btnToWatchClose).setOnClickListener { dialog.dismiss() }
//
//        btnDoneWatching.setOnClickListener {
//            llStepDoneWatching.visibility = View.GONE
//            llStepRatingComment.visibility = View.VISIBLE
//        }
//
//        btnSave.setOnClickListener {
//            val userComments = etComments.text.toString().trim()
//            val updated = movie.copy(
//                rating = ratingBar.rating,
//                comments = if (userComments.isNotEmpty()) userComments else "Watched!",
//                category = "Watched"
//            )
//            val appContext = requireContext().applicationContext
//            btnSave.isEnabled = false
//            store.updateMovie(updated)
//                .addOnSuccessListener {
//                    Toast.makeText(appContext, "'${movie.title}' moved to Recently Watched!", Toast.LENGTH_SHORT).show()
//                    dialog.dismiss()
//                }
//                .addOnFailureListener { e ->
//                    btnSave.isEnabled = true
//                    Toast.makeText(appContext, "Update failed: ${e.message}", Toast.LENGTH_LONG).show()
//                }
//        }
//
//        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
//        dialog.show()
//    }
//
//    private fun showWatchedDetailDialog(movie: MovieItem) {
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_movie_detail, null)
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDetailTitle)
//        val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDetailPoster)
//        val tvGenre = dialogView.findViewById<TextView>(R.id.tvDetailGenre)
//        val ratingBar = dialogView.findViewById<RatingBar>(R.id.detailRatingBar)
//        val tvComments = dialogView.findViewById<TextView>(R.id.tvDetailComments)
//        val btnClose = dialogView.findViewById<Button>(R.id.btnDetailClose)
//
//        tvTitle.text = movie.title
//        tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"
//        ratingBar.rating = movie.rating
//        tvComments.text = if (!movie.comments.isNullOrEmpty()) "Comments: ${movie.comments}" else "No comments added."
//
//        ivPoster.showMoviePoster(movie)
//
//        bindMovieDetailActions(dialogView, dialog, store, movie)
//        btnClose.setOnClickListener {
//            dialog.dismiss()
//        }
//
//        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
//        dialog.show()
//    }
//}
//


//package com.example.login
//
//import android.app.Activity
//import android.content.Intent
//import android.os.Build
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.widget.Button
//import android.widget.EditText
//import android.widget.ImageView
//import android.widget.LinearLayout
//import android.widget.RatingBar
//import android.widget.TextView
//import android.widget.Toast
//import androidx.activity.result.ActivityResultLauncher
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.appcompat.app.AlertDialog
//import androidx.fragment.app.Fragment
//import com.google.android.material.imageview.ShapeableImageView
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.firestore.ListenerRegistration
//
//class HomeFragment : Fragment(R.layout.fragment_home) {
//
//    private lateinit var store: MovieStore
//    private var movieListener: ListenerRegistration? = null
//
//    private lateinit var addMovieLauncher: ActivityResultLauncher<Intent>
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        addMovieLauncher = registerForActivityResult(
//            ActivityResultContracts.StartActivityForResult()
//        ) { result ->
//            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
//                val movie = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//                    result.data?.getSerializableExtra("NEW_MOVIE", MovieItem::class.java)
//                } else {
//                    @Suppress("DEPRECATION")
//                    result.data?.getSerializableExtra("NEW_MOVIE") as? MovieItem
//                }
//                movie?.let {
//                    val appContext = requireContext().applicationContext
//                    Toast.makeText(appContext, "Saving movie to Firebase...", Toast.LENGTH_SHORT).show()
//                    MovieStore(appContext).saveMovie(it)
//                        .addOnSuccessListener {
//                            Toast.makeText(appContext, "Movie saved!", Toast.LENGTH_SHORT).show()
//                        }
//                        .addOnFailureListener { e ->
//                            Toast.makeText(appContext, "Movie not saved: ${e.message}", Toast.LENGTH_LONG).show()
//                        }
//                }
//            }
//        }
//    }

//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        refreshWelcome()
//
//        store = MovieStore(requireContext())
//        movieListener = store.observeMovies(
//            onChanged = { renderMovies() },
//            onError = { e -> context?.let { Toast.makeText(it, "Could not load movies: ${e.message}", Toast.LENGTH_LONG).show() } }
//        )
//        store.migrateLocalMovies { e ->
//            context?.let { Toast.makeText(it, "Local movie import incomplete: ${e.message}", Toast.LENGTH_LONG).show() }
//        }
//
//        view.findViewById<Button>(R.id.btnAddToWatch)?.setOnClickListener {
//            openAddMovieScreen("To Watch")
//        }
//
//        view.findViewById<View>(R.id.btnToRateComment)?.setOnClickListener {
//            openRateCommentScreen("Watched")
//        }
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
//        super.onDestroyView()
//    }
//
//    private fun renderMovies() {
//        val root = view ?: return
//        // Keep the original + buttons and replace only the movie cards.
//        listOf(R.id.llRecentlyWatchedContainer, R.id.llToWatchContainer, R.id.llFavoritesContainer).forEach { id ->
//            val container = root.findViewById<LinearLayout>(id)
//            for (i in container.childCount - 1 downTo 0) {
//                val child = container.getChildAt(i)
//                if (child.id != R.id.btnToRateComment && child.id != R.id.btnAddToWatch) container.removeViewAt(i)
//            }
//        }
//        store.getMovies().forEach { movie ->
//            addMovieToUI(movie)
//            if (movie.isFavorite && movie.category == "Watched") addMovieToUI(movie, true)
//        }
//    }
//
//    private fun openAddMovieScreen(category: String) {
//        val intent = Intent(requireContext(), addWatchList::class.java).apply {
//            putExtra("CATEGORY", category)
//        }
//        addMovieLauncher.launch(intent)
//    }
//
//    private fun openRateCommentScreen(category: String) {
//        val intent = Intent(requireContext(), RateCommentActivity::class.java).apply {
//            putExtra("CATEGORY", category)
//        }
//        addMovieLauncher.launch(intent)
//    }
//
//    private fun addMovieToUI(movie: MovieItem, favoriteSection: Boolean = false) {
//        val fragmentView = view ?: return
//        val containerId = if (favoriteSection) R.id.llFavoritesContainer else when (movie.category) {
//            "Watched" -> R.id.llRecentlyWatchedContainer
//            "To Watch" -> R.id.llToWatchContainer
//            else -> R.id.llFavoritesContainer
//        }
//
//        val container = fragmentView.findViewById<LinearLayout>(containerId) ?: return
//
//        val density = resources.displayMetrics.density
//        val widthPx = (120 * density).toInt()
//        val heightPx = (150 * density).toInt()
//        val marginPx = (10 * density).toInt()
//
//        val card = LinearLayout(requireContext()).apply {
//            orientation = LinearLayout.VERTICAL
//            layoutParams = LinearLayout.LayoutParams(widthPx, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
//                marginEnd = marginPx
//            }
//            gravity = android.view.Gravity.CENTER_HORIZONTAL
//        }
//
//        val imageView = ShapeableImageView(requireContext()).apply {
//            layoutParams = LinearLayout.LayoutParams(widthPx, heightPx)
//            scaleType = ImageView.ScaleType.CENTER_CROP
//            contentDescription = movie.title
//
//            showMoviePoster(movie)
//
//            shapeAppearanceModel = shapeAppearanceModel.toBuilder()
//                .setAllCornerSizes(12 * density)
//                .build()
//        }
//
//        val titleView = TextView(requireContext()).apply {
//            layoutParams = LinearLayout.LayoutParams(
//                LinearLayout.LayoutParams.MATCH_PARENT,
//                LinearLayout.LayoutParams.WRAP_CONTENT
//            ).apply {
//                topMargin = (6 * density).toInt()
//            }
//            text = movie.title
//            textSize = 14f
//            setTextColor(android.graphics.Color.parseColor("#333333"))
//            setTypeface(typeface, android.graphics.Typeface.BOLD)
//            gravity = android.view.Gravity.CENTER
//            minLines = 2
//            maxLines = 2
//            ellipsize = android.text.TextUtils.TruncateAt.END
//        }
//        card.addView(imageView)
//        card.addView(titleView)
//
//        card.isFocusable = true
//        card.setOnClickListener {
//            if (movie.category == "To Watch") {
//                showToWatchDialog(movie)
//            } else {
//                showWatchedDetailDialog(movie)
//            }
//        }
//
//        // The + button is already the first child in the Home layout.
//        // Append movie cards after it, preserving the movie order.
//        container.addView(card)
//    }
//
//    private fun showToWatchDialog(movie: MovieItem) {
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_done_watching, null)
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogMovieTitle)
//        val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDialogPoster)
//        val tvGenre = dialogView.findViewById<TextView>(R.id.tvDialogGenre)
//        val llStepDoneWatching = dialogView.findViewById<LinearLayout>(R.id.llStepDoneWatching)
//        val llStepRatingComment = dialogView.findViewById<LinearLayout>(R.id.llStepRatingComment)
//        val btnDoneWatching = dialogView.findViewById<Button>(R.id.btnDoneWatching)
//        val ratingBar = dialogView.findViewById<RatingBar>(R.id.dialogRatingBar)
//        val etComments = dialogView.findViewById<EditText>(R.id.etDialogComments)
//        val btnSave = dialogView.findViewById<Button>(R.id.btnSaveToRecentlyWatched)
//
//        tvTitle.text = movie.title
//        tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"
//
//        ivPoster.showMoviePoster(movie)
//
//        dialogView.findViewById<android.widget.ImageButton>(R.id.btnRemoveToWatch).setOnClickListener {
//            confirmMovieRemoval(requireContext(), store, movie, dialog)
//        }
//        dialogView.findViewById<Button>(R.id.btnToWatchClose).setOnClickListener { dialog.dismiss() }
//
//        btnDoneWatching.setOnClickListener {
//            llStepDoneWatching.visibility = View.GONE
//            llStepRatingComment.visibility = View.VISIBLE
//        }
//
//        btnSave.setOnClickListener {
//            val userComments = etComments.text.toString().trim()
//            val updated = movie.copy(
//                rating = ratingBar.rating,
//                comments = if (userComments.isNotEmpty()) userComments else "Watched!",
//                category = "Watched"
//            )
//            val appContext = requireContext().applicationContext
//            btnSave.isEnabled = false
//            store.updateMovie(updated)
//                .addOnSuccessListener {
//                    Toast.makeText(appContext, "'${movie.title}' moved to Recently Watched!", Toast.LENGTH_SHORT).show()
//                    dialog.dismiss()
//                }
//                .addOnFailureListener { e ->
//                    btnSave.isEnabled = true
//                    Toast.makeText(appContext, "Update failed: ${e.message}", Toast.LENGTH_LONG).show()
//                }
//        }
//
//        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
//        dialog.show()
//    }
//
//    private fun showWatchedDetailDialog(movie: MovieItem) {
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_movie_detail, null)
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDetailTitle)
//        val ivPoster = dialogView.findViewById<ImageView>(R.id.ivDetailPoster)
//        val tvGenre = dialogView.findViewById<TextView>(R.id.tvDetailGenre)
//        val ratingBar = dialogView.findViewById<RatingBar>(R.id.detailRatingBar)
//        val tvComments = dialogView.findViewById<TextView>(R.id.tvDetailComments)
//        val btnClose = dialogView.findViewById<Button>(R.id.btnDetailClose)
//
//        tvTitle.text = movie.title
//        tvGenre.text = if (!movie.genre.isNullOrEmpty()) "Genre: ${movie.genre}" else "Genre: N/A"
//        ratingBar.rating = movie.rating
//        tvComments.text = if (!movie.comments.isNullOrEmpty()) "Comments: ${movie.comments}" else "No comments added."
//
//        ivPoster.showMoviePoster(movie)
//
//        bindMovieDetailActions(dialogView, dialog, store, movie)
//        btnClose.setOnClickListener {
//            dialog.dismiss()
//        }
//
//        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
//        dialog.show()
//    }
//}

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

        val sections = listOf(
            Triple(R.id.tvSeeWatched, "Watched", R.id.tvEmptyWatched),
            Triple(R.id.tvSeeWatchlist, "To Watch", R.id.tvEmptyWatchlist),
            Triple(R.id.tvSeeFavorites, "Favorites", R.id.tvEmptyFavorites)
        )
        sections.forEach { (see, filter, _) ->
            view.findViewById<View>(see).setOnClickListener { (activity as? HomeActivity)?.openLibrary(filter) }
        }
        store = MovieStore(requireContext())
        movieListener = store.observeMovies(
            onChanged = { renderMovies() },
            onError = { e -> this.view?.findViewById<TextView>(R.id.tvEmptyWatched)?.apply {
                visibility = View.VISIBLE; text = "Could not load movies. Check your connection and reopen Home."
            } }
        )
        store.migrateLocalMovies { e ->
            context?.let { Toast.makeText(it, "Local movie import incomplete: ${e.message}", Toast.LENGTH_LONG).show() }
        }

        listOf(R.id.btnAddToWatch, R.id.btnToRateComment).forEach { id ->
            view.findViewById<Button>(id)?.apply {
                val label = android.text.SpannableString("+\nAdd movie")
                label.setSpan(android.text.style.AbsoluteSizeSpan(48, true), 0, 1, 0)
                text = label
                isAllCaps = false
                contentDescription = if (id == R.id.btnAddToWatch) "Add to watchlist" else "Add watched movie"
            }
        }
        view.findViewById<Button>(R.id.btnAddToWatch)?.setOnClickListener {
            openAddMovieScreen("To Watch")
        }

        view.findViewById<View>(R.id.btnToRateComment)?.setOnClickListener {
            openRateCommentScreen("Watched")
        }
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
        val movies = store.getMovies()
        val watched = movies.count { it.category == "Watched" }
        val toWatch = movies.count { it.category == "To Watch" }
        val favorites = movies.count { it.category == "Watched" && it.isFavorite }
        root.findViewById<TextView>(R.id.tvRecentlyWatched).text = "Recently Watched ($watched)"
        root.findViewById<TextView>(R.id.tvToWatch).text = "To Watch ($toWatch)"
        root.findViewById<TextView>(R.id.tvFavorites).text = "Favorites ($favorites)"
        listOf(Triple(R.id.tvEmptyWatched, watched, "Add a watched movie using the + button."),
            Triple(R.id.tvEmptyWatchlist, toWatch, "Add a movie you want to watch."),
            Triple(R.id.tvEmptyFavorites, favorites, "Tap the heart on a watched movie to add it here.")).forEach { (id, count, message) ->
            root.findViewById<TextView>(id).apply { text = message; visibility = if (count == 0) View.VISIBLE else View.GONE }
        }
        root.findViewById<TextView>(R.id.tvEmptyWatched).setOnClickListener { openRateCommentScreen("Watched") }
        root.findViewById<TextView>(R.id.tvEmptyWatchlist).setOnClickListener { openAddMovieScreen("To Watch") }
        root.findViewById<TextView>(R.id.tvEmptyFavorites).setOnClickListener { (activity as? HomeActivity)?.openLibrary("Watched") }
        movies.forEach { movie ->
            addMovieToUI(movie)
            if (movie.isFavorite && movie.category == "Watched") addMovieToUI(movie, true)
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

        val card = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(widthPx, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                marginEnd = marginPx
            }
            gravity = android.view.Gravity.CENTER_HORIZONTAL
        }

        val imageView = ShapeableImageView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(widthPx, heightPx)
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = movie.title

            showMoviePoster(movie)

            shapeAppearanceModel = shapeAppearanceModel.toBuilder()
                .setAllCornerSizes(12 * density)
                .build()
        }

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
        if (movie.category == "Watched") card.addView(TextView(requireContext()).apply {
            text = if (movie.rating > 0f) "★ ${movie.rating}" else "Not rated"
            textSize = 13f
            setTextColor(android.graphics.Color.parseColor("#982C2C"))
            gravity = android.view.Gravity.CENTER
        })

        card.isFocusable = true
        card.setOnClickListener {
            openMovieDetails(requireContext(), store, movie)
        }

        // The + button is already the first child in the Home layout.
        // Append movie cards after it, preserving the movie order.
        container.addView(card)
    }

}

