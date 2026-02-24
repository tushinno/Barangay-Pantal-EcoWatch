package com.example.barangaypantalecowatch

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val databaseUrl = "https://barangay-pantal-ecowatch-c0186-default-rtdb.asia-southeast1.firebasedatabase.app/"

    private lateinit var etFirstName: TextInputEditText
    private lateinit var etLastName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etStreet: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etConfirmPass: TextInputEditText
    private lateinit var cbAgreeAll: CheckBox
    private lateinit var btnRegister: Button
    private lateinit var tvViewTerms: TextView
    private lateinit var tvViewPrivacy: TextView
    private lateinit var tvBackToLogin: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        // Initialize Views
        etFirstName = findViewById(R.id.et_first_name)
        etLastName = findViewById(R.id.et_last_name)
        etEmail = findViewById(R.id.et_email)
        etStreet = findViewById(R.id.et_street)
        etPassword = findViewById(R.id.et_password)
        etConfirmPass = findViewById(R.id.et_confirm_password)
        cbAgreeAll = findViewById(R.id.cb_agree_all)
        btnRegister = findViewById(R.id.btn_register)
        tvViewTerms = findViewById(R.id.tv_view_terms)
        tvViewPrivacy = findViewById(R.id.tv_view_privacy)
        tvBackToLogin = findViewById(R.id.tv_back_to_login)
        progressBar = findViewById(R.id.progressBar)

        // Set Click Listeners
        tvViewTerms.setOnClickListener { showPolicyModal("Terms & Conditions", getTermsText()) }
        tvViewPrivacy.setOnClickListener { showPolicyModal("Privacy Policy", getPrivacyText()) }
        tvBackToLogin.setOnClickListener { finish() }

        // Form Validation Logic
        val validationWatcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { validateForm() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        val inputs = listOf(etFirstName, etLastName, etEmail, etStreet, etPassword, etConfirmPass)
        inputs.forEach { it.addTextChangedListener(validationWatcher) }
        cbAgreeAll.setOnCheckedChangeListener { _, _ -> validateForm() }

        btnRegister.setOnClickListener {
            checkDuplicateAndRegister()
        }
    }

    private fun checkDuplicateAndRegister() {
        val fName = etFirstName.text.toString().trim()
        val lName = etLastName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()

        setLoading(true)

        // 1. Check Database for duplicate names
        val dbRef = FirebaseDatabase.getInstance(databaseUrl).getReference("users")
        dbRef.orderByChild("lastName").equalTo(lName)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    var isDuplicate = false
                    for (user in snapshot.children) {
                        val existingFirstName = user.child("firstName").getValue(String::class.java)
                        if (existingFirstName?.equals(fName, ignoreCase = true) == true) {
                            isDuplicate = true
                            break
                        }
                    }

                    if (isDuplicate) {
                        setLoading(false)
                        Toast.makeText(this@RegisterActivity, "A resident with this name is already registered.", Toast.LENGTH_LONG).show()
                    } else {
                        // 2. If name is unique, proceed to create account
                        registerWithEmail(email, password)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    setLoading(false)
                    Toast.makeText(this@RegisterActivity, "Database Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun registerWithEmail(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                // 3. Account created, now SEND VERIFICATION EMAIL
                val user = auth.currentUser
                user?.sendEmailVerification()?.addOnCompleteListener { verifyTask ->
                    if (verifyTask.isSuccessful) {
                        // 4. Save user data only after email sends successfully
                        saveUserDataToFirebase()
                    } else {
                        setLoading(false)
                        Toast.makeText(this, "Failed to send verification email: ${verifyTask.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
            } else {
                setLoading(false)
                val msg = if (task.exception is FirebaseAuthUserCollisionException) {
                    "This email is already in use."
                } else {
                    "Registration Failed: ${task.exception?.message}"
                }
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun saveUserDataToFirebase() {
        val userId = auth.currentUser?.uid ?: return
        val userMap = mapOf(
            "uid" to userId,
            "firstName" to etFirstName.text.toString().trim(),
            "lastName" to etLastName.text.toString().trim(),
            "email" to etEmail.text.toString().trim(),
            "street" to etStreet.text.toString().trim(),
            "barangay" to "Pantal",
            "city" to "Dagupan",
            "province" to "Pangasinan",
            "role" to "resident",
            "createdAt" to System.currentTimeMillis()
        )

        FirebaseDatabase.getInstance(databaseUrl).getReference("users").child(userId).setValue(userMap)
            .addOnSuccessListener {
                setLoading(false)
                // Sign out immediately so they can't enter without verifying
                auth.signOut()

                Toast.makeText(this, "Registration Successful! Please check your email to verify your account.", Toast.LENGTH_LONG).show()
                finish() // Close register screen and return to login
            }.addOnFailureListener {
                setLoading(false)
                Toast.makeText(this, "Failed to save data: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun validateForm() {
        val fName = etFirstName.text.toString().trim()
        val lName = etLastName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val pass = etPassword.text.toString()
        val confirm = etConfirmPass.text.toString()
        val isChecked = cbAgreeAll.isChecked

        val isNameValid = fName.isNotEmpty() && lName.isNotEmpty()
        val isEmailValid = Patterns.EMAIL_ADDRESS.matcher(email).matches()
        val isPassValid = pass.length >= 6 && pass == confirm

        btnRegister.isEnabled = isNameValid && isEmailValid && isPassValid && isChecked
        btnRegister.alpha = if (btnRegister.isEnabled) 1f else 0.5f
    }

    private fun setLoading(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnRegister.isEnabled = !isLoading
    }

    private fun showPolicyModal(title: String, content: String) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.modal_policy, null)
        view.findViewById<TextView>(R.id.modalTitle).text = title
        view.findViewById<TextView>(R.id.modalContent).text = content
        view.findViewById<Button>(R.id.btnAccept).setOnClickListener { dialog.dismiss() }
        dialog.setContentView(view)
        dialog.show()
    }

    // You can move these strings to strings.xml later for better organization
    private fun getTermsText() = "1. EcoWatch helps residents report environmental concerns...\n2. Provide accurate info..."
    private fun getPrivacyText() = "1. We collect name, email, and address for verification...\n2. Data is not sold..."
}