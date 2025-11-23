package com.example.paperbuddy.ui.quiz

import android.os.CountDownTimer
import android.os.Parcelable
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import com.example.paperbuddy.data.local.PaperWithQuestions
import com.example.paperbuddy.data.local.Question
import com.example.paperbuddy.repository.PaperRepository
import com.example.paperbuddy.data.local.QuizSummary
import com.example.paperbuddy.data.local.QuestionResult

// 1. Create a data class to hold the result of a specific question


class QuizViewModel(private val repository: PaperRepository) : ViewModel() {

    // LiveData for the paper details
    private val _paper = MutableLiveData<PaperWithQuestions>()

    // Timer State
    private val _timeRemaining = MutableLiveData<String>()
    val timeRemaining: LiveData<String> = _timeRemaining

    private val _isTimeUp = MutableLiveData<Boolean>(false)
    val isTimeUp: LiveData<Boolean> = _isTimeUp

    private var timer: CountDownTimer? = null

    // Store user answers: Map<QuestionIndex, AnswerString>
    val userAnswers = mutableMapOf<Int, String>()

    fun getPaper(paperId: Int): LiveData<PaperWithQuestions> {
        return repository.getPaper(paperId).asLiveData()
    }

    fun startTimer(minutes: Int) {
        if (timer != null) return // Timer already running

        val totalMillis = minutes * 60 * 1000L
        timer = object : CountDownTimer(totalMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val mins = millisUntilFinished / 1000 / 60
                val secs = millisUntilFinished / 1000 % 60
                _timeRemaining.value = String.format("%02d:%02d", mins, secs)
            }

            override fun onFinish() {
                _timeRemaining.value = "00:00"
                _isTimeUp.value = true
            }
        }.start()
    }

    // 3. Updated submitQuiz to return the QuizSummary object
    fun submitQuiz(questions: List<Question>): QuizSummary {
        var score = 0
        val resultDetails = mutableListOf<QuestionResult>()

        questions.forEachIndexed { index, question ->
            val userAnswer = userAnswers[index]

            // Check correctness (Handle null if user skipped question)
            val isCorrect = userAnswer != null &&
                    userAnswer.trim().equals(question.correctAnswer.trim(), ignoreCase = true)

            if (isCorrect) {
                score++
            }

            // Add detailed analysis for this question
            resultDetails.add(
                QuestionResult(
                    question = question,
                    userAnswer = userAnswer ?: "Skipped", // Or null, depending on your UI needs
                    isCorrect = isCorrect
                )
            )
        }

        // Calculate percentage
        val percentage = if (questions.isNotEmpty()) (score.toFloat() / questions.size) * 100 else 0f

        val summary = QuizSummary(
            score = score,
            totalQuestions = questions.size,
            percentage = percentage,
            details = resultDetails
        )


        // Return the comprehensive summary
        return summary;
    }

    override fun onCleared() {
        super.onCleared()
        timer?.cancel()
    }
}

class QuizViewModelFactory(private val repository: PaperRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuizViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return QuizViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}