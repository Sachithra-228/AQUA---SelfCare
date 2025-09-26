package com.example.aquaselfcare

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.slider.Slider
import java.text.SimpleDateFormat
import java.util.*

class RemindersFragment : Fragment() {
    
    private lateinit var greetingText: TextView
    private lateinit var currentTimeText: TextView
    private lateinit var hydrationReminderSwitch: MaterialSwitch
    private lateinit var habitReminderSwitch: MaterialSwitch
    private lateinit var sleepReminderSwitch: MaterialSwitch
    private lateinit var reminderIntervalSlider: Slider

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_reminders, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupClickListeners()
        updateGreeting()
    }

    private fun initViews(view: View) {
        greetingText = view.findViewById(R.id.greeting_text)
        currentTimeText = view.findViewById(R.id.current_time)
        hydrationReminderSwitch = view.findViewById(R.id.switch_hydration_reminder)
        habitReminderSwitch = view.findViewById(R.id.switch_habit_reminder)
        sleepReminderSwitch = view.findViewById(R.id.switch_sleep_reminder)
        reminderIntervalSlider = view.findViewById(R.id.slider_reminder_interval)
    }

    private fun setupClickListeners() {
        hydrationReminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            // Handle hydration reminder toggle
        }
        
        habitReminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            // Handle habit reminder toggle
        }
        
        sleepReminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            // Handle sleep reminder toggle
        }
        
        reminderIntervalSlider.addOnChangeListener { _, value, _ ->
            // Handle reminder interval change
        }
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
}
