package com.example.barangaypantalecowatch

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class NoticeAdapter(private val noticeList: List<Notice>) : RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder>() {

    class NoticeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // These variable names must be consistent
        val tvTitle: TextView = view.findViewById(R.id.tv_notice_title)
        val tvDate: TextView = view.findViewById(R.id.tv_notice_date)
        val tvMessage: TextView = view.findViewById(R.id.tv_notice_content)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoticeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_notice, parent, false)
        return NoticeViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoticeViewHolder, position: Int) {
        val notice = noticeList[position]

        // Use the new variable names here
        holder.tvTitle.text = notice.title
        holder.tvDate.text = notice.date

        // IMPORTANT: In your Notice.kt data class, is the field named 'content' or 'message'?
        // Change '.content' to '.message' if your Notice.kt uses 'message'
        holder.tvMessage.text = notice.message
    }

    override fun getItemCount() = noticeList.size
}