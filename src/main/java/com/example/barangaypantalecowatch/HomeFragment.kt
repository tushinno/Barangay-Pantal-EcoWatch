package com.example.barangaypantalecowatch

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class HomeFragment : Fragment(R.layout.fragment_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Initialize the RecyclerView from fragment_home.xml
        val recyclerView = view.findViewById<RecyclerView>(R.id.rv_reports)

        // 2. Setup the Layout Manager (Essential for RecyclerView to work)
        recyclerView.layoutManager = LinearLayoutManager(context)

        // 3. Create Sample Data (Simulating what would come from a database)
        val reportList = mutableListOf(
            Report(
                id = "1",
                category = "Garbage Pile",
                location = "Purok 4, Pantal",
                description = "Basura sa tapat ng waiting shed.",
                timestamp = "10 mins ago",
                status = "Pending",
                imageResId = R.drawable.bpe_logo // Using your logo as a placeholder
            ),
            Report(
                id = "2",
                category = "Clogged Drainage",
                location = "Purok 2, Near Bridge",
                description = "Blocked drain causing minor flood.",
                timestamp = "2 hours ago",
                status = "In Progress",
                imageResId = R.drawable.bpe_logo
            ),
            Report(
                id = "3",
                category = "Illegal Dumping",
                location = "Purok 6, Vacant Lot",
                description = "Plastic waste dumped at night.",
                timestamp = "Yesterday",
                status = "Cleaned",
                imageResId = R.drawable.bpe_logo
            )
        )

        // 4. Set the Adapter
        val adapter = ReportAdapter(reportList)
        recyclerView.adapter = adapter

        // 5. Setup the Floating Action Button (FAB)
        val fab = view.findViewById<FloatingActionButton>(R.id.fab_add_report)
        fab.setOnClickListener {
            // Navigate to the Report tab when clicked
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ReportFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}