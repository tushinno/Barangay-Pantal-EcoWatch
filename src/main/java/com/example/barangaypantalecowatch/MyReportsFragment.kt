package com.example.barangaypantalecowatch

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MyReportsFragment : Fragment(R.layout.fragment_my_reports) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Setup the RecyclerView
        val recyclerView = view.findViewById<RecyclerView>(R.id.rv_my_reports)
        recyclerView.layoutManager = LinearLayoutManager(context)

        // 2. Requirement: Create Dummy Data for expected output
        val myDummyReports = listOf(
            Report(
                id = "1",
                category = "GARBAGE PILE",
                location = "Purok 4, Pantal",
                description = "Clogged drainage due to heavy trash build up.",
                timestamp = "10 mins ago",
                status = "Pending",
                imageResId = R.drawable.bpe_logo
            ),
            Report(
                id = "2",
                category = "ILLEGAL DUMPING",
                location = "Purok 6, Vacant Lot",
                description = "Large furniture dumped on the sidewalk.",
                timestamp = "Yesterday",
                status = "Cleaned",
                imageResId = R.drawable.bpe_logo
            )
        )

        // 3. Set the Adapter
        recyclerView.adapter = ReportAdapter(myDummyReports)
    } // This was the missing brace!
}