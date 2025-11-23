package com.example.paperbuddy.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.paperbuddy.R
import com.example.paperbuddy.data.local.Paper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PaperAdapter(private val onPaperClicked: (Paper) -> Unit) :
    ListAdapter<Paper, PaperAdapter.PaperViewHolder>(PaperDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaperViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_paper, parent, false)
        return PaperViewHolder(view, onPaperClicked)
    }

    override fun onBindViewHolder(holder: PaperViewHolder, position: Int) {
        val paper = getItem(position)
        holder.bind(paper)
    }

    class PaperViewHolder(itemView: View, val onPaperClicked: (Paper) -> Unit) :
        RecyclerView.ViewHolder(itemView) {
        private val tvSubject: TextView = itemView.findViewById(R.id.tv_subject_title)
        private val tvDate: TextView = itemView.findViewById(R.id.tv_date)

        fun bind(paper: Paper) {
            tvSubject.text = "${paper.subject} - ${paper.topic}"

            // Format timestamp to readable date
            val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            tvDate.text = sdf.format(Date(paper.timestamp))

            itemView.setOnClickListener {
                onPaperClicked(paper)
            }
        }
    }

    class PaperDiffCallback : DiffUtil.ItemCallback<Paper>() {
        override fun areItemsTheSame(oldItem: Paper, newItem: Paper): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Paper, newItem: Paper): Boolean {
            return oldItem == newItem
        }
    }
}