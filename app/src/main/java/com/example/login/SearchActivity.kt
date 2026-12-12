//package com.example.login
//
//import android.content.Intent
//import android.os.Bundle
//import android.widget.ImageButton
//import androidx.appcompat.app.AppCompatActivity
//
//class SearchActivity : AppCompatActivity() {
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_search)
//
//        setupNavigationBar()
//    }
//
//    private fun setupNavigationBar() {
//        val btnSearch = findViewById<ImageButton>(R.id.btnSearch)
//        val btnHome = findViewById<ImageButton>(R.id.btnHome)
//        val btnProfile = findViewById<ImageButton>(R.id.btnProfile)
//
//        btnSearch?.isSelected = true
//        btnHome?.isSelected = false
//        btnProfile?.isSelected = false
//
//        btnSearch?.setOnClickListener {
//            // Already on Search Activity
//        }
//
//        btnHome?.setOnClickListener {
//            val intent = Intent(this, HomeActivity::class.java)
//            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
//            startActivity(intent)
//            finish()
//        }
//
//        btnProfile?.setOnClickListener {
//            btnProfile.isSelected = true
//            btnSearch?.isSelected = false
//            btnHome?.isSelected = false
//        }
//    }
//}
