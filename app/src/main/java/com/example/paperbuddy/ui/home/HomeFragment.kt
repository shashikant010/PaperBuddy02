package com.example.paperbuddy.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.paperbuddy.R
import com.example.paperbuddy.data.local.AppDatabase
import com.example.paperbuddy.repository.PaperRepository

class HomeFragment : Fragment() {

    // Initialize ViewModel lazily using our Factory
    private val viewModel: HomeViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = PaperRepository(database.paperDao())
        HomeViewModelFactory(repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Setup RecyclerView
        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_view_papers)
        val adapter = PaperAdapter { paper ->
            findNavController().navigate(R.id.action_homeFragment_to_paperDetailFragment, Bundle().apply {
                putInt("paperId", paper.id)
            })
        }
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(context)

        // 2. Observe Data from Database
        viewModel.allPapers.observe(viewLifecycleOwner) { papers ->
            adapter.submitList(papers)
        }

        // 3. Handle "Generate New Paper" Button
        val btnGenerate = view.findViewById<Button>(R.id.btn_generate_new)
        btnGenerate.setOnClickListener {
            // Navigate to the "Generate New Paper" screen
            findNavController().navigate(R.id.action_homeFragment_to_generatePaperFragment)
        }
    }
}