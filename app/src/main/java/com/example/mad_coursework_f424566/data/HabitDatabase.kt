package com.example.mad_coursework_f424566.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [HabitEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HabitDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao

    companion object {
        // volatile ensures changes to the instance are visible to all threads immediately
        @Volatile
        private var Instance: HabitDatabase? = null

        // returns the existing instance or creates a new one
        fun getDatabase(context: Context): HabitDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    HabitDatabase::class.java,
                    "habit_database"
                ).build().also { Instance = it }
            }
        }
    }
}
