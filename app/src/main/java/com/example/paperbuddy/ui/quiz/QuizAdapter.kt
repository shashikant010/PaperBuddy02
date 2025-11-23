package com.example.paperbuddy.ui.quiz

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.RecyclerView
import com.example.paperbuddy.R
import com.example.paperbuddy.data.local.Question
import com.google.android.material.textfield.TextInputLayout

class QuizAdapter(
    private val questions: List<Question>,
    private val onAnswerSelected: (Int, String) -> Unit // callback: (questionIndex, answer)
) : RecyclerView.Adapter<QuizAdapter.QuizViewHolder>() {

    // Store answers locally to handle scrolling/recycling
    private val userAnswers = mutableMapOf<Int, String>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuizViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_quiz_question, parent, false)
        return QuizViewHolder(view)
    }

    override fun onBindViewHolder(holder: QuizViewHolder, position: Int) {
        holder.bind(questions[position], position)
    }

    override fun getItemCount(): Int = questions.size

    inner class QuizViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvQuestion: TextView = itemView.findViewById(R.id.tv_question_text)
        private val rgOptions: RadioGroup = itemView.findViewById(R.id.rg_options)
        private val tilAnswer: TextInputLayout = itemView.findViewById(R.id.til_answer)

        fun bind(question: Question, position: Int) {
            tvQuestion.text = question.questionText

            // Reset views
            rgOptions.removeAllViews()
            rgOptions.setOnCheckedChangeListener(null) // Prevent triggering listener during bind

            // Logic: If options exist, it's MCQ. Otherwise, it's Short Answer.
            if (question.options.isNotEmpty()) {
                rgOptions.visibility = View.VISIBLE
                tilAnswer.visibility = View.GONE

                // Add RadioButtons dynamically
                question.options.forEach { option ->
                    val radioButton = RadioButton(itemView.context).apply {
                        text = option
                        setTextColor(itemView.context.getColor(android.R.color.white))
                        textSize = 16f
                        setPadding(16, 16, 16, 16)
                        id = View.generateViewId()
                    }
                    rgOptions.addView(radioButton)

                    // Restore previous selection if exists
                    if (userAnswers[position] == option) {
                        radioButton.isChecked = true
                    }
                }

                // Listen for changes
                rgOptions.setOnCheckedChangeListener { group, checkedId ->
                    val selectedButton = group.findViewById<RadioButton>(checkedId)
                    if (selectedButton != null) {
                        val answer = selectedButton.text.toString()
                        userAnswers[position] = answer
                        onAnswerSelected(position, answer)
                    }
                }

            } else {
                // Short Answer Mode
                rgOptions.visibility = View.GONE
                tilAnswer.visibility = View.VISIBLE

                val et = tilAnswer.editText
                et?.setText(userAnswers[position] ?: "")

                et?.addTextChangedListener { text ->
                    userAnswers[position] = text.toString()
                    onAnswerSelected(position, text.toString())
                }
            }
        }
    }
}