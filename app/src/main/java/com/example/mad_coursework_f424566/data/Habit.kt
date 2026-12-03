package com.example.mad_coursework_f424566.data

data class Habit(
    val id: Int,
    val name: String,
    val description: String,
    val streak: Int,
    val lastCompletedDate: String? = null,
    val category: String = "Other",
    val reminderTime: String? = null
)