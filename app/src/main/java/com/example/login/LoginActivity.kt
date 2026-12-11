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

        // Connect sa Firebase Auth for login.
        auth = FirebaseAuth.getInstance()

        val emailEdit = findViewById<EditText>(R.id.etLoginEmail)
        val passwordEdit = findViewById<EditText>(R.id.etLoginPassword)

        // Kunin yung email at password na in-enter.
        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            val email = emailEdit.text.toString().trim()
            val pass = passwordEdit.text.toString()

            // Check muna kung complete yung inputs.
            when {
                email.isEmpty() || pass.isEmpty() ->
                    Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show()
                else -> {
                    // Verify credentials sa Firebase.
                    auth.signInWithEmailAndPassword(email, pass)
                        .addOnCompleteListener(this) { task ->
                            if (task.isSuccessful) {
                                // Get the account info and open Home.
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

        // Punta sa registration kung wala pang account.
        findViewById<android.widget.TextView>(R.id.tvLoginHere)?.setOnClickListener {
            startActivity(Intent(this, Register::class.java))
            finish()
        }
    }
}
