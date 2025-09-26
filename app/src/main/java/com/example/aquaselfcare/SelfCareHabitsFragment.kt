package com.example.aquaselfcare

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.*

data class Habit(
    val id: Int,
    var title: String,
    var description: String,
    var category: String,
    var type: String, // "single" or "countable"
    var countGoal: Int = 1,
    var progress: Int = 0,
    var emoji: String = "💧"
)

class HabitsAdapter(
    private val onEdit: (Habit) -> Unit,
    private val onDelete: (Habit) -> Unit,
    private val onComplete: (Habit) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {
    private val items = mutableListOf<Habit>()

    fun setItems(newItems: List<Habit>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun addItem(habit: Habit) {
        items.add(0, habit)
        notifyItemInserted(0)
    }

    fun removeItem(habit: Habit) {
        val index = items.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            items.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun updateItem(habit: Habit) {
        val index = items.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            items[index] = habit
            notifyItemChanged(index)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_habit_card, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.title)
        private val subtitle: TextView = itemView.findViewById(R.id.subtitle)
        private val emoji: TextView = itemView.findViewById(R.id.emoji)
        private val btnComplete: MaterialButton = itemView.findViewById(R.id.btn_complete)
        private val btnEdit: MaterialButton = itemView.findViewById(R.id.btn_edit)
        private val btnDelete: MaterialButton = itemView.findViewById(R.id.btn_delete)

        init {
            btnComplete.setOnClickListener {
                onComplete(items[bindingAdapterPosition])
            }
            btnEdit.setOnClickListener {
                onEdit(items[bindingAdapterPosition])
            }
            btnDelete.setOnClickListener {
                onDelete(items[bindingAdapterPosition])
            }
        }

        fun bind(habit: Habit) {
            emoji.text = habit.emoji
            title.text = habit.title
            subtitle.text = "${habit.category} • ${habit.type}${if (habit.type == "countable") " (${habit.progress}/${habit.countGoal})" else ""}"
            
            // Update complete button appearance
            if (habit.type == "single") {
                btnComplete.isSelected = habit.progress >= 1
                btnComplete.text = if (habit.progress >= 1) "✓" else "○"
            } else {
                btnComplete.isSelected = habit.progress >= habit.countGoal
                btnComplete.text = if (habit.progress >= habit.countGoal) "✓" else "${habit.progress}/${habit.countGoal}"
            }
        }
    }
}

class SelfCareHabitsFragment : Fragment() {
    private lateinit var recycler: RecyclerView
    private lateinit var adapter: HabitsAdapter
    private lateinit var calendarContainer: LinearLayout
    private val habits = mutableListOf<Habit>()
    private var selectedEmoji = "💧"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_self_care_habits, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        recycler = view.findViewById(R.id.recycler_habits)
        adapter = HabitsAdapter(onEdit = { editHabit(it) }, onDelete = { deleteHabit(it) }, onComplete = { completeHabit(it) })
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        view.findViewById<MaterialButton>(R.id.btn_add_habit)?.setOnClickListener {
            showHabitDialog()
        }

        setupEmojiSelection(view)
        setupCalendar(view)
        
        // Start with empty habits list for testing
        
        adapter.setItems(habits)
        updateProgress() // Initialize progress bar
    }

    private fun setupEmojiSelection(view: View) {
        val emojis = listOf(
            R.id.emoji_water to "💧",
            R.id.emoji_leaf to "🌿", 
            R.id.emoji_run to "🏃",
            R.id.emoji_meditate to "🧘",
            R.id.emoji_book to "📚",
            R.id.emoji_sleep to "😴",
            R.id.emoji_heart to "❤️",
            R.id.emoji_muscle to "💪",
            R.id.emoji_brain to "🧠",
            R.id.emoji_food to "🍎",
            R.id.emoji_sun to "☀️",
            R.id.emoji_star to "⭐"
        )

        emojis.forEach { (id, emoji) ->
            view.findViewById<TextView>(id)?.setOnClickListener {
                // Deselect all emojis
                emojis.forEach { (otherId, _) ->
                    view.findViewById<TextView>(otherId)?.isSelected = false
                }
                // Select clicked emoji
                it.isSelected = true
                selectedEmoji = emoji
            }
        }
        
        // Select first emoji by default
        view.findViewById<TextView>(R.id.emoji_water)?.isSelected = true
    }

    private fun setupCalendar(view: View) {
        calendarContainer = view.findViewById(R.id.calendar_container)
        calendarContainer.removeAllViews()
        
        val calendar = Calendar.getInstance()
        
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

    private fun showHabitDialog(existing: Habit? = null) {
        val dialogView = layoutInflater.inflate(R.layout.view_habit_dialog, null)
        val titleInput = dialogView.findViewById<TextInputEditText>(R.id.input_title)
        val descInput = dialogView.findViewById<TextInputEditText>(R.id.input_description)
        val categoryLayout = dialogView.findViewById<TextInputLayout>(R.id.layout_category)
        val typeLayout = dialogView.findViewById<TextInputLayout>(R.id.layout_type)
        val countLayout = dialogView.findViewById<TextInputLayout>(R.id.layout_count)

        val categoryDropdown = categoryLayout.editText as MaterialAutoCompleteTextView
        val typeDropdown = typeLayout.editText as MaterialAutoCompleteTextView
        val countEdit = countLayout.editText as TextInputEditText

        val categories = listOf("Education", "Sport", "Medical", "Mindfulness", "Nutrition", "Sleep")
        val types = listOf("single", "countable")
        
        // Set up category dropdown
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        categoryDropdown.setAdapter(categoryAdapter)
        categoryDropdown.threshold = 1
        categoryDropdown.isFocusable = false
        categoryDropdown.setOnClickListener {
            categoryDropdown.showDropDown()
        }
        categoryDropdown.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                categoryDropdown.showDropDown()
            }
        }
        
        // Set up type dropdown
        val typeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, types)
        typeDropdown.setAdapter(typeAdapter)
        typeDropdown.threshold = 1
        typeDropdown.isFocusable = false
        typeDropdown.setOnClickListener {
            typeDropdown.showDropDown()
        }
        typeDropdown.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                typeDropdown.showDropDown()
            }
        }

        existing?.let {
            titleInput.setText(it.title)
            descInput.setText(it.description)
            categoryDropdown.setText(it.category, false)
            typeDropdown.setText(it.type, false)
            if (it.type == "countable") countEdit.setText(it.countGoal.toString())
        }

        typeDropdown.setOnItemClickListener { _, _, position, _ ->
            countLayout.visibility = if (types[position] == "countable") View.VISIBLE else View.GONE
        }
        countLayout.visibility = if ((existing?.type ?: "single") == "countable") View.VISIBLE else View.GONE

        MaterialAlertDialogBuilder(requireContext(), R.style.AquaSelfCare_Dialog)
            .setTitle(if (existing == null) "Add Habit" else "Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val habit = (existing ?: Habit(
                    id = System.currentTimeMillis().toInt(),
                    title = "",
                    description = "",
                    category = categories.first(),
                    type = types.first(),
                    emoji = selectedEmoji
                ))
                habit.title = titleInput.text?.toString()?.trim().orEmpty()
                habit.description = descInput.text?.toString()?.trim().orEmpty()
                habit.category = categoryDropdown.text?.toString()?.trim().orEmpty()
                habit.type = typeDropdown.text?.toString()?.trim().orEmpty()
                habit.countGoal = countEdit.text?.toString()?.toIntOrNull() ?: habit.countGoal
                if (existing == null) habit.emoji = selectedEmoji

                if (existing == null) {
                    habits.add(0, habit)
                    adapter.addItem(habit)
                } else {
                    adapter.updateItem(habit)
                }
                updateProgress()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun editHabit(habit: Habit) {
        showHabitDialog(habit)
    }

    private fun deleteHabit(habit: Habit) {
        habits.remove(habit)
        adapter.removeItem(habit)
        updateProgress()
    }

    private fun completeHabit(habit: Habit) {
        if (habit.type == "single") {
            habit.progress = if (habit.progress >= 1) 0 else 1
        } else {
            habit.progress = (habit.progress + 1).coerceAtMost(habit.countGoal)
        }
        adapter.updateItem(habit)
        updateProgress()
    }

    private fun updateProgress() {
        val total = habits.size.coerceAtLeast(1)
        val done = habits.count { it.type == "single" && it.progress >= 1 || it.type == "countable" && it.progress >= it.countGoal }
        val percentage = (done * 100) / total
        
        // Debug logging
        android.util.Log.d("HabitsFragment", "Total habits: $total, Done: $done, Percentage: $percentage")
        
        val progressBar = view?.findViewById<com.google.android.material.progressindicator.LinearProgressIndicator>(R.id.progress_overall)
        val progressPercentage = view?.findViewById<TextView>(R.id.progress_percentage)
        
        if (progressBar != null) {
            progressBar.setProgressCompat(percentage, true)
            android.util.Log.d("HabitsFragment", "Progress bar updated to $percentage%")
        } else {
            android.util.Log.e("HabitsFragment", "Progress bar not found!")
        }
        
        if (progressPercentage != null) {
            progressPercentage.text = "$percentage%"
            android.util.Log.d("HabitsFragment", "Progress percentage updated to $percentage%")
        } else {
            android.util.Log.e("HabitsFragment", "Progress percentage text not found!")
        }
    }
}

