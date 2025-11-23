package com.example.paperbuddy.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.paperbuddy.data.local.QuizSummary
import com.example.paperbuddy.data.local.QuestionResult


class Converters {
    private val gson = Gson()
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromQuizSummary(summary: QuizSummary): String {
        return gson.toJson(summary)
    }

    @TypeConverter
    fun toQuizSummary(json: String): QuizSummary {
        return gson.fromJson(json, QuizSummary::class.java)
    }
}