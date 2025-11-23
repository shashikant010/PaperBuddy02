package com.example.paperbuddy.ai

import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiHelper {

    // TODO: REVOKE YOUR OLD KEY AND PASTE THE NEW ONE HERE
    private val apiKey =  Secrets.GEMINI_API_KEY

    // List of models to try, prioritized by speed and cost
    private val availableModels = listOf(
        // FIXED: Using current, stable, and publicly supported model aliases
        "gemini-2.5-flash",      // Recommended for speed/cost (Replaces gemini-1.5-flash)
        "gemini-2.5-pro",        // Higher intelligence, better for complex JSON (Replaces gemini-1.5-pro)
        "gemini-1.0-pro"         // Stable 1.0 Pro model (Replaces gemini-pro)
    )

    suspend fun generatePaper(
        subject: String,
        topic: String,
        grade: String,
        difficulty: String,
        numberOfQuestions: String
    ): String? = withContext(Dispatchers.IO) {

        val prompt = """
            Create a MCQ test paper for:
            Subject: $subject
            Topic: $topic
            Class/Grade: $grade
            Difficulty: $difficulty
            Total Questions: $numberOfQuestions
            
            Strictly return ONLY a valid JSON array. Do not add markdown formatting like ```json or ```.
            
            The JSON structure must be exactly this:
            [
              {
                "questionText": "The question string here",
                "questionType": "MCQ", 
                "options": ["Option A", "Option B", "Option C", "Option D"],
                "correctAnswer": "Option B"
              }
               
            ]
            
        """.trimIndent()

        // Iterate through the list of models until one works
        for (modelName in availableModels) {
            Log.d("GeminiHelper", "Attempting to generate with model: $modelName")

            try {
                val currentModel = GenerativeModel(
                    modelName = modelName,
                    apiKey = apiKey,
                    // You might want to increase 'temperature' slightly for creative generation
                    generationConfig = generationConfig {
                        temperature = 0.7f
                    }
                )

                val response = currentModel.generateContent(prompt)
                // Added a more robust way to clean JSON, as models often wrap it.
                val cleanResponse = response.text
                    ?.replace("```json", "")
                    ?.replace("```", "")
                    ?.trim()

                if (!cleanResponse.isNullOrEmpty()) {
                    Log.d("GeminiHelper", "Success with model: $modelName")
                    return@withContext cleanResponse
                }

            } catch (e: Exception) {
                // If this model fails, log it and let the loop continue to the next model
                Log.e("GeminiHelper", "Failed with $modelName: ${e.message}")
            }
        }

        // If we reach here, all models failed
        Log.e("GeminiHelper", "All models failed to generate content.")
        return@withContext null
    }
}