package com.example.paperbuddy.data.local

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// 1. Result for a single question
@Parcelize
data class QuestionResult(
    // Since this is in the same package (data.local) as your Question entity,
    // it will automatically find the Question class.
    val question: Question,
    val userAnswer: String?,
    val isCorrect: Boolean
) : Parcelable

// 2. The summary of the entire attempt
@Parcelize
data class QuizSummary(
    val score: Int,
    val totalQuestions: Int,
    val percentage: Float,
    val details: List<QuestionResult>
) : Parcelable