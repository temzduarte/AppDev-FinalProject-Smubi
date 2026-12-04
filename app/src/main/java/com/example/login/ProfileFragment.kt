package com.example.login

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val currentUser = FirebaseAuth.getInstance().currentUser
        val intentName = activity?.intent?.getStringExtra("DISPLAY_NAME")

        val name = when {
            !intentName.isNullOrEmpty() -> intentName
            currentUser != null && !currentUser.displayName.isNullOrEmpty() -> currentUser.displayName
            else -> "User"
        }

        view.findViewById<TextView>(R.id.tvWelcome)?.text = "Hello, $name!"
    }
}
