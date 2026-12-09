package com.example.login

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.text.InputType
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private lateinit var auth: FirebaseAuth
    private var summaryListener: com.google.firebase.firestore.ListenerRegistration? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        auth = FirebaseAuth.getInstance()
        val summaryStore = MovieStore(requireContext())
        summaryListener = summaryStore.observeMovies({
            val movies = summaryStore.getMovies()
            val watched = movies.count { it.category == "Watched" }
            val pending = movies.count { it.category == "To Watch" }
            val favorites = movies.count { it.category == "Watched" && it.isFavorite }
            this.view?.findViewById<TextView>(R.id.tvMovieSummary)?.text = "$watched Watched  ·  $pending To Watch  ·  $favorites Favorites"
        }, { this.view?.findViewById<TextView>(R.id.tvMovieSummary)?.text = "Movie summary unavailable" })

        // Manage Account -> redirects to ManageAccountActivity
        view.findViewById<LinearLayout>(R.id.btnManageAccount)?.setOnClickListener {
            startActivity(Intent(requireContext(), ManageAccount::class.java))
        }

        // See Analytics
        view.findViewById<LinearLayout>(R.id.btnSeeAnalytics)?.setOnClickListener {
            startActivity(Intent(requireContext(), AnalyticsActivity::class.java))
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

    override fun onDestroyView() {
        summaryListener?.remove()
        summaryListener = null
        super.onDestroyView()
    }

    override fun onResume() {
        super.onResume()
        loadUserProfile()
    }

    private fun loadUserProfile() {
        val view = view ?: return
        val currentUser = auth.currentUser
        val name = currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "User"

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
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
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
            confirmPasswordAndDelete()
        }

        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    private fun confirmPasswordAndDelete() {
        val user = auth.currentUser ?: return
        val email = user.email ?: return
        val ctx = requireContext()
        val input = EditText(ctx).apply {
            hint = "Enter your password"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val frame = android.widget.FrameLayout(ctx).apply {
            val pad = (24 * resources.displayMetrics.density).toInt()
            setPadding(pad, 0, pad, 0)
            addView(input)
        }
        val verify = AlertDialog.Builder(ctx)
            .setTitle("Confirm password")
            .setMessage("This permanently deletes your account and saved movies.")
            .setView(frame)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete account", null)
            .create()
        verify.show()
        verify.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val password = input.text.toString()
            if (password.isEmpty()) {
                input.error = "Enter your password"
                return@setOnClickListener
            }
            verify.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
            verify.getButton(AlertDialog.BUTTON_NEGATIVE).isEnabled = false
            verify.setCancelable(false)
            user.reauthenticate(EmailAuthProvider.getCredential(email, password))
                .addOnSuccessListener {
                    input.text.clear()
                    verify.dismiss()
                    deleteAccountData(user)
                }
                .addOnFailureListener { e ->
                    verify.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = true
                    verify.getButton(AlertDialog.BUTTON_NEGATIVE).isEnabled = true
                    verify.setCancelable(true)
                    input.error = "Verification failed: ${e.message}"
                }
        }
    }

    private fun deleteAccountData(user: FirebaseUser) {
        val ctx = requireContext()
        val uid = user.uid
        val db = FirebaseFirestore.getInstance()
        val doc = db.collection("users").document(uid)
        val progress = AlertDialog.Builder(ctx).setTitle("Deleting account")
            .setMessage("Removing saved movies and profile. Keep the app open.")
            .setCancelable(false).create()
        progress.show()
        fun fail(e: Exception) {
            progress.dismiss()
            Toast.makeText(ctx.applicationContext, "Deletion incomplete. Some data may already be removed. Retry: ${e.message}", Toast.LENGTH_LONG).show()
        }
        // Small batches avoid large requests when movie documents contain posters.
        fun deleteNextBatch() {
            if (auth.currentUser?.uid != uid) {
                fail(IllegalStateException("Account changed."))
                return
            }
            doc.collection("movies").limit(20).get(Source.SERVER)
                .addOnSuccessListener { snapshot ->
                    if (snapshot.isEmpty) {
                        doc.delete().addOnSuccessListener {
                            // Prevent legacy movies from being re-imported if Auth deletion fails.
                            ctx.getSharedPreferences("smubi_movies_$uid", Context.MODE_PRIVATE).edit().clear().apply()
                            user.delete().addOnSuccessListener {
                                ctx.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE).edit().remove("PHOTO_$uid").apply()
                                progress.dismiss()
                                Toast.makeText(ctx.applicationContext, "Account deleted", Toast.LENGTH_SHORT).show()
                                if (isAdded) goToLogin()
                            }.addOnFailureListener { fail(it) }
                        }.addOnFailureListener { fail(it) }
                    } else {
                        val batch = db.batch()
                        snapshot.documents.forEach { batch.delete(it.reference) }
                        batch.commit().addOnSuccessListener { deleteNextBatch() }
                            .addOnFailureListener { fail(it) }
                    }
                }.addOnFailureListener { fail(it) }
        }
        deleteNextBatch()
    }

    private fun goToLogin() {
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }
}
//package com.example.login
//
//import android.content.Context
//import android.content.Intent
//import android.net.Uri
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.widget.Button
//import android.widget.ImageView
//import android.widget.LinearLayout
//import android.widget.TextView
//import android.widget.Toast
//import androidx.appcompat.app.AlertDialog
//import androidx.fragment.app.Fragment
//import com.google.firebase.auth.FirebaseAuth
//
//class ProfileFragment : Fragment(R.layout.fragment_profile) {
//
//    private lateinit var auth: FirebaseAuth
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//        auth = FirebaseAuth.getInstance()
//
//        // Manage Account -> redirects to ManageAccountActivity
//        view.findViewById<LinearLayout>(R.id.btnManageAccount)?.setOnClickListener {
//            startActivity(Intent(requireContext(), ManageAccount::class.java))
//        }
//
//        // See Analytics
//        view.findViewById<LinearLayout>(R.id.btnSeeAnalytics)?.setOnClickListener {
//            Toast.makeText(requireContext(), "Opening Analytics...", Toast.LENGTH_SHORT).show()
//        }
//
//        // Delete Account -> shows dialog_delete_acc
//        view.findViewById<LinearLayout>(R.id.btnDeleteAccount)?.setOnClickListener {
//            showDeleteAccountDialog()
//        }
//
//        // Log Out -> shows dialog_logout
//        view.findViewById<LinearLayout>(R.id.btnLogout)?.setOnClickListener {
//            showLogoutDialog()
//        }
//    }
//
//    override fun onResume() {
//        super.onResume()
//        loadUserProfile()
//    }
//
//    private fun loadUserProfile() {
//        val view = view ?: return
//        val currentUser = auth.currentUser
//        val intentName = activity?.intent?.getStringExtra("DISPLAY_NAME")
//
//        val name = when {
//            !currentUser?.displayName.isNullOrEmpty() -> currentUser?.displayName
//            !intentName.isNullOrEmpty() -> intentName
//            else -> "User"
//        }
//
//        val email = currentUser?.email ?: "No email"
//
//        view.findViewById<TextView>(R.id.tvWelcome)?.text = "Hello, $name!"
//        view.findViewById<TextView>(R.id.tvDisplayName)?.text = name
//        view.findViewById<TextView>(R.id.tvEmail)?.text = email
//
//        val uid = currentUser?.uid
//        val ivUserProfile = view.findViewById<ImageView>(R.id.ivUserProfile)
//        if (uid != null && ivUserProfile != null) {
//            val savedPhotoUri = requireContext()
//                .getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
//                .getString("PHOTO_$uid", null)
//
//            if (savedPhotoUri != null) {
//                try {
//                    ivUserProfile.setImageURI(Uri.parse(savedPhotoUri))
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                }
//            }
//        }
//    }
//
//    private fun showLogoutDialog() {
//        val dialogView = LayoutInflater.from(requireContext())
//            .inflate(R.layout.dialog_logout, null)
//
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        dialogView.findViewById<Button>(R.id.btnNo).setOnClickListener {
//            dialog.dismiss()
//        }
//
//        dialogView.findViewById<Button>(R.id.btnYes).setOnClickListener {
//            dialog.dismiss()
//            auth.signOut()
//            goToLogin()
//        }
//
//        dialog.show()
//    }
//
//    private fun showDeleteAccountDialog() {
//        val dialogView = LayoutInflater.from(requireContext())
//            .inflate(R.layout.dialog_delete_acc, null)
//
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        dialogView.findViewById<Button>(R.id.btnNo).setOnClickListener {
//            dialog.dismiss()
//        }
//
//        dialogView.findViewById<Button>(R.id.btnYes).setOnClickListener {
//            dialog.dismiss()
//            val user = auth.currentUser
//            val uid = user?.uid
//
//            user?.delete()?.addOnCompleteListener { task ->
//                if (task.isSuccessful) {
//                    if (uid != null) {
//                        requireContext()
//                            .getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
//                            .edit()
//                            .remove("PHOTO_$uid")
//                            .apply()
//                    }
//                    Toast.makeText(requireContext(), "Account deleted", Toast.LENGTH_SHORT).show()
//                    goToLogin()
//                } else {
//                    Toast.makeText(
//                        requireContext(),
//                        "Delete failed: ${task.exception?.message}",
//                        Toast.LENGTH_LONG
//                    ).show()
//                }
//            }
//        }
//
//        dialog.show()
//    }
//
//    private fun goToLogin() {
//        val intent = Intent(requireContext(), LoginActivity::class.java)
//        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//        startActivity(intent)
//        requireActivity().finish()
//    }
//}


//package com.example.login
//
//import android.content.Context
//import android.content.Intent
//import android.net.Uri
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.widget.Button
//import android.widget.EditText
//import android.text.InputType
//import com.google.firebase.auth.EmailAuthProvider
//import com.google.firebase.auth.FirebaseUser
//import com.google.firebase.firestore.FirebaseFirestore
//import com.google.firebase.firestore.Source
//import android.widget.ImageView
//import android.widget.LinearLayout
//import android.widget.TextView
//import android.widget.Toast
//import androidx.appcompat.app.AlertDialog
//import androidx.fragment.app.Fragment
//import com.google.firebase.auth.FirebaseAuth
//
//class ProfileFragment : Fragment(R.layout.fragment_profile) {
//
//    private lateinit var auth: FirebaseAuth
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//        auth = FirebaseAuth.getInstance()
//
//        // Manage Account -> redirects to ManageAccountActivity
//        view.findViewById<LinearLayout>(R.id.btnManageAccount)?.setOnClickListener {
//            startActivity(Intent(requireContext(), ManageAccount::class.java))
//        }
//
//        // See Analytics
//        view.findViewById<LinearLayout>(R.id.btnSeeAnalytics)?.setOnClickListener {
//            startActivity(Intent(requireContext(), AnalyticsActivity::class.java))
//        }
//
//        // Delete Account -> shows dialog_delete_acc
//        view.findViewById<LinearLayout>(R.id.btnDeleteAccount)?.setOnClickListener {
//            showDeleteAccountDialog()
//        }
//
//        // Log Out -> shows dialog_logout
//        view.findViewById<LinearLayout>(R.id.btnLogout)?.setOnClickListener {
//            showLogoutDialog()
//        }
//    }
//
//    override fun onResume() {
//        super.onResume()
//        loadUserProfile()
//    }
//
//    private fun loadUserProfile() {
//        val view = view ?: return
//        val currentUser = auth.currentUser
//        val name = currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "User"
//
//        val email = currentUser?.email ?: "No email"
//
//        view.findViewById<TextView>(R.id.tvWelcome)?.text = "Hello, $name!"
//        view.findViewById<TextView>(R.id.tvDisplayName)?.text = name
//        view.findViewById<TextView>(R.id.tvEmail)?.text = email
//
//        val uid = currentUser?.uid
//        val ivUserProfile = view.findViewById<ImageView>(R.id.ivUserProfile)
//        if (uid != null && ivUserProfile != null) {
//            val savedPhotoUri = requireContext()
//                .getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
//                .getString("PHOTO_$uid", null)
//
//            if (savedPhotoUri != null) {
//                try {
//                    ivUserProfile.setImageURI(Uri.parse(savedPhotoUri))
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                }
//            }
//        }
//    }
//
//    private fun showLogoutDialog() {
//        val dialogView = LayoutInflater.from(requireContext())
//            .inflate(R.layout.dialog_logout, null)
//
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        dialogView.findViewById<Button>(R.id.btnNo).setOnClickListener {
//            dialog.dismiss()
//        }
//
//        dialogView.findViewById<Button>(R.id.btnYes).setOnClickListener {
//            dialog.dismiss()
//            auth.signOut()
//            goToLogin()
//        }
//
//        dialog.show()
//    }
//
//    private fun showDeleteAccountDialog() {
//        val dialogView = LayoutInflater.from(requireContext())
//            .inflate(R.layout.dialog_delete_acc, null)
//
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        dialogView.findViewById<Button>(R.id.btnNo).setOnClickListener {
//            dialog.dismiss()
//        }
//
//        dialogView.findViewById<Button>(R.id.btnYes).setOnClickListener {
//            dialog.dismiss()
//            confirmPasswordAndDelete()
//        }
//
//        dialog.show()
//    }
//
//    private fun confirmPasswordAndDelete() {
//        val user = auth.currentUser ?: return
//        val email = user.email ?: return
//        val ctx = requireContext()
//        val input = EditText(ctx).apply {
//            hint = "Enter your password"
//            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
//        }
//        val frame = android.widget.FrameLayout(ctx).apply {
//            val pad = (24 * resources.displayMetrics.density).toInt()
//            setPadding(pad, 0, pad, 0)
//            addView(input)
//        }
//        val verify = AlertDialog.Builder(ctx)
//            .setTitle("Confirm password")
//            .setMessage("This permanently deletes your account and saved movies.")
//            .setView(frame)
//            .setNegativeButton("Cancel", null)
//            .setPositiveButton("Delete account", null)
//            .create()
//        verify.show()
//        verify.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
//            val password = input.text.toString()
//            if (password.isEmpty()) {
//                input.error = "Enter your password"
//                return@setOnClickListener
//            }
//            verify.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
//            verify.getButton(AlertDialog.BUTTON_NEGATIVE).isEnabled = false
//            verify.setCancelable(false)
//            user.reauthenticate(EmailAuthProvider.getCredential(email, password))
//                .addOnSuccessListener {
//                    input.text.clear()
//                    verify.dismiss()
//                    deleteAccountData(user)
//                }
//                .addOnFailureListener { e ->
//                    verify.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = true
//                    verify.getButton(AlertDialog.BUTTON_NEGATIVE).isEnabled = true
//                    verify.setCancelable(true)
//                    input.error = "Verification failed: ${e.message}"
//                }
//        }
//    }
//
//    private fun deleteAccountData(user: FirebaseUser) {
//        val ctx = requireContext()
//        val uid = user.uid
//        val db = FirebaseFirestore.getInstance()
//        val doc = db.collection("users").document(uid)
//        val progress = AlertDialog.Builder(ctx).setTitle("Deleting account")
//            .setMessage("Removing saved movies and profile. Keep the app open.")
//            .setCancelable(false).create()
//        progress.show()
//        fun fail(e: Exception) {
//            progress.dismiss()
//            Toast.makeText(ctx.applicationContext, "Deletion incomplete. Some data may already be removed. Retry: ${e.message}", Toast.LENGTH_LONG).show()
//        }
//        // Small batches avoid large requests when movie documents contain posters.
//        fun deleteNextBatch() {
//            if (auth.currentUser?.uid != uid) {
//                fail(IllegalStateException("Account changed."))
//                return
//            }
//            doc.collection("movies").limit(20).get(Source.SERVER)
//                .addOnSuccessListener { snapshot ->
//                    if (snapshot.isEmpty) {
//                        doc.delete().addOnSuccessListener {
//                            // Prevent legacy movies from being re-imported if Auth deletion fails.
//                            ctx.getSharedPreferences("smubi_movies_$uid", Context.MODE_PRIVATE).edit().clear().apply()
//                            user.delete().addOnSuccessListener {
//                                ctx.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE).edit().remove("PHOTO_$uid").apply()
//                                progress.dismiss()
//                                Toast.makeText(ctx.applicationContext, "Account deleted", Toast.LENGTH_SHORT).show()
//                                if (isAdded) goToLogin()
//                            }.addOnFailureListener { fail(it) }
//                        }.addOnFailureListener { fail(it) }
//                    } else {
//                        val batch = db.batch()
//                        snapshot.documents.forEach { batch.delete(it.reference) }
//                        batch.commit().addOnSuccessListener { deleteNextBatch() }
//                            .addOnFailureListener { fail(it) }
//                    }
//                }.addOnFailureListener { fail(it) }
//        }
//        deleteNextBatch()
//    }
//
//    private fun goToLogin() {
//        val intent = Intent(requireContext(), LoginActivity::class.java)
//        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//        startActivity(intent)
//        requireActivity().finish()
//    }
//}

//package com.example.login
//
//import android.content.Context
//import android.content.Intent
//import android.net.Uri
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.widget.Button
//import android.widget.EditText
//import android.text.InputType
//import com.google.firebase.auth.EmailAuthProvider
//import com.google.firebase.auth.FirebaseUser
//import com.google.firebase.firestore.FirebaseFirestore
//import com.google.firebase.firestore.Source
//import android.widget.ImageView
//import android.widget.LinearLayout
//import android.widget.TextView
//import android.widget.Toast
//import androidx.appcompat.app.AlertDialog
//import androidx.fragment.app.Fragment
//import com.google.firebase.auth.FirebaseAuth
//
//class ProfileFragment : Fragment(R.layout.fragment_profile) {
//
//    private lateinit var auth: FirebaseAuth
//    private var summaryListener: com.google.firebase.firestore.ListenerRegistration? = null
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//        auth = FirebaseAuth.getInstance()
//        val summaryStore = MovieStore(requireContext())
//        summaryListener = summaryStore.observeMovies({
//            val movies = summaryStore.getMovies()
//            val watched = movies.count { it.category == "Watched" }
//            val pending = movies.count { it.category == "To Watch" }
//            val favorites = movies.count { it.category == "Watched" && it.isFavorite }
//            this.view?.findViewById<TextView>(R.id.tvMovieSummary)?.text = "$watched Watched  ·  $pending To Watch  ·  $favorites Favorites"
//        }, { this.view?.findViewById<TextView>(R.id.tvMovieSummary)?.text = "Movie summary unavailable" })
//
//        // Manage Account -> redirects to ManageAccountActivity
//        view.findViewById<LinearLayout>(R.id.btnManageAccount)?.setOnClickListener {
//            startActivity(Intent(requireContext(), ManageAccount::class.java))
//        }
//
//        // See Analytics
//        view.findViewById<LinearLayout>(R.id.btnSeeAnalytics)?.setOnClickListener {
//            startActivity(Intent(requireContext(), AnalyticsActivity::class.java))
//        }
//
//        // Delete Account -> shows dialog_delete_acc
//        view.findViewById<LinearLayout>(R.id.btnDeleteAccount)?.setOnClickListener {
//            showDeleteAccountDialog()
//        }
//
//        // Log Out -> shows dialog_logout
//        view.findViewById<LinearLayout>(R.id.btnLogout)?.setOnClickListener {
//            showLogoutDialog()
//        }
//    }

//    override fun onDestroyView() {
//        summaryListener?.remove()
//        summaryListener = null
//        super.onDestroyView()
//    }
//
//    override fun onResume() {
//        super.onResume()
//        loadUserProfile()
//    }
//
//    private fun loadUserProfile() {
//        val view = view ?: return
//        val currentUser = auth.currentUser
//        val name = currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "User"
//
//        val email = currentUser?.email ?: "No email"
//
//        view.findViewById<TextView>(R.id.tvWelcome)?.text = "Hello, $name!"
//        view.findViewById<TextView>(R.id.tvDisplayName)?.text = name
//        view.findViewById<TextView>(R.id.tvEmail)?.text = email
//
//        val uid = currentUser?.uid
//        val ivUserProfile = view.findViewById<ImageView>(R.id.ivUserProfile)
//        if (uid != null && ivUserProfile != null) {
//            val savedPhotoUri = requireContext()
//                .getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
//                .getString("PHOTO_$uid", null)
//
//            if (savedPhotoUri != null) {
//                try {
//                    ivUserProfile.setImageURI(Uri.parse(savedPhotoUri))
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                }
//            }
//        }
//    }
//
//    private fun showLogoutDialog() {
//        val dialogView = LayoutInflater.from(requireContext())
//            .inflate(R.layout.dialog_logout, null)
//
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        dialogView.findViewById<Button>(R.id.btnNo).setOnClickListener {
//            dialog.dismiss()
//        }
//
//        dialogView.findViewById<Button>(R.id.btnYes).setOnClickListener {
//            dialog.dismiss()
//            auth.signOut()
//            goToLogin()
//        }
//
//        dialog.show()
//    }
//
//    private fun showDeleteAccountDialog() {
//        val dialogView = LayoutInflater.from(requireContext())
//            .inflate(R.layout.dialog_delete_acc, null)
//
//        val dialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        dialogView.findViewById<Button>(R.id.btnNo).setOnClickListener {
//            dialog.dismiss()
//        }
//
//        dialogView.findViewById<Button>(R.id.btnYes).setOnClickListener {
//            dialog.dismiss()
//            confirmPasswordAndDelete()
//        }
//
//        dialog.show()
//    }
//
//    private fun confirmPasswordAndDelete() {
//        val user = auth.currentUser ?: return
//        val email = user.email ?: return
//        val ctx = requireContext()
//        val input = EditText(ctx).apply {
//            hint = "Enter your password"
//            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
//        }
//        val frame = android.widget.FrameLayout(ctx).apply {
//            val pad = (24 * resources.displayMetrics.density).toInt()
//            setPadding(pad, 0, pad, 0)
//            addView(input)
//        }
//        val verify = AlertDialog.Builder(ctx)
//            .setTitle("Confirm password")
//            .setMessage("This permanently deletes your account and saved movies.")
//            .setView(frame)
//            .setNegativeButton("Cancel", null)
//            .setPositiveButton("Delete account", null)
//            .create()
//        verify.show()
//        verify.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
//            val password = input.text.toString()
//            if (password.isEmpty()) {
//                input.error = "Enter your password"
//                return@setOnClickListener
//            }
//            verify.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
//            verify.getButton(AlertDialog.BUTTON_NEGATIVE).isEnabled = false
//            verify.setCancelable(false)
//            user.reauthenticate(EmailAuthProvider.getCredential(email, password))
//                .addOnSuccessListener {
//                    input.text.clear()
//                    verify.dismiss()
//                    deleteAccountData(user)
//                }
//                .addOnFailureListener { e ->
//                    verify.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = true
//                    verify.getButton(AlertDialog.BUTTON_NEGATIVE).isEnabled = true
//                    verify.setCancelable(true)
//                    input.error = "Verification failed: ${e.message}"
//                }
//        }
//    }
//
//    private fun deleteAccountData(user: FirebaseUser) {
//        val ctx = requireContext()
//        val uid = user.uid
//        val db = FirebaseFirestore.getInstance()
//        val doc = db.collection("users").document(uid)
//        val progress = AlertDialog.Builder(ctx).setTitle("Deleting account")
//            .setMessage("Removing saved movies and profile. Keep the app open.")
//            .setCancelable(false).create()
//        progress.show()
//        fun fail(e: Exception) {
//            progress.dismiss()
//            Toast.makeText(ctx.applicationContext, "Deletion incomplete. Some data may already be removed. Retry: ${e.message}", Toast.LENGTH_LONG).show()
//        }
//        // Small batches avoid large requests when movie documents contain posters.
//        fun deleteNextBatch() {
//            if (auth.currentUser?.uid != uid) {
//                fail(IllegalStateException("Account changed."))
//                return
//            }
//            doc.collection("movies").limit(20).get(Source.SERVER)
//                .addOnSuccessListener { snapshot ->
//                    if (snapshot.isEmpty) {
//                        doc.delete().addOnSuccessListener {
//                            // Prevent legacy movies from being re-imported if Auth deletion fails.
//                            ctx.getSharedPreferences("smubi_movies_$uid", Context.MODE_PRIVATE).edit().clear().apply()
//                            user.delete().addOnSuccessListener {
//                                ctx.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE).edit().remove("PHOTO_$uid").apply()
//                                progress.dismiss()
//                                Toast.makeText(ctx.applicationContext, "Account deleted", Toast.LENGTH_SHORT).show()
//                                if (isAdded) goToLogin()
//                            }.addOnFailureListener { fail(it) }
//                        }.addOnFailureListener { fail(it) }
//                    } else {
//                        val batch = db.batch()
//                        snapshot.documents.forEach { batch.delete(it.reference) }
//                        batch.commit().addOnSuccessListener { deleteNextBatch() }
//                            .addOnFailureListener { fail(it) }
//                    }
//                }.addOnFailureListener { fail(it) }
//        }
//        deleteNextBatch()
//    }
//
//    private fun goToLogin() {
//        val intent = Intent(requireContext(), LoginActivity::class.java)
//        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//        startActivity(intent)
//        requireActivity().finish()
//    }
//}

