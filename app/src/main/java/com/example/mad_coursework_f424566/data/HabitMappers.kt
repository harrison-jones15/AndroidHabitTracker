package com.example.mad_coursework_f424566.data

fun HabitEntity.toHabit(): Habit {
    return Habit(
        id = id,
        name = name,
        description = description,
        streak = streak,
        lastCompletedDate = lastCompletedDate,
        category = category,
        reminderTime = reminderTime
    )
}

fun Habit.toEntity(): HabitEntity {
    return HabitEntity(
        id = id,
        name = name,
        description = description,
        streak = streak,
        lastCompletedDate = lastCompletedDate,
        category = category,
        reminderTime = reminderTime
    )
}
