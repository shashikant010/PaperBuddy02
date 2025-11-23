package com.example.paperbuddy.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import com.example.paperbuddy.data.local.Paper
import com.example.paperbuddy.repository.PaperRepository

class HomeViewModel(private val repository: PaperRepository) : ViewModel() {

    // Convert Flow to LiveData so the UI can observe it easily
    val allPapers: LiveData<List<Paper>> = repository.allPapers.asLiveData()
}

// Factory class to help us inject the Repository into the ViewModel
class HomeViewModelFactory(private val repository: PaperRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}