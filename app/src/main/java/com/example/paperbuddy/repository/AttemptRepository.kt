package com.example.paperbuddy.repository

import com.example.paperbuddy.data.local.Attempt
import com.example.paperbuddy.data.local.AttemptDao
import kotlinx.coroutines.flow.Flow

class AttemptRepository(private val attemptDao: AttemptDao) {

    suspend fun saveAttempt(attempt: Attempt) {
        attemptDao.insertAttempt(attempt)
    }

    fun getAttemptsForPaper(paperId: Int): Flow<List<Attempt>> {
        return attemptDao.getAttemptsForPaper(paperId)
    }

    suspend fun getLatestAttempt(paperId: Int): Attempt? {
        return attemptDao.getLatestAttempt(paperId)
    }
}