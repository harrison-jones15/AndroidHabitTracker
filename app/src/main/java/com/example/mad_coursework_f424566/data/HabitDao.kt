package com.example.mad_coursework_f424566.data

import android.database.Cursor
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    // returns a flow so the ui updates automatically when the database changes
    @Query("SELECT * FROM habits ORDER BY id ASC")
    fun getAllHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    suspend fun getHabitById(id: Int): HabitEntity?

    // returns the new row id to schedule a notification for it
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabitById(id: Int)

    // synchronous cursor returning methods for use by the content provider
    @Query("SELECT * FROM habits ORDER BY id ASC")
    fun getAllHabitsCursor(): Cursor

    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    fun getHabitByIdCursor(id: Int): Cursor

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertHabitSync(habit: HabitEntity): Long

    @Query("DELETE FROM habits WHERE id = :id")
    fun deleteHabitByIdSync(id: Int): Int
}
