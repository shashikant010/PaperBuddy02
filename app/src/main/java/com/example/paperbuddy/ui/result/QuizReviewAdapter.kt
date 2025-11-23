package com.example.paperbuddy.ui.result

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.paperbuddy.R
import com.example.paperbuddy.data.local.QuestionResult

// Import your QuestionResult and related models here

class QuizReviewAdapter(private val results: List<QuestionResult>) :
    RecyclerView.Adapter<QuizReviewAdapter.ReviewViewHolder>() {

    inner class ReviewViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvQuestionNo: TextView = itemView.findViewById(R.id.tv_question_number)
        val tvQuestionText: TextView = itemView.findViewById(R.id.tv_question_text)
        val ivStatus: ImageView = itemView.findViewById(R.id.iv_status_icon)
        val llOptions: LinearLayout = itemView.findViewById(R.id.ll_options_container)
        val tvFeedback: TextView = itemView.findViewById(R.id.tv_result_feedback)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_question_review, parent, false)
        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        val item = results[position]
        val context = holder.itemView.context

        // 1. Basic Info
        holder.tvQuestionNo.text = "${position + 1}"
        holder.tvQuestionText.text = item.question.questionText

        // 2. Status Icon & Feedback Logic
        if (item.isCorrect) {
            holder.ivStatus.setImageResource(R.drawable.ic_check_circle_24) // Ensure you have this drawable
            holder.ivStatus.setColorFilter(Color.parseColor("#4CAF50")) // Green
            holder.tvFeedback.text = "Correct"
            holder.tvFeedback.setTextColor(Color.parseColor("#4CAF50"))
        } else if (item.userAnswer == "Skipped" || item.userAnswer.isNullOrEmpty()) {
            holder.ivStatus.setImageResource(R.drawable.ic_info_24) // Ensure you have this drawable
            holder.ivStatus.setColorFilter(Color.parseColor("#FFC107")) // Yellow
            holder.tvFeedback.text = "Skipped - Correct: ${item.question.correctAnswer}"
            holder.tvFeedback.setTextColor(Color.parseColor("#FFC107"))
        } else {
            holder.ivStatus.setImageResource(R.drawable.ic_cancel_24) // Ensure you have this drawable
            holder.ivStatus.setColorFilter(Color.parseColor("#F44336")) // Red
            holder.tvFeedback.text = "Wrong - Correct: ${item.question.correctAnswer}"
            holder.tvFeedback.setTextColor(Color.parseColor("#F44336"))
        }

        // 3. Render Options
        holder.llOptions.removeAllViews()
        item.question.options.forEach { optionText ->
            val optionView = TextView(context)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, 0, 16)
            optionView.layoutParams = params
            optionView.setPadding(32, 24, 32, 24)
            optionView.text = optionText
            optionView.textSize = 14f

            // Default Style
            optionView.setTextColor(Color.parseColor("#E0E0E0"))
            optionView.setBackgroundResource(R.drawable.bg_option_neutral) // Create a simple rounded stroke drawable

            val isUserSelected = optionText == item.userAnswer
            val isCorrectAnswer = optionText == item.question.correctAnswer

            // Logic for coloring
            if (isCorrectAnswer) {
                // Always highlight the correct answer in Green
                optionView.setBackgroundColor(Color.parseColor("#334CAF50")) // Transparent Green bg
                optionView.setTextColor(Color.parseColor("#4CAF50"))
            }

            if (isUserSelected) {
                if (item.isCorrect) {
                    // User picked right (already handled by isCorrectAnswer logic above mostly, but enforce stroke)
                    optionView.setBackgroundResource(R.drawable.bg_option_correct_stroke)
                } else {
                    // User picked wrong -> Red
                    optionView.setBackgroundColor(Color.parseColor("#33F44336")) // Transparent Red bg
                    optionView.setTextColor(Color.parseColor("#F44336"))
                }
            }

            holder.llOptions.addView(optionView)
        }
    }

    override fun getItemCount() = results.size
}