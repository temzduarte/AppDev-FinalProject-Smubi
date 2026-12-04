package com.example.login

import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment

class HomeActivity : AppCompatActivity() {

    private val homeFragment = HomeFragment()
    private val searchFragment = SearchFragment()
    private val profileFragment = ProfileFragment()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Default fragment is HomeFragment
        if (savedInstanceState == null) {
            replaceFragment(homeFragment)
        }

        setupNavigationBar()
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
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
            replaceFragment(searchFragment)
        }

        btnHome?.setOnClickListener {
            btnHome.isSelected = true
            btnSearch?.isSelected = false
            btnProfile?.isSelected = false
            replaceFragment(homeFragment)
        }

        btnProfile?.setOnClickListener {
            btnProfile.isSelected = true
            btnSearch?.isSelected = false
            btnHome?.isSelected = false
            replaceFragment(profileFragment)
        }
    }
}
