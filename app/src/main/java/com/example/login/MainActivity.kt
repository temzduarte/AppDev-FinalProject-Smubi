package com.example.login

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<android.widget.Button>(R.id.btnSignUp).setOnClickListener {
            startActivity(Intent(this, Register::class.java))
        }
        findViewById<android.widget.Button>(R.id.btnLogIn).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}
