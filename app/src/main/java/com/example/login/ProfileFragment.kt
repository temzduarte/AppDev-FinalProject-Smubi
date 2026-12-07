package com.example.login

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private lateinit var auth: FirebaseAuth

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        auth = FirebaseAuth.getInstance()

        // Manage Account -> redirects to ManageAccountActivity
        view.findViewById<LinearLayout>(R.id.btnManageAccount)?.setOnClickListener {
            startActivity(Intent(requireContext(), ManageAccount::class.java))
        }

        // See Analytics
        view.findViewById<LinearLayout>(R.id.btnSeeAnalytics)?.setOnClickListener {
            Toast.makeText(requireContext(), "Opening Analytics...", Toast.LENGTH_SHORT).show()
        }

        // Delete Account -> shows dialog_delete_acc
        view.findViewById<LinearLayout>(R.id.btnDeleteAccount)?.setOnClickListener {
            showDeleteAccountDialog()
        }

        // Log Out -> shows dialog_logout
        view.findViewById<LinearLayout>(R.id.btnLogout)?.setOnClickListener {
            showLogoutDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        loadUserProfile()
    }

    private fun loadUserProfile() {
        val view = view ?: return
        val currentUser = auth.currentUser
        val intentName = activity?.intent?.getStringExtra("DISPLAY_NAME")

        val name = when {
            !currentUser?.displayName.isNullOrEmpty() -> currentUser?.displayName
            !intentName.isNullOrEmpty() -> intentName
            else -> "User"
        }

        val email = currentUser?.email ?: "No email"

        view.findViewById<TextView>(R.id.tvWelcome)?.text = "Hello, $name!"
        view.findViewById<TextView>(R.id.tvDisplayName)?.text = name
        view.findViewById<TextView>(R.id.tvEmail)?.text = email

        val uid = currentUser?.uid
        val ivUserProfile = view.findViewById<ImageView>(R.id.ivUserProfile)
        if (uid != null && ivUserProfile != null) {
            val savedPhotoUri = requireContext()
                .getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                .getString("PHOTO_$uid", null)

            if (savedPhotoUri != null) {
                try {
                    ivUserProfile.setImageURI(Uri.parse(savedPhotoUri))
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun showLogoutDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_logout, null)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        dialogView.findViewById<Button>(R.id.btnNo).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(R.id.btnYes).setOnClickListener {
            dialog.dismiss()
            auth.signOut()
            goToLogin()
        }

        dialog.show()
    }

    private fun showDeleteAccountDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_delete_acc, null)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        dialogView.findViewById<Button>(R.id.btnNo).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(R.id.btnYes).setOnClickListener {
            dialog.dismiss()
            val user = auth.currentUser
            val uid = user?.uid

            user?.delete()?.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    if (uid != null) {
                        requireContext()
                            .getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                            .edit()
                            .remove("PHOTO_$uid")
                            .apply()
                    }
                    Toast.makeText(requireContext(), "Account deleted", Toast.LENGTH_SHORT).show()
                    goToLogin()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Delete failed: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        dialog.show()
    }

    private fun goToLogin() {
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }
}