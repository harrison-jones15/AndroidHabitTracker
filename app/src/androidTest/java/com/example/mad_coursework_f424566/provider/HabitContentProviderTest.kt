package com.example.mad_coursework_f424566.provider

import android.content.ContentValues
import android.database.Cursor
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HabitContentProviderTest {

    @Before
    fun setUp() {
    }

    @Test
    fun insertHabit_andQueryAll_returnsInsertedHabit() {
        val resolver = ApplicationProvider.getApplicationContext<android.content.Context>().contentResolver

        val values = ContentValues().apply {
            put(HabitContract.HabitColumns.COLUMN_NAME, "Read")
            put(HabitContract.HabitColumns.COLUMN_DESCRIPTION, "Read 10 pages")
            put(HabitContract.HabitColumns.COLUMN_STREAK, 0)
            put(HabitContract.HabitColumns.COLUMN_LAST_COMPLETED_DATE, "")
            put(HabitContract.HabitColumns.COLUMN_CATEGORY, "Study")
            put(HabitContract.HabitColumns.COLUMN_REMINDER_TIME, "18:00")
        }

        val insertedUri = resolver.insert(HabitContract.CONTENT_URI, values)
        assertNotNull(insertedUri)

        val cursor = resolver.query(HabitContract.CONTENT_URI, null, null, null, null)
        assertNotNull(cursor)
        cursor!!.use {
            assertTrue(it.moveToFirst())
            val nameIndex = it.getColumnIndexOrThrow(HabitContract.HabitColumns.COLUMN_NAME)
            assertEquals("Read", it.getString(nameIndex))
        }
    }

    @Test
    fun insertHabit_andQueryById_returnsCorrectHabit() {
        val resolver = ApplicationProvider.getApplicationContext<android.content.Context>().contentResolver

        val values = ContentValues().apply {
            put(HabitContract.HabitColumns.COLUMN_NAME, "Workout")
            put(HabitContract.HabitColumns.COLUMN_DESCRIPTION, "Gym session")
            put(HabitContract.HabitColumns.COLUMN_STREAK, 5)
            put(HabitContract.HabitColumns.COLUMN_LAST_COMPLETED_DATE, "2026-03-29")
            put(HabitContract.HabitColumns.COLUMN_CATEGORY, "Fitness")
            put(HabitContract.HabitColumns.COLUMN_REMINDER_TIME, "07:30")
        }

        val insertedUri = resolver.insert(HabitContract.CONTENT_URI, values)
        assertNotNull(insertedUri)

        val cursor = resolver.query(insertedUri!!, null, null, null, null)
        assertNotNull(cursor)
        cursor!!.use {
            assertTrue(it.moveToFirst())
            val streakIndex = it.getColumnIndexOrThrow(HabitContract.HabitColumns.COLUMN_STREAK)
            assertEquals(5, it.getInt(streakIndex))
        }
    }

    @Test
    fun deleteHabit_removesHabit() {
        val resolver = ApplicationProvider.getApplicationContext<android.content.Context>().contentResolver

        val values = ContentValues().apply {
            put(HabitContract.HabitColumns.COLUMN_NAME, "Meditate")
            put(HabitContract.HabitColumns.COLUMN_DESCRIPTION, "10 minutes")
            put(HabitContract.HabitColumns.COLUMN_STREAK, 2)
            put(HabitContract.HabitColumns.COLUMN_CATEGORY, "Health")
            put(HabitContract.HabitColumns.COLUMN_REMINDER_TIME, "21:00")
        }

        val insertedUri = resolver.insert(HabitContract.CONTENT_URI, values)
        assertNotNull(insertedUri)

        val rowsDeleted = resolver.delete(insertedUri!!, null, null)
        assertEquals(1, rowsDeleted)

        val cursor = resolver.query(insertedUri, null, null, null, null)
        assertNotNull(cursor)
        cursor!!.use {
            assertEquals(0, it.count)
        }
    }
}