package com.example.paperbuddy.ui.detail

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.paperbuddy.R
import com.example.paperbuddy.data.local.AppDatabase
import com.example.paperbuddy.data.local.Paper
import com.example.paperbuddy.data.local.Question
import com.example.paperbuddy.repository.AttemptRepository
import com.example.paperbuddy.repository.PaperRepository
import com.example.paperbuddy.utils.PdfGenerator

class PaperDetailFragment : Fragment() {

    private lateinit var viewModel: PaperDetailViewModel
    private var paperId: Int = -1
    private var currentPaper: Paper? = null
    private var currentQuestions: List<Question> = emptyList()

    // New Adapter for the list
    private lateinit var attemptsAdapter: AttemptsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_paper_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Get the Paper ID passed from Home Fragment
        paperId = arguments?.getInt("paperId") ?: -1

        if (paperId == -1) {
            Toast.makeText(context, "Error loading paper", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
            return
        }

        // 2. Setup ViewModel with BOTH Repositories
        val database = AppDatabase.getDatabase(requireContext())
        val paperRepository = PaperRepository(database.paperDao())
        val attemptRepository = AttemptRepository(database.attemptDao())

        val factory = PaperDetailViewModelFactory(paperRepository, attemptRepository)
        viewModel = ViewModelProvider(this, factory)[PaperDetailViewModel::class.java]

        // 3. Bind UI Elements
        val tvSubject = view.findViewById<TextView>(R.id.tv_detail_subject)
        val tvInfo = view.findViewById<TextView>(R.id.tv_detail_info)
        val btnDownloadPdf = view.findViewById<Button>(R.id.btn_download_pdf)
        val btnAttemptQuiz = view.findViewById<Button>(R.id.btn_attempt_quiz)
        val btnDeletePaper = view.findViewById<ImageButton>(R.id.btn_delete_paper)

        // 3b. Setup RecyclerView
        val rvAttempts = view.findViewById<RecyclerView>(R.id.rv_attempts)
        val tvNoAttempts = view.findViewById<TextView>(R.id.tv_no_attempts)

        // 4. Initialize Adapter with Navigation Logic
        attemptsAdapter = AttemptsAdapter { attempt ->
            // Create bundle with result data
            val bundle = Bundle().apply {
                putInt("score", attempt.summary.score)
                putInt("total", attempt.summary.totalQuestions)
                putParcelable("summary", attempt.summary)
            }

            // Navigate to Result Fragment
            // Ensure 'action_paperDetailsFragment_to_resultFragment' exists in your nav_graph.xml
            try {
                findNavController().navigate(R.id.action_paperDetailsFragment_to_resultFragment, bundle)
            } catch (e: Exception) {
                // Fallback if the specific action ID is different
                findNavController().navigate(R.id.resultFragment, bundle)
            }
        }

        rvAttempts.layoutManager = LinearLayoutManager(context)
        rvAttempts.adapter = attemptsAdapter

        // 5. Observe Paper Data
        viewModel.getPaperDetails(paperId).observe(viewLifecycleOwner) { paperWithQuestions ->
            paperWithQuestions?.let {
                val paper = it.paper
                val questions = it.questions

                currentPaper = it.paper
                currentQuestions = it.questions

                tvSubject.text = "${paper.subject} - ${paper.topic}"
                val infoText = "${questions.size} Questions • ${paper.timeLimitMinutes} Mins"
                tvInfo.text = infoText
            }
        }

        // 6. Observe Attempts Data
        // FIX: Convert paperId (Int) to Long for the database query
        viewModel.getAttempts(paperId).observe(viewLifecycleOwner) { attempts ->
            if (attempts.isNullOrEmpty()) {
                tvNoAttempts.visibility = View.VISIBLE
                rvAttempts.visibility = View.GONE
            } else {
                tvNoAttempts.visibility = View.GONE
                rvAttempts.visibility = View.VISIBLE
                attemptsAdapter.updateList(attempts)
            }
        }

        // 7. Button Actions
        btnAttemptQuiz.setOnClickListener {
            val bundle = Bundle().apply {
                putInt("paperId", paperId)
            }
            findNavController().navigate(R.id.action_paperDetailsFragment_to_quizFragment, bundle)
        }

        btnDownloadPdf.setOnClickListener {
            if (currentPaper != null && currentQuestions.isNotEmpty()) {
                Toast.makeText(context, "Generating PDF...", Toast.LENGTH_SHORT).show()
                val pdfGenerator = PdfGenerator(requireContext())
                pdfGenerator.generateAndSharePdf(currentPaper!!, currentQuestions)
            } else {
                Toast.makeText(context, "Data not loaded yet", Toast.LENGTH_SHORT).show()
            }
        }

        btnDeletePaper.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Delete Paper?")
                .setMessage("The paper will be deleted permanently. Are you sure you want to continue?")
                .setPositiveButton("Yes, Delete") { _, _ ->
                    viewModel.deletePaper(paperId)
                    findNavController().navigate(R.id.action_paperDetailsFragment_to_homeFragment)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}

