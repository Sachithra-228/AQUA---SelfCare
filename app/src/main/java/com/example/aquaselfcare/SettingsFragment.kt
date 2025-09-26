package com.example.aquaselfcare

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.slider.Slider
import java.text.SimpleDateFormat
import java.util.*

class SettingsFragment : Fragment() {
    
    private lateinit var greetingText: TextView
    private lateinit var currentTimeText: TextView
    private lateinit var notificationsSwitch: MaterialSwitch
    private lateinit var darkModeSwitch: MaterialSwitch
    private lateinit var soundSwitch: MaterialSwitch
    private lateinit var volumeSlider: Slider

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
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
        notificationsSwitch = view.findViewById(R.id.switch_notifications)
        darkModeSwitch = view.findViewById(R.id.switch_dark_mode)
        soundSwitch = view.findViewById(R.id.switch_sound)
        volumeSlider = view.findViewById(R.id.slider_volume)
    }

    private fun setupClickListeners() {
        notificationsSwitch.setOnCheckedChangeListener { _, isChecked ->
            // Handle notifications toggle
        }
        
        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            // Handle dark mode toggle
        }
        
        soundSwitch.setOnCheckedChangeListener { _, isChecked ->
            // Handle sound toggle
        }
        
        volumeSlider.addOnChangeListener { _, value, _ ->
            // Handle volume change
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
