package com.example.paperbuddy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PaperDao {

    // Insert a paper and its questions (in a single, safe transaction)
    @Transaction
    suspend fun insertPaperWithQuestions(paper: Paper, questions: List<Question>) {
        val paperId = insertPaper(paper)
        val questionsWithId = questions.map { it.copy(paperId = paperId.toInt()) }
        insertQuestions(questionsWithId)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaper(paper: Paper): Long // Returns the new paper's ID

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<Question>)

    // Get all papers (for the home screen list).
    // Flow automatically updates the UI when data changes.
    @Query("SELECT * FROM papers ORDER BY timestamp DESC")
    fun getAllPapers(): Flow<List<Paper>>

    @Query("DELETE FROM papers WHERE id = :paperId")
    suspend fun deletePaperById(paperId: Int)

    // Get a specific paper with all its questions (for the quiz/preview screen)
    @Transaction
    @Query("SELECT * FROM papers WHERE id = :paperId")
    fun getPaperWithQuestions(paperId: Int): Flow<PaperWithQuestions>
}
