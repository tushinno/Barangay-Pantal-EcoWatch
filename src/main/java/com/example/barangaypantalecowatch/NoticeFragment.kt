package com.example.barangaypantalecowatch

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class NoticeFragment : Fragment(R.layout.fragment_notice) {

    private lateinit var database: DatabaseReference
    private lateinit var noticeList: MutableList<Notice>
    private lateinit var adapter: NoticeAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Initialize RecyclerView
        val recyclerView = view.findViewById<RecyclerView>(R.id.rv_notices)
        recyclerView.layoutManager = LinearLayoutManager(context)

        // 2. Setup Adapter with an empty list initially
        noticeList = mutableListOf()
        adapter = NoticeAdapter(noticeList)
        recyclerView.adapter = adapter

        // 3. Initialize Firebase Reference
        database = FirebaseDatabase.getInstance().getReference("notices")

        // 4. Fetch live data
        fetchNoticesFromFirebase()
    }

    private fun fetchNoticesFromFirebase() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                noticeList.clear()
                for (noticeSnapshot in snapshot.children) {
                    val notice = noticeSnapshot.getValue(Notice::class.java)

                    // Only add notices that are NOT archived
                    if (notice != null && notice.isArchived == false) {
                        noticeList.add(notice)
                    }
                }

                // Show newest notices at the top
                noticeList.reverse()
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Database Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}