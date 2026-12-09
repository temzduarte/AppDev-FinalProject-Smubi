//package com.example.login
//
//import android.os.Bundle
//import android.widget.ImageButton
//import androidx.appcompat.app.AppCompatActivity
//import androidx.fragment.app.Fragment
//
//class HomeActivity : AppCompatActivity() {
//
//    private val homeFragment = HomeFragment()
//    private val searchFragment = SearchFragment()
//    private val profileFragment = ProfileFragment()
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_home)
//
//        // Default fragment is HomeFragment
//        if (savedInstanceState == null) {
//            replaceFragment(homeFragment)
//        }
//
//        setupNavigationBar()
//    }
//
//    private fun replaceFragment(fragment: Fragment) {
//        supportFragmentManager.beginTransaction()
//            .replace(R.id.fragment_container, fragment)
//            .commit()
//    }
//
//    private fun setupNavigationBar() {
//        val btnSearch = findViewById<ImageButton>(R.id.btnSearch)
//        val btnHome = findViewById<ImageButton>(R.id.btnHome)
//        val btnProfile = findViewById<ImageButton>(R.id.btnProfile)
//
//        btnHome?.isSelected = true
//        btnSearch?.isSelected = false
//        btnProfile?.isSelected = false
//
//        btnSearch?.setOnClickListener {
//            btnSearch.isSelected = true
//            btnHome?.isSelected = false
//            btnProfile?.isSelected = false
//            replaceFragment(searchFragment)
//        }
//
//        btnHome?.setOnClickListener {
//            btnHome.isSelected = true
//            btnSearch?.isSelected = false
//            btnProfile?.isSelected = false
//            replaceFragment(homeFragment)
//        }
//
//        btnProfile?.setOnClickListener {
//            btnProfile.isSelected = true
//            btnSearch?.isSelected = false
//            btnHome?.isSelected = false
//            replaceFragment(profileFragment)
//        }
//    }
//}

//package com.example.login
//
//import android.os.Bundle
//import android.widget.ImageButton
//import androidx.activity.OnBackPressedCallback
//import androidx.appcompat.app.AppCompatActivity
//import androidx.fragment.app.Fragment
//
//class HomeActivity : AppCompatActivity() {
//
//    private var selectedTab = R.id.btnHome
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_home)
//
//        findViewById<ImageButton>(R.id.btnHome).setOnClickListener {
//            selectTab(R.id.btnHome)
//        }
//        findViewById<ImageButton>(R.id.btnSearch).setOnClickListener {
//            selectTab(R.id.btnSearch)
//        }
//        findViewById<ImageButton>(R.id.btnProfile).setOnClickListener {
//            selectTab(R.id.btnProfile)
//        }
//
//        val restored = supportFragmentManager.findFragmentById(R.id.fragment_container)
//        if (restored == null) {
//            selectTab(R.id.btnHome, force = true)
//        } else {
//            selectedTab = when (restored) {
//                is SearchFragment -> R.id.btnSearch
//                is ProfileFragment -> R.id.btnProfile
//                else -> R.id.btnHome
//            }
//            updateNavigationBar()
//        }
//
//        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
//            override fun handleOnBackPressed() {
//                // Search/Profile -> Home. Already on Home -> stay there.
//                selectTab(R.id.btnHome)
//            }
//        })
//    }
//
//    private fun selectTab(tab: Int, force: Boolean = false) {
//        if (!force && selectedTab == tab) return
//        if (supportFragmentManager.isStateSaved) return
//
//        val fragment: Fragment = when (tab) {
//            R.id.btnSearch -> SearchFragment()
//            R.id.btnProfile -> ProfileFragment()
//            else -> HomeFragment()
//        }
//
//        supportFragmentManager.beginTransaction()
//            .replace(R.id.fragment_container, fragment)
//            .commit()
//
//        selectedTab = tab
//        updateNavigationBar()
//    }
//
//    private fun updateNavigationBar() {
//        findViewById<ImageButton>(R.id.btnHome).isSelected = selectedTab == R.id.btnHome
//        findViewById<ImageButton>(R.id.btnSearch).isSelected = selectedTab == R.id.btnSearch
//        findViewById<ImageButton>(R.id.btnProfile).isSelected = selectedTab == R.id.btnProfile
//    }
//}

package com.example.login

import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment

class HomeActivity : AppCompatActivity() {

    private var selectedTab = R.id.btnHome

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        findViewById<ImageButton>(R.id.btnHome).setOnClickListener {
            selectTab(R.id.btnHome)
        }
        findViewById<ImageButton>(R.id.btnSearch).setOnClickListener {
            selectTab(R.id.btnSearch)
        }
        findViewById<ImageButton>(R.id.btnProfile).setOnClickListener {
            selectTab(R.id.btnProfile)
        }

        listOf(R.id.navLabelHome to R.id.btnHome, R.id.navLabelSearch to R.id.btnSearch, R.id.navLabelProfile to R.id.btnProfile).forEach { (label, tab) ->
            findViewById<android.view.View>(label).setOnClickListener { selectTab(tab) }
        }
        val restored = supportFragmentManager.findFragmentById(R.id.fragment_container)
        if (restored == null) {
            selectTab(R.id.btnHome, force = true)
        } else {
            selectedTab = when (restored) {
                is SearchFragment -> R.id.btnSearch
                is ProfileFragment -> R.id.btnProfile
                else -> R.id.btnHome
            }
            updateNavigationBar()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Search/Profile -> Home. Already on Home -> stay there.
                selectTab(R.id.btnHome)
            }
        })
    }

    fun openLibrary(filter: String) { selectTab(R.id.btnSearch, force = true, filter = filter) }

    private fun selectTab(tab: Int, force: Boolean = false, filter: String = "All") {
        if (!force && selectedTab == tab) return
        if (supportFragmentManager.isStateSaved) return

        val fragment: Fragment = when (tab) {
            R.id.btnSearch -> SearchFragment().apply { arguments = Bundle().apply { putString("FILTER", filter) } }
            R.id.btnProfile -> ProfileFragment()
            else -> HomeFragment()
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()

        selectedTab = tab
        updateNavigationBar()
    }

    private fun updateNavigationBar() {
        findViewById<ImageButton>(R.id.btnHome).isSelected = selectedTab == R.id.btnHome
        findViewById<ImageButton>(R.id.btnSearch).isSelected = selectedTab == R.id.btnSearch
        findViewById<ImageButton>(R.id.btnProfile).isSelected = selectedTab == R.id.btnProfile
        listOf(R.id.navLabelHome to R.id.btnHome, R.id.navLabelSearch to R.id.btnSearch, R.id.navLabelProfile to R.id.btnProfile).forEach { (label, tab) ->
            findViewById<android.widget.TextView>(label).setTypeface(null,
                if (selectedTab == tab) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
        }
    }
}
