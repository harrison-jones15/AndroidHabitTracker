package com.example.mad_coursework_f424566.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val streak: Int,
    val lastCompletedDate: String? = null,
    val category: String = "Other",
    val reminderTime: String? = null
)