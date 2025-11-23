package com.example.paperbuddy.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.paperbuddy.data.local.AppDatabase
import com.example.paperbuddy.data.local.Attempt
import com.example.paperbuddy.data.local.PaperWithQuestions
import com.example.paperbuddy.repository.AttemptRepository
import com.example.paperbuddy.repository.PaperRepository
import kotlinx.coroutines.launch

class PaperDetailViewModel(private val repository: PaperRepository,private val attemptRepository: AttemptRepository) : ViewModel() {

    fun getPaperDetails(paperId: Int): LiveData<PaperWithQuestions> {
        return repository.getPaper(paperId).asLiveData()
    }
    // New function to get attempts
    fun getAttempts(paperId: Int): LiveData<List<Attempt>> {
        return attemptRepository.getAttemptsForPaper(paperId).asLiveData()
    }

    fun deletePaper(paperId:Int){
        viewModelScope.launch {
            repository.deletePaper(paperId)
        }
    }

}

class PaperDetailViewModelFactory(private val repository: PaperRepository,
                                  private val attemptRepository: AttemptRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PaperDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PaperDetailViewModel(repository,attemptRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}