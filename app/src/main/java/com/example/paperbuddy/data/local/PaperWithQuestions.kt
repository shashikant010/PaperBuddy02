package com.example.paperbuddy.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class PaperWithQuestions(
    @Embedded
    val paper: Paper,

    @Relation(
        parentColumn = "id",
        entityColumn = "paperId"
    )
    val questions: List<Question>
)