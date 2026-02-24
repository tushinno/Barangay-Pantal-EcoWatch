package com.example.barangaypantalecowatch

data class Report(
    val id: String,
    val category: String,
    val location: String,
    val description: String,
    val timestamp: String,
    val status: String, // "Pending", "In Progress", "Cleaned"
    val imageResId: Int // Placeholder for a drawable image
)