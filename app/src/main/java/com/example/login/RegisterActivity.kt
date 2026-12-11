package com.example.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
class Register : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // Initialize Firebase Auth and Firestore.
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        val emailEdit = findViewById<EditText>(R.id.etRegisterEmail)
        val displayNameEdit = findViewById<EditText>(R.id.etDisplayName)
        val passwordEdit = findViewById<EditText>(R.id.etRegisterPassword)
        val confirmEdit = findViewById<EditText>(R.id.etConfirmPassword)

        // Kunin lahat ng registration inputs.
        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            val email = emailEdit.text.toString().trim()
            val name = displayNameEdit.text.toString().trim()
            val pass = passwordEdit.text.toString()
            val check = confirmEdit.text.toString()

            // Check kung complete at valid yung password fields.
            when {
                email.isEmpty() || name.isEmpty() || pass.isEmpty() || check.isEmpty() ->
                    Toast.makeText(this, "Fill in all fields", Toast.LENGTH_SHORT).show()
                pass != check ->
                    confirmEdit.error = "Passwords do not match"
                pass.length < 8 ->
                    passwordEdit.error = "Use at least 8 characters"
                else -> {
                    // Create the account sa Firebase Auth.
                    auth.createUserWithEmailAndPassword(email, pass)
                        .addOnCompleteListener(this) { task ->

                            if (task.isSuccessful) {
                                val user = auth.currentUser

                                // Set yung display name ng new user.
                                val profileUpdates = UserProfileChangeRequest.Builder()
                                    .setDisplayName(name)
                                    .build()

                                user?.updateProfile(profileUpdates)?.addOnCompleteListener { profileTask ->
                                    if (profileTask.isSuccessful) {
                                        // Prepare profile data; password stays in Auth.
                                        val userData = hashMapOf(
                                            "uid" to user.uid,
                                            "displayName" to name,
                                            "email" to email,
                                            "createdAt" to FieldValue.serverTimestamp()
                                        )

                                        // Save profile using the generated UID.
                                        db.collection("users")
                                            .document(user.uid)
                                            .set(userData)
                                            .addOnSuccessListener {
                                                Toast.makeText(this, "Registered successfully!", Toast.LENGTH_SHORT).show()
                                                // Punta sa Login after successful registration.
                                                val intent = Intent(this, LoginActivity::class.java)
                                                intent.putExtra("DISPLAY_NAME", name)
                                                startActivity(intent)
                                                finish()
                                            }
                                            .addOnFailureListener { e ->
                                                Toast.makeText(this, "Firestore error: ${e.message}", Toast.LENGTH_LONG).show()
                                            }
                                    } else {
                                        Toast.makeText(this, "Failed to set display name", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            } else {
                                Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                }
            }
        }

        // Link pabalik sa Login screen.
        findViewById<android.widget.TextView>(R.id.tvSignUpLink)?.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
