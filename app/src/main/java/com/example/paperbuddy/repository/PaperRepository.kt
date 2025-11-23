package com.example.paperbuddy.repository

import com.example.paperbuddy.data.local.Paper
import com.example.paperbuddy.data.local.PaperDao
import com.example.paperbuddy.data.local.PaperWithQuestions
import com.example.paperbuddy.data.local.Question
import kotlinx.coroutines.flow.Flow

class PaperRepository(private val paperDao: PaperDao) {

    // Get all papers for the home list
    val allPapers: Flow<List<Paper>> = paperDao.getAllPapers()

    // Save a new paper
    suspend fun savePaper(paper: Paper, questions: List<Question>) {
        paperDao.insertPaperWithQuestions(paper, questions)
    }

    // NEW: Get a specific paper and its questions for the Quiz
    fun getPaper(paperId: Int): Flow<PaperWithQuestions> {
        return paperDao.getPaperWithQuestions(paperId)
    }
    suspend fun deletePaper(paperId: Int) {
        paperDao.deletePaperById(paperId)
    }
}