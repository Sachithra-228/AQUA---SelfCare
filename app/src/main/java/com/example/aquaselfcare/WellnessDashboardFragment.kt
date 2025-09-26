package com.example.aquaselfcare

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.card.MaterialCardView
import com.google.android.material.progressindicator.CircularProgressIndicator
import java.text.SimpleDateFormat
import java.util.*

class WellnessDashboardFragment : Fragment() {
    private lateinit var greetingText: TextView
    private lateinit var dateText: TextView
    private lateinit var wellnessScoreProgress: CircularProgressIndicator
    private lateinit var wellnessScoreText: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_wellness_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews(view)
        setupClickListeners(view)
        updateGreeting()
        updateWellnessScore()
    }

    private fun initViews(view: View) {
        greetingText = view.findViewById(R.id.dashboard_greeting)
        dateText = view.findViewById(R.id.dashboard_date)
        wellnessScoreProgress = view.findViewById(R.id.wellness_score_progress)
        wellnessScoreText = view.findViewById(R.id.wellness_score_text)
    }

    private fun setupClickListeners(view: View) {
        view.findViewById<MaterialCardView>(R.id.card_water_tracker)?.setOnClickListener {
            findNavController().navigate(R.id.waterIntakeFragment)
        }
        
        view.findViewById<MaterialCardView>(R.id.card_habits)?.setOnClickListener {
            findNavController().navigate(R.id.selfCareHabitsFragment)
        }
        
        view.findViewById<MaterialCardView>(R.id.card_statistics)?.setOnClickListener {
            findNavController().navigate(R.id.statisticsFragment)
        }
        
        view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_test_profile)?.setOnClickListener {
            android.util.Log.d("DashboardFragment", "Test profile button clicked!")
            findNavController().navigate(R.id.profileSettingsFragment)
        }
    }

    private fun updateGreeting() {
        val calendar = Calendar.getInstance()
        val timeOfDay = calendar.get(Calendar.HOUR_OF_DAY)
        
        val greeting = when (timeOfDay) {
            in 5..11 -> "Good Morning! ☀️"
            in 12..17 -> "Good Afternoon! 🌤️"
            in 18..21 -> "Good Evening! 🌅"
            else -> "Good Night! 🌙"
        }
        
        greetingText.text = greeting
        
        val dateFormat = SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault())
        dateText.text = dateFormat.format(calendar.time)
    }

    private fun updateWellnessScore() {
        // Simulate wellness score calculation
        val score = 85
        wellnessScoreProgress.setProgressCompat(score, true)
        wellnessScoreText.text = "$score%"
    }
}

