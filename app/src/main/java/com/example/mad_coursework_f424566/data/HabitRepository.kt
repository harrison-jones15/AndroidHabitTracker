package com.example.mad_coursework_f424566.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HabitRepository(private val habitDao: HabitDao) {

    // maps each entity to a domain model so the ui layer never depends on room entities directly
    val allHabits: Flow<List<Habit>> =
        habitDao.getAllHabits().map { entities ->
            entities.map { it.toHabit() }
        }

    // returns the new id to schedule a notification asap
    suspend fun addHabit(
        name: String,
        description: String,
        category: String,
        reminderTime: String?
    ): Int {
        return habitDao.insertHabit(
            HabitEntity(
                name = name,
                description = description,
                streak = 0,
                lastCompletedDate = null,
                category = category,
                reminderTime = reminderTime
            )
        ).toInt()
    }

    suspend fun updateHabit(habit: Habit) {
        habitDao.updateHabit(habit.toEntity())
    }

    suspend fun deleteHabitById(id: Int) {
        habitDao.deleteHabitById(id)
    }
}
