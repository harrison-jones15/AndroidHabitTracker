package com.example.mad_coursework_f424566.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mad_coursework_f424566.data.Habit
import com.example.mad_coursework_f424566.data.HabitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class HabitViewModel(
    private val repository: HabitRepository
) : ViewModel() {

    // private mutable state only the viewmodel can write to
    private val _habits = MutableStateFlow<List<Habit>>(emptyList())
    // public read only state exposed to the ui
    val habits: StateFlow<List<Habit>> = _habits.asStateFlow()

    init {
        // collect the flow from the repository, sort it and keep the state up to date
        viewModelScope.launch {
            repository.allHabits.collect { habitList ->
                _habits.value = sortHabits(habitList)
            }
        }
    }

    // sorts habits by completion status: incomplete today first, then missed day, then completed today
    private fun sortHabits(habits: List<Habit>): List<Habit> {
        val today = LocalDate.now().toString()
        val yesterday = LocalDate.now().minusDays(1).toString()

        return habits.sortedBy { habit ->
            when (habit.lastCompletedDate) {
                today -> 2       // completed today shown last
                yesterday, null -> 0  // incomplete today shown first
                else -> 1        // missed day shown in the middle
            }
        }
    }

    fun getHabitById(id: Int?): Habit? {
        return _habits.value.find { it.id == id }
    }

    // onHabitAdded callback returns the new id so the caller can schedule a notification
    fun addHabit(
        name: String,
        description: String,
        category: String,
        reminderTime: String?,
        onHabitAdded: (Int) -> Unit
    ) {
        viewModelScope.launch {
            val newId = repository.addHabit(name, description, category, reminderTime)
            onHabitAdded(newId)
        }
    }

    fun incrementStreak(id: Int?) {
        val habit = _habits.value.find { it.id == id } ?: return
        val today = LocalDate.now()

        val lastCompleted = habit.lastCompletedDate?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        }

        // do nothing if the habit has already been completed today
        if (lastCompleted == today) return

        // increment if completed yesterday to keep the streak alive
        // otherwise reset to 1 as the streak has been broken
        val newStreak = when {
            lastCompleted == null -> 1
            lastCompleted == today.minusDays(1) -> habit.streak + 1
            else -> 1
        }

        val updatedHabit = habit.copy(
            streak = newStreak,
            lastCompletedDate = today.toString()
        )

        viewModelScope.launch {
            repository.updateHabit(updatedHabit)
        }
    }

    fun deleteHabit(id: Int?) {
        if (id == null) return

        viewModelScope.launch {
            repository.deleteHabitById(id)
        }
    }

    fun updateHabit(
        id: Int?,
        name: String,
        description: String,
        category: String,
        reminderTime: String?
    ) {
        val existingHabit = _habits.value.find { it.id == id } ?: return

        val updatedHabit = existingHabit.copy(
            name = name,
            description = description,
            category = category,
            reminderTime = reminderTime
        )

        viewModelScope.launch {
            repository.updateHabit(updatedHabit)
        }
    }
}

// factory needed to pass the repo into the viewmodel constructor
class HabitViewModelFactory(
    private val repository: HabitRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HabitViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HabitViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
