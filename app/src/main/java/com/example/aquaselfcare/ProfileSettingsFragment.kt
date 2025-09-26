package com.example.aquaselfcare

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.materialswitch.MaterialSwitch
import java.text.SimpleDateFormat
import java.util.*

class ProfileSettingsFragment : Fragment() {
    private lateinit var greetingText: TextView
    private lateinit var dateText: TextView
    private lateinit var userName: TextView
    private lateinit var userEmail: TextView
    private lateinit var userPhone: TextView
    private lateinit var logoutButton: MaterialButton
    private lateinit var hydrationSwitch: MaterialSwitch
    private lateinit var darkModeSwitch: MaterialSwitch
    private lateinit var soundSwitch: MaterialSwitch
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        android.util.Log.d("ProfileFragment", "Profile fragment view created successfully!")
        initViews(view)
        setupSharedPreferences()
        setupClickListeners()
        updateGreeting()
        loadUserData()
        loadSettings()
    }

    private fun initViews(view: View) {
        greetingText = view.findViewById(R.id.profile_greeting)
        dateText = view.findViewById(R.id.profile_date)
        userName = view.findViewById(R.id.user_name)
        userEmail = view.findViewById(R.id.user_email)
        userPhone = view.findViewById(R.id.user_phone)
        logoutButton = view.findViewById(R.id.btn_logout)
        hydrationSwitch = view.findViewById(R.id.switch_hydration_reminders)
        darkModeSwitch = view.findViewById(R.id.switch_dark_mode)
        soundSwitch = view.findViewById(R.id.switch_sound_effects)
    }

    private fun setupSharedPreferences() {
        sharedPreferences = requireContext().getSharedPreferences("aqua_prefs", 0)
    }

    private fun setupClickListeners() {
        logoutButton.setOnClickListener {
            logout()
        }

        hydrationSwitch.setOnCheckedChangeListener { _, isChecked ->
            sharedPreferences.edit().putBoolean("hydration_reminders", isChecked).apply()
        }

        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            sharedPreferences.edit().putBoolean("dark_mode", isChecked).apply()
        }

        soundSwitch.setOnCheckedChangeListener { _, isChecked ->
            sharedPreferences.edit().putBoolean("sound_effects", isChecked).apply()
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

    private fun loadUserData() {
        // Load user data from SharedPreferences or set defaults
        userName.text = sharedPreferences.getString("user_name", "John Doe") ?: "John Doe"
        userEmail.text = sharedPreferences.getString("user_email", "john.doe@example.com") ?: "john.doe@example.com"
        userPhone.text = sharedPreferences.getString("user_phone", "+1 (555) 123-4567") ?: "+1 (555) 123-4567"
    }

    private fun loadSettings() {
        hydrationSwitch.isChecked = sharedPreferences.getBoolean("hydration_reminders", true)
        darkModeSwitch.isChecked = sharedPreferences.getBoolean("dark_mode", false)
        soundSwitch.isChecked = sharedPreferences.getBoolean("sound_effects", true)
    }

    private fun logout() {
        // Clear all user data
        sharedPreferences.edit().clear().apply()
        
        // Navigate to onboarding
        val intent = Intent(requireContext(), OnboardingActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }
}

