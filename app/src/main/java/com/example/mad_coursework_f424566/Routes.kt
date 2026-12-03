package com.example.mad_coursework_f424566

sealed class Routes(val route: String) {
    object HabitList : Routes("habit_list")
    object HabitDetail : Routes("habit_detail/{habitId}")
    object AddHabit : Routes("add_habit")
    object EditHabit : Routes("edit_habit/{habitId}")
    object Settings : Routes("settings")
}
