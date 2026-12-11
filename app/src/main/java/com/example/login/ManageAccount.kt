package com.example.login

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class ManageAccount : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var ivEditProfilePhoto: ImageView
    private var selectedPhotoUri: Uri? = null

    // Photo picker para makapili ng profile pic.
    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            val savedFileUri = saveUriToFile(this, uri)
            if (savedFileUri != null) {
                selectedPhotoUri = savedFileUri
                ivEditProfilePhoto.setImageURI(savedFileUri)
            } else {
                selectedPhotoUri = uri
                ivEditProfilePhoto.setImageURI(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_acc)

        // Get yung currently logged-in user.
        auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        ivEditProfilePhoto = findViewById(R.id.ivEditProfilePhoto)
        val flChangePhoto = findViewById<FrameLayout>(R.id.flChangePhoto)
        val tvChangePhoto = findViewById<TextView>(R.id.tvChangePhoto)
        val etEditDisplayName = findViewById<EditText>(R.id.etEditDisplayName)
        val etFixedEmail = findViewById<EditText>(R.id.noEditEmail)
        val btnSaveChanges = findViewById<AppCompatButton>(R.id.btnSaveChanges)
        val tvCancel = findViewById<TextView>(R.id.tvCancel)

        // Pre-fill existing display name and fixed email
        etEditDisplayName.setText(currentUser?.displayName ?: "")
        etFixedEmail.setText(currentUser?.email ?: "")

        // Load saved profile photo if available
        val uid = currentUser?.uid
        if (uid != null) {
            val savedPhotoUri = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                .getString("PHOTO_$uid", null)
            if (savedPhotoUri != null) {
                try {
                    ivEditProfilePhoto.setImageURI(Uri.parse(savedPhotoUri))
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        // Open gallery picker when clicking photo or "Change Photo"
        val openPicker = {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        flChangePhoto.setOnClickListener { openPicker() }
        tvChangePhoto.setOnClickListener { openPicker() }

        // Save updated display name and profile photo
        btnSaveChanges.setOnClickListener {
            val newName = etEditDisplayName.text.toString().trim()
            // Bawal mag-save ng blank display name.
            if (newName.isEmpty()) {
                etEditDisplayName.error = "Display name cannot be empty"
                return@setOnClickListener
            }

            // Save yung photo reference locally per account.
            if (selectedPhotoUri != null && uid != null) {
                getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                    .edit()
                    .putString("PHOTO_$uid", selectedPhotoUri.toString())
                    .apply()
            }

            // Prepare yung bagong display name for Auth.
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(newName)
                .build()

            val user = auth.currentUser
            if (user == null) {
                Toast.makeText(this, "Please sign in again.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // Disable Save habang nag-uupdate.
            btnSaveChanges.isEnabled = false
            user.updateProfile(profileUpdates).addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    btnSaveChanges.isEnabled = true
                    Toast.makeText(this, "Update failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                } else {
                    // Sync din sa Firestore without replacing other fields.
                    FirebaseFirestore.getInstance().collection("users").document(user.uid)
                        .set(mapOf("uid" to user.uid, "email" to user.email, "displayName" to newName), SetOptions.merge())
                        .addOnSuccessListener {
                            Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                        // Allow retry kung hindi na-sync sa Firestore.
                        .addOnFailureListener { e ->
                            btnSaveChanges.isEnabled = true
                            Toast.makeText(this, "Name updated in Auth, but Firestore sync failed. Tap Save to retry: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                }
            }
        }

        // Compare sa original name para makita kung may unsaved changes.
        val originalName = currentUser?.displayName.orEmpty()
        val leave = guardMovieForm(
            dirty = { etEditDisplayName.text.toString().trim() != originalName.trim() || selectedPhotoUri != null },
            busy = { !btnSaveChanges.isEnabled }
        )
        tvCancel.setOnClickListener { leave() }
    }
}