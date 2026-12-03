package com.example.login

import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

class NavigationBarActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_navigation_bar)

        val btnSearch = findViewById<ImageButton>(R.id.btnSearch)
        val btnHome = findViewById<ImageButton>(R.id.btnHome)
        val btnProfile = findViewById<ImageButton>(R.id.btnProfile)

        // Default selected icon: Home
        btnHome.isSelected = true

        btnSearch.setOnClickListener {
            btnSearch.isSelected = true
            btnHome.isSelected = false
            btnProfile.isSelected = false
        }

        btnHome.setOnClickListener {
            btnSearch.isSelected = false
            btnHome.isSelected = true
            btnProfile.isSelected = false
        }

        btnProfile.setOnClickListener {
            btnSearch.isSelected = false
            btnHome.isSelected = false
            btnProfile.isSelected = true
        }
    }
}
