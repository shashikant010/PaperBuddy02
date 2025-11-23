package com.example.paperbuddy.ui.generate

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.paperbuddy.R
import com.example.paperbuddy.data.local.AppDatabase
import com.example.paperbuddy.repository.PaperRepository
import com.google.android.material.textfield.TextInputEditText

class GeneratePaperFragment : Fragment() {
    private lateinit var viewModel: GenerateViewModel



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_generate_paper, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = AppDatabase.getDatabase(requireContext())
        val repo = PaperRepository(db.paperDao())
        val factory = GenerateViewModelFactory(repo)
        viewModel = ViewModelProvider(this, factory)[GenerateViewModel::class.java]

        val btnBack = view.findViewById<ImageView>(R.id.btn_back)
        val btnCreate = view.findViewById<Button>(R.id.btn_create_paper)
        val etSubject = view.findViewById<TextInputEditText>(R.id.et_subject)
        val etTopic = view.findViewById<TextInputEditText>(R.id.et_topic)
        val etClass = view.findViewById<TextInputEditText>(R.id.et_class)
        val etTime = view.findViewById<TextInputEditText>(R.id.et_time)
        val rgDifficulty = view.findViewById<RadioGroup>(R.id.rg_difficulty)
        val progressBar = view.findViewById<ProgressBar>(R.id.progress_bar_generating)
        val numberOfQuestions = view.findViewById<TextInputEditText>(R.id.et_number_of_questions)


        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        btnCreate.setOnClickListener {
            val subject = etSubject.text.toString()
            val topic = etTopic.text.toString()

            if (subject.isBlank() || topic.isBlank()) {
                Toast.makeText(context, "Please fill in Subject and Topic", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Visual feedback
            btnCreate.isEnabled = false
            btnCreate.text = "Generating..."
            progressBar.visibility = View.VISIBLE

            viewModel.createPaper(
                subject = etSubject.text.toString(),
                topic = etTopic.text.toString(),
                grade = etClass.text.toString(),
                time = etTime.text.toString().toIntOrNull() ?: 30,
                difficulty = "Medium",
                numberOfQuestions = numberOfQuestions.text.toString() ?: "10"
            )
        }

        // Observe the result
        viewModel.generationStatus.observe(viewLifecycleOwner) { result ->
            if (result.isSuccess) {
                Toast.makeText(context, "Paper Generated Success!", Toast.LENGTH_SHORT).show()
                // Navigate back to Home (and from there, the user can click the new paper)
                findNavController().navigateUp()
            } else {
                btnCreate.isEnabled = true
                btnCreate.text = "Create Paper with AI 🤖"
                progressBar.visibility = View.GONE
                Toast.makeText(context, "Error: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
            }

            // Temporary: Show toast
            Toast.makeText(context, "generating", Toast.LENGTH_SHORT).show()
        }
    }
}