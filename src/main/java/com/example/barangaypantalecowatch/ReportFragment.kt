package com.example.barangaypantalecowatch

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ReportFragment : Fragment() {

    // Database URL mula sa iyong Firebase Console
    private val databaseUrl = "https://barangay-pantal-ecowatch-c0186-default-rtdb.asia-southeast1.firebasedatabase.app/"

    private lateinit var auth: FirebaseAuth
    private lateinit var progressBar: ProgressBar
    private lateinit var submitButton: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_report, container, false)

        auth = FirebaseAuth.getInstance()

        // Initialize UI Elements
        val chipGroup = view.findViewById<ChipGroup>(R.id.cg_categories)
        val locationInput = view.findViewById<TextInputEditText>(R.id.et_location)
        val descriptionInput = view.findViewById<TextInputEditText>(R.id.et_issue_description)
        submitButton = view.findViewById<Button>(R.id.btn_submit_report)
        progressBar = view.findViewById(R.id.progressBar)

        // Bypass muna ang photo selection click
        val uploadBox = view.findViewById<FrameLayout>(R.id.btn_choose_file)
        uploadBox.setOnClickListener {
            Toast.makeText(context, "Photo upload is temporarily disabled (Bypass Mode)", Toast.LENGTH_SHORT).show()
        }

        // Auto-Tagging simulation
        locationInput.setOnClickListener {
            locationInput.setText("Pantal District, 16.0401° N, 120.3340° E")
            Toast.makeText(context, "Location tagged!", Toast.LENGTH_SHORT).show()
        }

        submitButton.setOnClickListener {
            val selectedChipId = chipGroup.checkedChipId
            val location = locationInput.text.toString().trim()
            val description = descriptionInput.text.toString().trim()

            // Validation (Tinanggal muna ang image check para sa bypass)
            if (selectedChipId == View.NO_ID) {
                Toast.makeText(context, "Please select a category", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (location.isEmpty()) {
                locationInput.error = "Location is required"
                return@setOnClickListener
            }

            val category = view.findViewById<Chip>(selectedChipId).text.toString()

            // Direkta na tayo sa pag-save sa Database
            saveReportToDatabase(category, location, description, chipGroup, locationInput, descriptionInput)
        }

        return view
    }

    private fun saveReportToDatabase(category: String, loc: String, desc: String, cg: ChipGroup, li: TextInputEditText, di: TextInputEditText) {
        setLoading(true)

        val userId = auth.currentUser?.uid ?: "anonymous"
        val reportRef = FirebaseDatabase.getInstance(databaseUrl).getReference("reports")
        val reportId = reportRef.push().key ?: return

        val reportData = mapOf(
            "reportId" to reportId,
            "reporterUid" to userId,
            "category" to category,
            "location" to loc,
            "description" to desc,
            "imageUrl" to "no_image_bypassed", // Placeholder muna
            "status" to "Pending",
            "timestamp" to System.currentTimeMillis()
        )

        reportRef.child(reportId).setValue(reportData)
            .addOnSuccessListener {
                setLoading(false)
                Toast.makeText(context, "Report Sent! (Text Only)", Toast.LENGTH_LONG).show()

                // Clear Form
                cg.clearCheck()
                li.text?.clear()
                di.text?.clear()
            }
            .addOnFailureListener {
                setLoading(false)
                Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setLoading(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        submitButton.isEnabled = !isLoading
    }
}