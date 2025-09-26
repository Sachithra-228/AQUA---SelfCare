package com.example.aquaselfcare

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.slider.Slider
import androidx.navigation.fragment.findNavController
import java.text.SimpleDateFormat
import java.util.*

data class WaterIntake(
    val id: Int,
    val amount: Int, // in ml
    val timestamp: Long
)

class WaterIntakeAdapter(
    private val onDeleteClick: (WaterIntake) -> Unit
) : RecyclerView.Adapter<WaterIntakeAdapter.WaterIntakeViewHolder>() {

    private var waterIntakes = mutableListOf<WaterIntake>()

    fun updateData(newData: List<WaterIntake>) {
        waterIntakes.clear()
        waterIntakes.addAll(newData)
        notifyDataSetChanged()
    }

    fun addWaterIntake(waterIntake: WaterIntake) {
        waterIntakes.add(0, waterIntake) // Add to top
        notifyItemInserted(0)
    }

    fun removeWaterIntake(waterIntake: WaterIntake) {
        val position = waterIntakes.indexOf(waterIntake)
        if (position != -1) {
            waterIntakes.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WaterIntakeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_water_intake, parent, false)
        return WaterIntakeViewHolder(view)
    }

    override fun onBindViewHolder(holder: WaterIntakeViewHolder, position: Int) {
        holder.bind(waterIntakes[position])
    }

    override fun getItemCount(): Int = waterIntakes.size

    inner class WaterIntakeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val amountText: TextView = itemView.findViewById(R.id.amount_text)
        private val timeText: TextView = itemView.findViewById(R.id.time_text)
        private val deleteButton: MaterialButton = itemView.findViewById(R.id.btn_delete)

        fun bind(waterIntake: WaterIntake) {
            amountText.text = "${waterIntake.amount}ml"
            
            val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
            timeText.text = timeFormat.format(Date(waterIntake.timestamp))
            
            deleteButton.setOnClickListener {
                onDeleteClick(waterIntake)
            }
        }
    }
}

class WaterIntakeFragment : Fragment() {
    
    private lateinit var greetingText: TextView
    private lateinit var currentTimeText: TextView
    private lateinit var progressText: TextView
    private lateinit var progressIndicator: CircularProgressIndicator
    private lateinit var goalSlider: Slider
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: WaterIntakeAdapter
    private lateinit var calendarContainer: LinearLayout
    
    // Pie chart elements
    private lateinit var consumedAmount: TextView
    private lateinit var remainingAmount: TextView
    private lateinit var progressPercentage: TextView
    
