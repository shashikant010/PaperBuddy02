package com.example.paperbuddy.ui.result

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.paperbuddy.R
import com.example.paperbuddy.data.local.QuizSummary

class ResultFragment : Fragment() {

    private lateinit var quizAdapter: QuizReviewAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_result, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Get Arguments
        val score = arguments?.getInt("score") ?: 0
        val total = arguments?.getInt("total") ?: 0

        val summary = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("summary", QuizSummary::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable("summary")
        }

        // 2. Bind Views
        val tvScoreValue = view.findViewById<TextView>(R.id.tv_score_value)
        val tvPercentage = view.findViewById<TextView>(R.id.tv_percentage)
        val btnGoHome = view.findViewById<Button>(R.id.btn_go_home)
        val recyclerView = view.findViewById<RecyclerView>(R.id.rv_quiz_review)

        // 3. Set Header Data
        tvScoreValue.text = "$score / $total"
        val percentage = if (total > 0) (score * 100) / total else 0
        tvPercentage.text = "$percentage% Accuracy"

        // Color code percentage text
        when {
            percentage >= 70 -> tvPercentage.setTextColor(android.graphics.Color.GREEN)
            percentage >= 40 -> tvPercentage.setTextColor(android.graphics.Color.YELLOW)
            else -> tvPercentage.setTextColor(android.graphics.Color.RED)
        }

        // 4. Setup RecyclerView (The List)
        if (summary != null && summary.details.isNotEmpty()) {
            quizAdapter = QuizReviewAdapter(summary.details)
            recyclerView.layoutManager = LinearLayoutManager(requireContext())
            recyclerView.adapter = quizAdapter
        }

        // 5. Handle Home Button
        btnGoHome.setOnClickListener {
            navigateToHome()
        }

        // 6. Handle Back Press
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateToHome()
            }
        })
    }

    private fun navigateToHome() {
        findNavController().navigate(R.id.action_resultFragment_to_homeFragment)
    }
}