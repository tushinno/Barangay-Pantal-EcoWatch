package com.example.barangaypantalecowatch

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth

class login_page : AppCompatActivity() { // Ideally rename to LoginPage in the future

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login_page)

        auth = FirebaseAuth.getInstance()

        // Handle Window Insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login_page)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val emailInput = findViewById<EditText>(R.id.Email)
        val passwordInput = findViewById<EditText>(R.id.Password)
        val loginButton = findViewById<Button>(R.id.Login)
        val signUpText = findViewById<TextView>(R.id.SignUp)
        val forgotPasswordText = findViewById<TextView>(R.id.forgotPassword)

        // Disable button initially
        loginButton.isEnabled = false
        loginButton.alpha = 0.5f

        // 1. Text Watcher to enable button only when fields are filled
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val email = emailInput.text.toString().trim()
                val password = passwordInput.text.toString().trim()
                val emailValid = Patterns.EMAIL_ADDRESS.matcher(email).matches()
                val passwordValid = password.isNotEmpty()

                loginButton.isEnabled = emailValid && passwordValid
                loginButton.alpha = if (loginButton.isEnabled) 1f else 0.5f
            }
        }
        emailInput.addTextChangedListener(watcher)
        passwordInput.addTextChangedListener(watcher)

        // 2. LOGIN LOGIC WITH EMAIL VERIFICATION CHECK
        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser

                    // --- NEW SECURITY CHECK ---
                    if (user != null && user.isEmailVerified) {
                        // Email is verified, allow entry
                        Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    } else {
                        // Email NOT verified, block entry
                        auth.signOut() // Force logout
                        showVerificationDialog()
                    }
                    // --------------------------
                } else {
                    Toast.makeText(this, "Login Failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        // 3. Forgot Password Logic
        forgotPasswordText.setOnClickListener {
            val email = emailInput.text.toString().trim()

            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your email above first", Toast.LENGTH_SHORT).show()
            } else {
                auth.sendPasswordResetEmail(email).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        showSuccessDialog(email)
                    } else {
                        Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        // 4. Go to Register Page
        signUpText.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    // Displays dialog for Password Reset success
    private fun showSuccessDialog(email: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Reset Email Sent")
            .setMessage("We have sent a password reset link to $email. Please check your inbox.")
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    // Displays dialog when user tries to login without verifying email
    private fun showVerificationDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Email Not Verified")
            .setMessage("You must verify your email address before logging in. Please check your inbox for the verification link.")
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .setNeutralButton("Resend Email") { dialog, _ ->
                auth.currentUser?.sendEmailVerification()
                Toast.makeText(this, "Verification email sent again.", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .show()
    }
}