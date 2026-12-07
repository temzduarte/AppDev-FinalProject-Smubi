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

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        val emailEdit = findViewById<EditText>(R.id.etRegisterEmail)
        val displayNameEdit = findViewById<EditText>(R.id.etDisplayName)
        val passwordEdit = findViewById<EditText>(R.id.etRegisterPassword)
        val confirmEdit = findViewById<EditText>(R.id.etConfirmPassword)

        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            val email = emailEdit.text.toString().trim()
            val name = displayNameEdit.text.toString().trim()
            val pass = passwordEdit.text.toString()
            val check = confirmEdit.text.toString()

            when {
                email.isEmpty() || name.isEmpty() || pass.isEmpty() || check.isEmpty() ->
                    Toast.makeText(this, "Fill in all fields", Toast.LENGTH_SHORT).show()
                pass != check ->
                    confirmEdit.error = "Passwords do not match"
                pass.length < 8 ->
                    passwordEdit.error = "Use at least 8 characters"
                else -> {
                    auth.createUserWithEmailAndPassword(email, pass)
                        .addOnCompleteListener(this) { task ->

                            if (task.isSuccessful) {
                                val user = auth.currentUser

                                val profileUpdates = UserProfileChangeRequest.Builder()
                                    .setDisplayName(name)
                                    .build()

                                user?.updateProfile(profileUpdates)?.addOnCompleteListener { profileTask ->
                                    if (profileTask.isSuccessful) {
                                        val userData = hashMapOf(
                                            "uid" to user.uid,
                                            "displayName" to name,
                                            "email" to email,
                                            "createdAt" to FieldValue.serverTimestamp()
                                        )

                                        db.collection("users")
                                            .document(user.uid)
                                            .set(userData)
                                            .addOnSuccessListener {
                                                Toast.makeText(this, "Registered successfully!", Toast.LENGTH_SHORT).show()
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

        findViewById<android.widget.TextView>(R.id.tvSignUpLink)?.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