    private var currentGoal = 2000 // in ml
    private var currentIntake = 0 // in ml
    private var waterIntakes = mutableListOf<WaterIntake>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_water_intake, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupRecyclerView()
        setupClickListeners()
        setupCalendar()
        updateGreeting()
        updateProgress()
        generateSampleData()
    }

    private fun initViews(view: View) {
        greetingText = view.findViewById(R.id.greeting_text)
        currentTimeText = view.findViewById(R.id.current_time)
        progressText = view.findViewById(R.id.progress_text)
        progressIndicator = view.findViewById(R.id.progress_water)
        goalSlider = view.findViewById(R.id.goal_slider)
        recyclerView = view.findViewById(R.id.recycler_water_history)
        
        // Pie chart elements
        consumedAmount = view.findViewById(R.id.consumed_amount)
        remainingAmount = view.findViewById(R.id.remaining_amount)
        progressPercentage = view.findViewById(R.id.progress_percentage)
        
        // Calendar
        calendarContainer = view.findViewById(R.id.calendar_container)
    }

    private fun setupRecyclerView() {
        adapter = WaterIntakeAdapter { waterIntake ->
            removeWaterIntake(waterIntake)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupClickListeners() {
        view?.findViewById<MaterialButton>(R.id.btn_250ml)?.setOnClickListener {
            addWaterIntake(250)
        }
        view?.findViewById<MaterialButton>(R.id.btn_500ml)?.setOnClickListener {
            addWaterIntake(500)
        }
        view?.findViewById<MaterialButton>(R.id.btn_750ml)?.setOnClickListener {
            addWaterIntake(750)
        }
        view?.findViewById<MaterialButton>(R.id.btn_1l)?.setOnClickListener {
            addWaterIntake(1000)
        }

        goalSlider.addOnChangeListener { _, value, _ ->
            currentGoal = value.toInt()
            updateProgress()
        }

        // Quick Actions click listeners
        view?.findViewById<MaterialCardView>(R.id.card_reminders)?.setOnClickListener {
            findNavController().navigate(R.id.remindersFragment)
        }

        view?.findViewById<MaterialCardView>(R.id.card_statistics)?.setOnClickListener {
            findNavController().navigate(R.id.statisticsFragment)
        }

        view?.findViewById<MaterialCardView>(R.id.card_settings)?.setOnClickListener {
            findNavController().navigate(R.id.settingsFragment)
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

    private fun addWaterIntake(amount: Int) {
        val waterIntake = WaterIntake(
            id = System.currentTimeMillis().toInt(),
            amount = amount,
            timestamp = System.currentTimeMillis()
        )
        
        waterIntakes.add(0, waterIntake)
        currentIntake += amount
        adapter.addWaterIntake(waterIntake)
        updateProgress()
    }

    private fun removeWaterIntake(waterIntake: WaterIntake) {
        waterIntakes.remove(waterIntake)
        currentIntake -= waterIntake.amount
        adapter.removeWaterIntake(waterIntake)
        updateProgress()
    }

    private fun updateProgress() {
        val progress = if (currentGoal > 0) {
            (currentIntake.toFloat() / currentGoal * 100).toInt()
        } else {
            0
        }
        
        progressIndicator.setProgressCompat(progress, true)
        progressText.text = "${currentIntake / 1000.0}L / ${currentGoal / 1000.0}L"
        
        // Update pie chart visualization
        updatePieChart()
    }
    
    private fun updatePieChart() {
        val consumedL = currentIntake / 1000.0
        val remainingL = (currentGoal - currentIntake) / 1000.0
        val percentage = if (currentGoal > 0) {
            (currentIntake.toFloat() / currentGoal * 100).toInt()
        } else {
            0
        }
        
        consumedAmount.text = "${String.format("%.1f", consumedL)}L"
        remainingAmount.text = "${String.format("%.1f", remainingL)}L"
        progressPercentage.text = "$percentage% Complete"
    }

    private fun setupCalendar() {
        calendarContainer.removeAllViews()
        
        val calendar = Calendar.getInstance()
        val today = calendar.get(Calendar.DAY_OF_WEEK)
        
        // Generate 7 days starting from 3 days ago
        for (i in -3..3) {
            val dayCalendar = Calendar.getInstance()
            dayCalendar.add(Calendar.DAY_OF_MONTH, i)
            
            val dayView = layoutInflater.inflate(R.layout.item_calendar_day, calendarContainer, false)
            val dayText = dayView.findViewById<TextView>(R.id.day_text)
            val dateText = dayView.findViewById<TextView>(R.id.date_text)
            
            val dayOfWeek = when (dayCalendar.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SUNDAY -> "SUN"
                Calendar.MONDAY -> "MON"
                Calendar.TUESDAY -> "TUE"
                Calendar.WEDNESDAY -> "WED"
                Calendar.THURSDAY -> "THU"
                Calendar.FRIDAY -> "FRI"
                Calendar.SATURDAY -> "SAT"
                else -> ""
            }
            
            val dayOfMonth = dayCalendar.get(Calendar.DAY_OF_MONTH)
            
            dayText.text = dayOfWeek
            dateText.text = dayOfMonth.toString()
            
            // Highlight today
            if (i == 0) {
                dayView.setBackgroundColor(resources.getColor(R.color.aqua_primary, null))
                dayText.setTextColor(resources.getColor(R.color.white, null))
                dateText.setTextColor(resources.getColor(R.color.white, null))
            }
            
            calendarContainer.addView(dayView)
        }
    }

    private fun generateSampleData() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 8)
        calendar.set(Calendar.MINUTE, 0)
        
        val sampleData = listOf(
            WaterIntake(1, 250, calendar.timeInMillis),
            WaterIntake(2, 500, calendar.timeInMillis + 2 * 60 * 60 * 1000), // 2 hours later
            WaterIntake(3, 250, calendar.timeInMillis + 4 * 60 * 60 * 1000), // 4 hours later
        )
        
        waterIntakes.addAll(sampleData)
        currentIntake = sampleData.sumOf { it.amount }
        adapter.updateData(waterIntakes)
        updateProgress()
    }
}

