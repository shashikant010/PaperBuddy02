package com.example.paperbuddy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AttemptDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: Attempt)

    // Get all attempts for a specific paper (e.g., to show history)
    @Query("SELECT * FROM attempts WHERE paperId = :paperId ORDER BY timestamp DESC")
    fun getAttemptsForPaper(paperId: Int): Flow<List<Attempt>>

    // Get the most recent attempt
    @Query("SELECT * FROM attempts WHERE paperId = :paperId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestAttempt(paperId: Int): Attempt?
}