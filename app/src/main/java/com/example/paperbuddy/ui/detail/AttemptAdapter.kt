package com.example.paperbuddy.ui.detail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.paperbuddy.R
import com.example.paperbuddy.data.local.Attempt
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AttemptsAdapter(
    private var attempts: List<Attempt> = emptyList(),
    private val onAttemptClicked: (Attempt) -> Unit // 1. Added Click Listener Callback
) : RecyclerView.Adapter<AttemptsAdapter.AttemptViewHolder>() {

    class AttemptViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(R.id.tv_attempt_date)
        val tvScore: TextView = view.findViewById(R.id.tv_attempt_score)
        val tvPercentage: TextView = view.findViewById(R.id.tv_attempt_percentage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttemptViewHolder {
        // Using your layout name: item_attempt_layout
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_attempt_layout, parent, false)
        return AttemptViewHolder(view)
    }

    override fun onBindViewHolder(holder: AttemptViewHolder, position: Int) {
        val attempt = attempts[position]

        // Format Date
        val dateFormat = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
        holder.tvDate.text = dateFormat.format(Date(attempt.timestamp))

        // Set Score
        holder.tvScore.text = "Score: ${attempt.summary.score}/${attempt.summary.totalQuestions}"

        // Set Percentage
        val percentage = attempt.summary.percentage.toInt()
        holder.tvPercentage.text = "$percentage%"

        // Color coding for percentage
        val color = when {
            percentage >= 80 -> 0xFF4CAF50.toInt() // Green
            percentage >= 50 -> 0xFFFFC107.toInt() // Amber
            else -> 0xFFCF6679.toInt()             // Red
        }
        holder.tvPercentage.setTextColor(color)

        // 2. Trigger the callback when the item is clicked
        holder.itemView.setOnClickListener {
            onAttemptClicked(attempt)
        }
    }

    override fun getItemCount() = attempts.size

    fun updateList(newAttempts: List<Attempt>) {
        attempts = newAttempts
        notifyDataSetChanged()
    }
}