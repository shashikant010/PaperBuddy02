package com.example.paperbuddy.data.local

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import kotlinx.android.parcel.Parcelize

@Entity(
    tableName = "questions",
    // This creates a link between 'paperId' and the 'id' in the 'papers' table.
    foreignKeys = [
        ForeignKey(
            entity = Paper::class,
            parentColumns = ["id"],
            childColumns = ["paperId"],
            onDelete = ForeignKey.CASCADE // If a paper is deleted, delete all its questions
        )
    ]
)
@Parcelize
data class Question(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val paperId: Int, // The foreign key linking to the Paper
    val questionText: String,
    val questionType: String, // e.g., "MCQ" or "SHORT_ANSWER"

    // For MCQs, we'll store options. We'll need a TypeConverter for this.
    val options: List<String>,

    val correctAnswer: String
): Parcelable