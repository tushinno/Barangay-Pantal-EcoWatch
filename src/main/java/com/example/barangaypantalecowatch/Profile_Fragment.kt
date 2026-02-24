package com.example.barangaypantalecowatch

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ProfileFragment : Fragment() {

    private lateinit var sharedPrefs: SharedPreferences
    private val PREFS_NAME = "eco_prefs"
    private val DARK_MODE_KEY = "dark_mode_enabled"

    // Firebase References
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        sharedPrefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Find UI elements - Fixed IDs to match your XML layout
        val tvFullName = view.findViewById<TextView>(R.id.profile_name)
        // Note: Ensure you add android:id="@+id/profile_email" to the second TextView in your XML
        val tvEmail = view.findViewById<TextView>(R.id.profile_email)
        val editProfile = view.findViewById<LinearLayout>(R.id.row_edit_profile)
        val logout = view.findViewById<LinearLayout>(R.id.row_logout)
        val darkModeSwitch = view.findViewById<SwitchMaterial>(R.id.switch_dark_mode)

        // Fetch User Data from Firebase
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val userRef = database.child("users").child(currentUser.uid)

            userRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        // Using safe calls and default values to prevent crashes
                        val firstName = snapshot.child("firstName").getValue(String::class.java) ?: ""
                        val lastName = snapshot.child("lastName").getValue(String::class.java) ?: ""
                        val email = snapshot.child("email").getValue(String::class.java) ?: ""

                        // Update UI - Correctly handles names like "De Guzman" or "Gino Andrei"
                        tvFullName.text = "$firstName $lastName"
                        if (tvEmail != null) {
                            tvEmail.text = email
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    if (context != null) {
                        Toast.makeText(context, "Database Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            })
        }

        // Initialize dark mode switch state
        darkModeSwitch.isChecked = sharedPrefs.getBoolean(DARK_MODE_KEY, false)

        // Edit Profile Logic
        editProfile.setOnClickListener {
            Toast.makeText(context, "Opening Profile Editor...", Toast.LENGTH_SHORT).show()
        }

        // Dark Mode Toggle Logic
        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            sharedPrefs.edit().putBoolean(DARK_MODE_KEY, isChecked).apply()
            val mode = if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            AppCompatDelegate.setDefaultNightMode(mode)
        }

        // Logout Logic
        logout.setOnClickListener {
            auth.signOut() // Sign out from Firebase
            val intent = Intent(activity, login_page::class.java)
            startActivity(intent)
            activity?.finish()
        }

        return view
    }
}