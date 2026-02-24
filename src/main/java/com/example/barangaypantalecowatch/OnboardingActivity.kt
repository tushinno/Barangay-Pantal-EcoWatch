package com.example.barangaypantalecowatch

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class OnboardingActivity : AppCompatActivity() {

    private var currentStep = 0
    private val PREFS_NAME = "eco_prefs"
    private val ONBOARDING_KEY = "has_seen_onboarding"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPrefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Check if user already finished onboarding or is logged in
        val user: FirebaseUser? = FirebaseAuth.getInstance().currentUser
        if (sharedPrefs.getBoolean(ONBOARDING_KEY, false) || user != null) {
            startNextScreen(user)
            finish()
            return
        }

        setContentView(R.layout.activity_onboarding)

        val ivImg = findViewById<ImageView>(R.id.iv_onboarding_img)
        val tvTitle = findViewById<TextView>(R.id.tv_onboarding_title)
        val tvDesc = findViewById<TextView>(R.id.tv_onboarding_desc)
        val tvIndicator = findViewById<TextView>(R.id.tv_page_indicator)
        val btnNext = findViewById<Button>(R.id.btn_next)
        val tvSkip = findViewById<TextView>(R.id.tv_skip)

        btnNext.setOnClickListener {
            if (currentStep < 2) {
                currentStep++
                updateUI(ivImg, tvTitle, tvDesc, tvIndicator, btnNext)
            } else {
                finishOnboarding()
            }
        }

        tvSkip.setOnClickListener { finishOnboarding() }
    }

    private fun updateUI(
        iv: ImageView,
        title: TextView,
        desc: TextView,
        indicator: TextView,
        btn: Button
    ) {
        when (currentStep) {
            1 -> {
                title.text = "Snap and Report"
                desc.text =
                    "Take a photo of environmental issues and send them directly to barangay officials."
                indicator.text = "○ ● ○"
                // iv.setImageResource(R.drawable.img_onboarding_2)
            }
            2 -> {
                title.text = "Track Cleanups"
                desc.text =
                    "Stay updated as your report moves from 'Pending' to 'Cleaned' in real-time."
                indicator.text = "○ ○ ●"
                btn.text = "Get Started"
                // iv.setImageResource(R.drawable.img_onboarding_3)
            }
        }
    }

    private fun finishOnboarding() {
        // Save that user has completed onboarding
        val sharedPrefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        sharedPrefs.edit().putBoolean(ONBOARDING_KEY, true).apply()

        val user: FirebaseUser? = FirebaseAuth.getInstance().currentUser
        startNextScreen(user)
        finish()
    }

    // Fix parameter type: FirebaseUser? instead of FirebaseAuth?
    private fun startNextScreen(user: FirebaseUser?) {
        val intent = if (user != null) {
            // User already logged in -> go to main
            Intent(this, MainActivity::class.java)
        } else {
            // Not logged in -> go to login
            Intent(this, login_page::class.java)
        }
        startActivity(intent)
    }
}
