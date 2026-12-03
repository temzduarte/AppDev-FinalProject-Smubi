package com.example.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        val emailEdit = findViewById<EditText>(R.id.etLoginEmail)
        val passwordEdit = findViewById<EditText>(R.id.etLoginPassword)

        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            val email = emailEdit.text.toString().trim()
            val pass = passwordEdit.text.toString()

            when {
                email.isEmpty() || pass.isEmpty() ->
                    Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show()
                else -> {
                    auth.signInWithEmailAndPassword(email, pass)
                        .addOnCompleteListener(this) { task ->
                            if (task.isSuccessful) {
                                val user = auth.currentUser
                                val displayName = user?.displayName ?: "User"
                                val intent = Intent(this, HomeActivity::class.java)
                                intent.putExtra("DISPLAY_NAME", displayName)
                                startActivity(intent)
                                finish()
                            } else {
                                Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                }
            }
        }

        findViewById<android.widget.TextView>(R.id.tvLoginHere)?.setOnClickListener {
            startActivity(Intent(this, Register::class.java))
            finish()
        }
    }
}
