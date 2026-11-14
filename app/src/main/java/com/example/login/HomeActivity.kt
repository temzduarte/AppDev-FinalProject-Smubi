package com.example.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val currentUser = FirebaseAuth.getInstance().currentUser
        val intentName = intent.getStringExtra("DISPLAY_NAME")

        val name = when {
            !intentName.isNullOrEmpty() -> intentName
            currentUser != null && !currentUser.displayName.isNullOrEmpty() -> currentUser.displayName
            else -> "User"
        }

        findViewById<TextView>(R.id.tvWelcome).text = "Welcome, $name!"

        findViewById<Button>(R.id.btnOpenWatchList).setOnClickListener {
            startActivity(Intent(this, addWatchList::class.java))
        }
    }
}
