package com.example.barangaypantalecowatch

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class ReportAdapter(private val reportList: List<Report>) :
    RecyclerView.Adapter<ReportAdapter.ReportViewHolder>() {

    class ReportViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val category: TextView = view.findViewById(R.id.tv_category)
        val location: TextView = view.findViewById(R.id.tv_location)
        val status: TextView = view.findViewById(R.id.tv_status_badge)
        val image: ImageView = view.findViewById(R.id.iv_report_image)
        val time: TextView = view.findViewById(R.id.tv_timestamp)
        // Ensure you added this ID to your item_report.xml
        val viewDetails: TextView? = view.findViewById(R.id.tv_view_details)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_report, parent, false)
        return ReportViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val report = reportList[position]

        holder.category.text = report.category.uppercase()
        holder.location.text = report.location
        holder.status.text = report.status
        holder.time.text = report.timestamp
        holder.image.setImageResource(report.imageResId)

        // 1. UI/UX Suggestion: Dynamic Status Colors
        when (report.status) {
            "Pending" -> holder.status.backgroundTintList =
                ContextCompat.getColorStateList(holder.itemView.context, R.color.orange)
            "In Progress" -> holder.status.backgroundTintList =
                ContextCompat.getColorStateList(holder.itemView.context, R.color.blue)
            "Cleaned" -> holder.status.backgroundTintList =
                ContextCompat.getColorStateList(holder.itemView.context, R.color.green)
        }

        // 2. AI Suggestion: View Details Click Listener
        // This makes the whole card clickable for better UX
        holder.itemView.setOnClickListener {
            Toast.makeText(
                holder.itemView.context,
                "Viewing details for: ${report.category} at ${report.location}",
                Toast.LENGTH_SHORT
            ).show()
        }

        // 3. AI Suggestion: Visual Consistency
        // If the category is "GARBAGE PILE", you could potentially swap the icon here
        // if you have specific drawables, for example:
        /*
        if (report.category.contains("GARBAGE", ignoreCase = true)) {
             holder.image.setImageResource(R.drawable.ic_garbage_custom)
        }
        */
    }

    override fun getItemCount() = reportList.size
}