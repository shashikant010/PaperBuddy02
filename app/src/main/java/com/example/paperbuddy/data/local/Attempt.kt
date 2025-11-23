package com.example.paperbuddy.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.paperbuddy.data.local.QuizSummary
import com.example.paperbuddy.data.local.QuestionResult

@Entity(
    tableName = "attempts",
    foreignKeys = [
        ForeignKey(
            entity = Paper::class,
            parentColumns = ["id"], // Assuming your Paper entity has a primary key named 'id'
            childColumns = ["paperId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["paperId"])] // Speeds up lookup by paperId
)
data class Attempt(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val paperId: Int, // The ID of the paper attempted

    val timestamp: Long = System.currentTimeMillis(), // Good to know when they took it

    val summary: QuizSummary // This will be converted to JSON by your Converter
)