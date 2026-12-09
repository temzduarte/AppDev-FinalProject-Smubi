//package com.example.login
//
//import android.content.Intent
//import android.net.Uri
//import android.os.Bundle
//import android.view.View
//import android.widget.ArrayAdapter
//import android.widget.Button
//import android.widget.EditText
//import android.widget.FrameLayout
//import android.widget.ImageView
//import android.widget.Spinner
//import android.widget.TextView
//import android.widget.Toast
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.appcompat.app.AppCompatActivity
//
//class addWatchList : AppCompatActivity() {
//
//    private var selectedImageUri: Uri? = null
//    private lateinit var ivPosterPreview: ImageView
//    private lateinit var tvPlusIcon: TextView
//
//    private val pickImageLauncher = registerForActivityResult(
//        ActivityResultContracts.GetContent()
//    ) { uri: Uri? ->
//        if (uri != null) {
//            val savedFileUri = saveUriToFile(this, uri)
//            if (savedFileUri != null) {
//                selectedImageUri = savedFileUri
//                ivPosterPreview.setImageURI(savedFileUri)
//            } else {
//                selectedImageUri = uri
//                ivPosterPreview.setImageURI(uri)
//            }
//            ivPosterPreview.visibility = View.VISIBLE
//            tvPlusIcon.visibility = View.GONE
//        }
//    }
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_add_watch_list)
//
//        val category = intent.getStringExtra("CATEGORY") ?: "Watched"
//
//        val tvHeaderCategory = findViewById<TextView>(R.id.tvHeaderCategory)
//        tvHeaderCategory.text = "‹ $category"
//        tvHeaderCategory.setOnClickListener {
//            finish()
//        }
//
//        val etMovieTitle = findViewById<EditText>(R.id.etMovieTitle)
//        val flImagePicker = findViewById<FrameLayout>(R.id.flImagePicker)
//        ivPosterPreview = findViewById(R.id.ivPosterPreview)
//        tvPlusIcon = findViewById(R.id.tvPlusIcon)
//        val spinnerGenre = findViewById<Spinner>(R.id.spinnerGenre)
//        val btnAddToList = findViewById<Button>(R.id.btnAddToList)
//
//        // Setup Genre Spinner
//        val genres = arrayOf("Select Genre ▾", "Action", "Comedy", "Drama", "Horror", "Sci-Fi", "Animation", "Romance")
//        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, genres)
//        spinnerGenre.adapter = adapter
//
//        // Image picker click handler
//        flImagePicker.setOnClickListener {
//            pickImageLauncher.launch("image/*")
//        }
//
//        // Add to List Click Handler
//        btnAddToList.setOnClickListener {
//            val title = etMovieTitle.text.toString().trim()
//            if (title.isEmpty()) {
//                etMovieTitle.error = "Please enter a title"
//                Toast.makeText(this, "Please enter a movie title", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            val selectedGenre = spinnerGenre.selectedItem?.toString()
//            val genre = if (selectedGenre != null && selectedGenre != "Select Genre ▾") selectedGenre else null
//
//            val movieItem = MovieItem(
//                title = title,
//                category = category,
//                imageUri = selectedImageUri?.toString(),
//                genre = genre
//            )
//
//            val resultIntent = Intent().apply {
//                putExtra("NEW_MOVIE", movieItem)
//            }
//            setResult(RESULT_OK, resultIntent)
//            Toast.makeText(this, "Added to $category list!", Toast.LENGTH_SHORT).show()
//            finish()
//        }
//    }
//}


