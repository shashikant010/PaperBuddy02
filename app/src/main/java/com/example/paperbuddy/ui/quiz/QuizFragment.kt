package com.example.paperbuddy.ui.quiz

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope // Import this
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.example.paperbuddy.R
import com.example.paperbuddy.data.local.AppDatabase
import com.example.paperbuddy.data.local.Attempt
import com.example.paperbuddy.data.local.Question
import com.example.paperbuddy.repository.AttemptRepository
import com.example.paperbuddy.repository.PaperRepository
import kotlinx.coroutines.launch

class QuizFragment : Fragment() {

    private lateinit var viewModel: QuizViewModel
    private lateinit var viewPager: ViewPager2
    private lateinit var progressBar: ProgressBar
    private lateinit var tvProgress: TextView
    private lateinit var btnNext: Button
    private lateinit var btnPrev: Button

    // 1. Class-level variable to hold questions (needed for auto-submit)
    private var currentQuestions: List<Question> = emptyList()

    // 2. Flag to prevent double submission (Timer vs Manual click)
    private var isSubmissionHandled = false
    private var paperIdMain: Int = -1

    // FIX 1: Change to lateinit var. Do NOT init with requireContext() here.
    private lateinit var db: AppDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_quiz, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // FIX 1 (Part 2): Initialize DB here, where context is valid
        db = AppDatabase.getDatabase(requireContext())

        // Setup Dependencies
        val repo = PaperRepository(db.paperDao())

        val factory = QuizViewModelFactory(repo)
        viewModel = ViewModelProvider(this, factory)[QuizViewModel::class.java]

        // Init Views
        viewPager = view.findViewById(R.id.view_pager_quiz)
        progressBar = view.findViewById(R.id.progress_quiz)
        tvProgress = view.findViewById(R.id.tv_question_progress)
        val tvTimer = view.findViewById<TextView>(R.id.tv_timer)
        btnNext = view.findViewById(R.id.btn_next)
        btnPrev = view.findViewById(R.id.btn_previous)

        // Load Data
        val paperId = arguments?.getInt("paperId") ?: -1
        if (paperId != -1) {
            paperIdMain = paperId
            viewModel.getPaper(paperId).observe(viewLifecycleOwner) { paperData ->
                if (paperData != null) {
                    setupQuiz(paperData.questions, paperData.paper.timeLimitMinutes)
                }
            }
        }

        // Observe Timer Text
        viewModel.timeRemaining.observe(viewLifecycleOwner) { time ->
            tvTimer.text = time
        }

        // 3. Observe Time Up (Auto-Submit Logic)
        viewModel.isTimeUp.observe(viewLifecycleOwner) { isUp ->
            if (isUp && !isSubmissionHandled) {
                // Ensure we have questions loaded before trying to submit
                if (currentQuestions.isNotEmpty()) {
                    Toast.makeText(context, "Time's Up! Auto-submitting...", Toast.LENGTH_LONG).show()
                    submitQuizResult()
                }
            }
        }

        // Handle Back Press
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showExitDialog()
            }
        })
    }

    private fun setupQuiz(questions: List<Question>, timeLimit: Int) {
        // 4. Save the questions to the class variable
        currentQuestions = questions

        // Start Timer
        viewModel.startTimer(timeLimit)

        // Setup Adapter
        val adapter = QuizAdapter(questions) { index, answer ->
            viewModel.userAnswers[index] = answer
        }
        viewPager.adapter = adapter
        viewPager.isUserInputEnabled = false

        updateProgress(0, questions.size)

        // Navigation Buttons
        btnNext.setOnClickListener {
            val current = viewPager.currentItem
            if (current < questions.size - 1) {
                viewPager.currentItem = current + 1
            } else {
                // Manual Submit
                showSubmitDialog()
            }
        }

        btnPrev.setOnClickListener {
            val current = viewPager.currentItem
            if (current > 0) {
                viewPager.currentItem = current - 1
            }
        }

        // UI Updates on Page Change
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateProgress(position, questions.size)

                if (position == questions.size - 1) {
                    btnNext.text = "Submit"
                } else {
                    btnNext.text = "Next"
                }
            }
        })
    }

    private fun updateProgress(current: Int, total: Int) {
        val displayNum = current + 1
        tvProgress.text = "Question $displayNum/$total"
        progressBar.max = total
        progressBar.progress = displayNum
        btnPrev.isEnabled = current > 0
    }

    // 5. Unified Submission Function
    private fun submitQuizResult() {
        if (isSubmissionHandled) return // Prevent double firing
        isSubmissionHandled = true

        // Call ViewModel to get the Summary
        val summary = viewModel.submitQuiz(currentQuestions)

        // FIX 3: Use lifecycleScope instead of accessing viewModel.viewModelScope directly
        lifecycleScope.launch {
            val attemptRepository = AttemptRepository(db.attemptDao())

            // FIX 2: Convert paperIdMain (Int) to Long
            val attempt = Attempt(
                paperId = paperIdMain,
                summary = summary,
                timestamp = System.currentTimeMillis()
            )

            // 2. Save it using the repository
            attemptRepository.saveAttempt(attempt)
            Log.d("attempts :", "Saved attempt for paper $paperIdMain")

            // Navigate AFTER saving is triggered
            val bundle = Bundle().apply {
                putInt("score", summary.score)
                putInt("total", currentQuestions.size)
                putParcelable("summary", summary)
            }
            findNavController().navigate(R.id.action_quizFragment_to_resultFragment, bundle)
        }
    }

    private fun showSubmitDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Submit Quiz")
            .setMessage("Are you sure you want to finish?")
            .setPositiveButton("Submit") { _, _ ->
                submitQuizResult()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showExitDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Exit Quiz?")
            .setMessage("Your progress will be lost.")
            .setPositiveButton("Exit") { _, _ ->
                findNavController().navigateUp()
            }
            .setNegativeButton("Stay", null)
            .show()
    }
}