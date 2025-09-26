package com.example.aquaselfcare

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import java.text.SimpleDateFormat
import java.util.*

class StatisticsFragment : Fragment() {
    
    private lateinit var greetingText: TextView
    private lateinit var currentTimeText: TextView
    private lateinit var weeklyAverageText: TextView
    private lateinit var monthlyAverageText: TextView
    private lateinit var streakText: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_statistics, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        updateGreeting()
        loadStatistics()
    }

    private fun initViews(view: View) {
        greetingText = view.findViewById(R.id.greeting_text)
        currentTimeText = view.findViewById(R.id.current_time)
        weeklyAverageText = view.findViewById(R.id.weekly_average)
        monthlyAverageText = view.findViewById(R.id.monthly_average)
        streakText = view.findViewById(R.id.streak_count)
    }

    private fun updateGreeting() {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        
        val greeting = when (hour) {
            in 5..11 -> "Good Morning! 🌅"
            in 12..17 -> "Good Afternoon! ☀️"
            in 18..21 -> "Good Evening! 🌆"
            else -> "Good Night! 🌙"
        }
        
        greetingText.text = greeting
        
        val dateFormat = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
        currentTimeText.text = dateFormat.format(Date())
    }

    private fun loadStatistics() {
        // Load sample statistics
        weeklyAverageText.text = "2.1L"
        monthlyAverageText.text = "2.3L"
        streakText.text = "7 days"
    }
}
