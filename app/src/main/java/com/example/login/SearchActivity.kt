package com.example.login

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

class SearchActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        setupNavigationBar()
    }

    // Setup ng nav buttons for this Search activity.
    private fun setupNavigationBar() {
        val btnSearch = findViewById<ImageButton>(R.id.btnSearch)
        val btnHome = findViewById<ImageButton>(R.id.btnHome)
        val btnProfile = findViewById<ImageButton>(R.id.btnProfile)

        // Search ang selected icon by default.
        btnSearch?.isSelected = true
        btnHome?.isSelected = false
        btnProfile?.isSelected = false

        btnSearch?.setOnClickListener {
            // Already on Search Activity
        }

        // Balik sa existing Home activity.
        btnHome?.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        // Update icon selection for Profile.
        btnProfile?.setOnClickListener {
            btnProfile.isSelected = true
            btnSearch?.isSelected = false
            btnHome?.isSelected = false
        }
    }
}
