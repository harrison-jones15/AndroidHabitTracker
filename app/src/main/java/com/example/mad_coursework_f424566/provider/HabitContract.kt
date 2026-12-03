package com.example.mad_coursework_f424566.provider

import android.net.Uri
import android.provider.BaseColumns

object HabitContract {
    const val AUTHORITY = "com.example.mad_coursework_f424566.provider"
    const val PATH_HABITS = "habits"

    val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/$PATH_HABITS")

    object HabitColumns : BaseColumns {
        const val TABLE_NAME = "habits"
        const val COLUMN_ID = "id"
        const val COLUMN_NAME = "name"
        const val COLUMN_DESCRIPTION = "description"
        const val COLUMN_STREAK = "streak"
        const val COLUMN_LAST_COMPLETED_DATE = "lastCompletedDate"
        const val COLUMN_CATEGORY = "category"
        const val COLUMN_REMINDER_TIME = "reminderTime"
    }
}