//package com.example.login
//
//import android.content.Intent
//import android.net.Uri
//import android.os.Bundle
//import android.view.View
//import android.widget.ArrayAdapter
//import android.widget.Button
//import android.widget.EditText
//import android.widget.FrameLayout
//import android.widget.ImageView
//import android.widget.Spinner
//import android.widget.TextView
//import android.widget.Toast
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.appcompat.app.AppCompatActivity
//
//class addWatchList : AppCompatActivity() {
//
//    private var selectedImageUri: Uri? = null
//    private lateinit var ivPosterPreview: ImageView
//    private lateinit var tvPlusIcon: TextView
//
//    private val pickImageLauncher = registerForActivityResult(
//        ActivityResultContracts.GetContent()
//    ) { uri: Uri? ->
//        if (uri != null) {
//            val savedFileUri = saveUriToFile(this, uri)
//            if (savedFileUri != null) {
//                selectedImageUri = savedFileUri
//                ivPosterPreview.setImageURI(savedFileUri)
//            } else {
//                selectedImageUri = uri
//                ivPosterPreview.setImageURI(uri)
//            }
//            ivPosterPreview.visibility = View.VISIBLE
//            tvPlusIcon.visibility = View.GONE
//        }
//    }
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_add_watch_list)
//
//        val category = intent.getStringExtra("CATEGORY") ?: "Watched"
//
//        val tvHeaderCategory = findViewById<TextView>(R.id.tvHeaderCategory)
//        tvHeaderCategory.text = "‹ $category"
//        tvHeaderCategory.setOnClickListener {
//            finish()
//        }
//
//        val etMovieTitle = findViewById<EditText>(R.id.etMovieTitle)
//        val flImagePicker = findViewById<FrameLayout>(R.id.flImagePicker)
//        ivPosterPreview = findViewById(R.id.ivPosterPreview)
//        tvPlusIcon = findViewById(R.id.tvPlusIcon)
//        val spinnerGenre = findViewById<Spinner>(R.id.spinnerGenre)
//        val btnAddToList = findViewById<Button>(R.id.btnAddToList)
//
//        // Setup Genre Spinner
//        val genres = arrayOf("Select Genre ▾", "Action", "Comedy", "Drama", "Horror", "Sci-Fi", "Animation", "Romance")
//        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, genres)
//        spinnerGenre.adapter = adapter
//
//        // Image picker click handler
//        flImagePicker.setOnClickListener {
//            pickImageLauncher.launch("image/*")
//        }
//
//        // Add to List Click Handler
//        btnAddToList.setOnClickListener {
//            val title = etMovieTitle.text.toString().trim()
//            if (title.isEmpty()) {
//                etMovieTitle.error = "Please enter a title"
//                Toast.makeText(this, "Please enter a movie title", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            val selectedGenre = spinnerGenre.selectedItem?.toString()
//            val genre = if (selectedGenre != null && selectedGenre != "Select Genre ▾") selectedGenre else null
//
//            val movieItem = MovieItem(
//                title = title,
//                category = category,
//                imageUri = selectedImageUri?.toString(),
//                genre = genre
//            )
//
//            val resultIntent = Intent().apply {
//                putExtra("NEW_MOVIE", movieItem)
//            }
//            setResult(RESULT_OK, resultIntent)
//            finish()
//        }
//    }
//}


package com.example.login

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class addWatchList : AppCompatActivity() {

    private var selectedImageUri: Uri? = null
    private lateinit var ivPosterPreview: ImageView
    private lateinit var tvPlusIcon: TextView

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedFileUri = saveUriToFile(this, uri)
            if (savedFileUri != null) {
                selectedImageUri = savedFileUri
                ivPosterPreview.setImageURI(savedFileUri)
            } else {
                selectedImageUri = uri
                ivPosterPreview.setImageURI(uri)
            }
            ivPosterPreview.visibility = View.VISIBLE
            tvPlusIcon.visibility = View.GONE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_watch_list)

        val category = intent.getStringExtra("CATEGORY") ?: "To Watch"

        val tvHeaderCategory = findViewById<TextView>(R.id.tvHeaderCategory)
        tvHeaderCategory.text = "‹ $category"


        val etMovieTitle = findViewById<EditText>(R.id.etMovieTitle)
        val flImagePicker = findViewById<FrameLayout>(R.id.flImagePicker)
        ivPosterPreview = findViewById(R.id.ivPosterPreview)
        tvPlusIcon = findViewById(R.id.tvPlusIcon)
        val spinnerGenre = findViewById<Spinner>(R.id.spinnerGenre)
        val btnAddToList = findViewById<Button>(R.id.btnAddToList)

        // Setup Genre Spinner
        val genres = arrayOf("Select Genre ▾", "Action", "Comedy", "Drama", "Horror", "Sci-Fi", "Animation", "Romance")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, genres)
        spinnerGenre.adapter = adapter
        btnAddToList.text = "Add to Watchlist"
        val leave = guardMovieForm(dirty = { etMovieTitle.text.isNotBlank() || spinnerGenre.selectedItemPosition > 0 || selectedImageUri != null }, busy = { !btnAddToList.isEnabled })
        tvHeaderCategory.setOnClickListener { leave() }


        // Image picker click handler
        flImagePicker.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Add to List Click Handler
        btnAddToList.setOnClickListener {
            val title = etMovieTitle.text.toString().trim()
            if (title.isEmpty()) {
                etMovieTitle.error = "Please enter a title"
                Toast.makeText(this, "Please enter a movie title", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedGenre = spinnerGenre.selectedItem?.toString()
            val genre = if (selectedGenre != null && selectedGenre != "Select Genre ▾") selectedGenre else null

            val movieItem = MovieItem(
                title = title,
                category = category,
                imageUri = selectedImageUri?.toString(),
                genre = genre
            )

            checkDuplicate(movieItem, btnAddToList) {
                saveNewMovie(movieItem, btnAddToList)
            }
        }
    }
}
