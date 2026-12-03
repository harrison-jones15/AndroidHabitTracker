package com.example.mad_coursework_f424566.provider

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri
import com.example.mad_coursework_f424566.data.HabitDatabase
import com.example.mad_coursework_f424566.data.HabitDao
import com.example.mad_coursework_f424566.data.HabitEntity

class HabitContentProvider : ContentProvider() {

    companion object {
        private const val HABITS = 1
        private const val HABIT_ID = 2

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(HabitContract.AUTHORITY, HabitContract.PATH_HABITS, HABITS)
            addURI(HabitContract.AUTHORITY, "${HabitContract.PATH_HABITS}/#", HABIT_ID)
        }
    }

    private lateinit var habitDao: HabitDao

    override fun onCreate(): Boolean {
        val context = context ?: return false
        habitDao = HabitDatabase.getDatabase(context).habitDao()
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        return when (uriMatcher.match(uri)) {
            HABITS -> {
                val cursor = habitDao.getAllHabitsCursor()
                cursor.setNotificationUri(context?.contentResolver, uri)
                cursor
            }
            HABIT_ID -> {
                val id = ContentUris.parseId(uri)
                val cursor = habitDao.getHabitByIdCursor(id.toInt())
                cursor.setNotificationUri(context?.contentResolver, uri)
                cursor
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        if (uriMatcher.match(uri) != HABITS) {
            throw IllegalArgumentException("Invalid URI for insert: $uri")
        }

        val v = values ?: return null
        val habit = HabitEntity(
            name = v.getAsString(HabitContract.HabitColumns.COLUMN_NAME) ?: "",
            description = v.getAsString(HabitContract.HabitColumns.COLUMN_DESCRIPTION) ?: "",
            streak = v.getAsInteger(HabitContract.HabitColumns.COLUMN_STREAK) ?: 0,
            lastCompletedDate = v.getAsString(HabitContract.HabitColumns.COLUMN_LAST_COMPLETED_DATE),
            category = v.getAsString(HabitContract.HabitColumns.COLUMN_CATEGORY) ?: "Other",
            reminderTime = v.getAsString(HabitContract.HabitColumns.COLUMN_REMINDER_TIME)
        )

        val newId = habitDao.insertHabitSync(habit)
        if (newId == -1L) return null

        val newUri = ContentUris.withAppendedId(HabitContract.CONTENT_URI, newId)
        context?.contentResolver?.notifyChange(newUri, null)
        context?.contentResolver?.notifyChange(HabitContract.CONTENT_URI, null)
        return newUri
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        val rowsDeleted = when (uriMatcher.match(uri)) {
            HABIT_ID -> {
                val id = ContentUris.parseId(uri)
                habitDao.deleteHabitByIdSync(id.toInt())
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }

        if (rowsDeleted > 0) {
            context?.contentResolver?.notifyChange(uri, null)
            context?.contentResolver?.notifyChange(HabitContract.CONTENT_URI, null)
        }

        return rowsDeleted
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        throw UnsupportedOperationException("Update operation is not supported")
    }

    override fun getType(uri: Uri): String {
        return when (uriMatcher.match(uri)) {
            HABITS -> "vnd.android.cursor.dir/${HabitContract.AUTHORITY}.${HabitContract.PATH_HABITS}"
            HABIT_ID -> "vnd.android.cursor.item/${HabitContract.AUTHORITY}.${HabitContract.PATH_HABITS}"
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
    }
}
