package com.example.paperbuddy.ui.generate

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paperbuddy.ai.GeminiHelper
import com.example.paperbuddy.data.local.Paper
import com.example.paperbuddy.data.local.Question
import com.example.paperbuddy.repository.PaperRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch

class GenerateViewModel(private val repository: PaperRepository) : ViewModel() {

    private val geminiHelper = GeminiHelper()
    private val gson = Gson()

    private val _generationStatus = MutableLiveData<Result<Long>>() // Returns the new Paper ID
    val generationStatus: LiveData<Result<Long>> = _generationStatus

    fun createPaper(subject: String, topic: String, grade: String, time: Int, difficulty: String,numberOfQuestions:String) {
        viewModelScope.launch {
            try {
                // 1. Call Gemini
                val jsonResponse = geminiHelper.generatePaper(subject, topic, grade, difficulty,numberOfQuestions)

                if (jsonResponse.isNullOrBlank()) {
                    _generationStatus.value = Result.failure(Exception("AI returned empty response"))
                    return@launch
                }

                // 2. Parse JSON to Objects
                val typeToken = object : TypeToken<List<QuestionJson>>() {}.type
                val questionsJson: List<QuestionJson> = gson.fromJson(jsonResponse, typeToken)

                // 3. Create Paper Entity
                val newPaper = Paper(
                    subject = subject,
                    topic = topic,
                    classGrade = grade,
                    timeLimitMinutes = time,
                    difficulty = difficulty
                )

                // 4. Convert JSON objects to Room Entity Objects
                // Note: paperId is 0 for now, Room will assign it when inserted
                val roomQuestions = questionsJson.map { q ->
                    Question(
                        paperId = 0,
                        questionText = q.questionText,
                        questionType = q.questionType,
                        options = q.options,
                        correctAnswer = q.correctAnswer
                    )
                }

                // 5. Save to Database
                repository.savePaper(newPaper, roomQuestions)

                // We need the ID of the paper we just saved to navigate to it.
                // For simplicity, let's just say success. In a real app, repository.savePaper should return the ID.
                _generationStatus.value = Result.success(1L) // Placeholder ID

            } catch (e: Exception) {
                e.printStackTrace()
                _generationStatus.value = Result.failure(e)
            }
        }
    }

    // Helper data class for JSON parsing
    data class QuestionJson(
        val questionText: String,
        val questionType: String,
        val options: List<String>,
        val correctAnswer: String
    )
}

class GenerateViewModelFactory(private val repository: PaperRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GenerateViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GenerateViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}