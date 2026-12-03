package com.example.mad_coursework_f424566.ui.screens

import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mad_coursework_f424566.data.Habit
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.LocalTime
import java.time.LocalDate

@Composable
fun HabitDetailScreen(
    habit: Habit?,
    onIncrement: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {
    val today = LocalDate.now().toString()
    val alreadyCompletedToday = habit?.lastCompletedDate == today
    val context = LocalContext.current

    // return early if there is no habit to display
    if (habit == null) return

    // launches an implicit intent to add the habit as a calendar event
    fun addHabitToCalendar() {
        val reminderTime = habit.reminderTime ?: "09:00"

        val time = try {
            LocalTime.parse(reminderTime)
        } catch (e: Exception) {
            LocalTime.of(9, 0)
        }

        val startDateTime = LocalDateTime.of(LocalDate.now(), time)
        val endDateTime = startDateTime.plusMinutes(30)

        val startMillis = startDateTime
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val endMillis = endDateTime
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val calendarIntent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, habit.name)
            putExtra(CalendarContract.Events.DESCRIPTION, habit.description)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
        }

        context.startActivity(calendarIntent)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 700.dp)
                .padding(16.dp)
            ) {
            Text(
                text = habit.name,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Description", style = MaterialTheme.typography.titleMedium)
                    Text(habit.description)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Category", style = MaterialTheme.typography.titleMedium)
                    Text(habit.category)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Reminder Time", style = MaterialTheme.typography.titleMedium)
                    Text(habit.reminderTime ?: "Not set")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Current Streak", style = MaterialTheme.typography.titleMedium)
                    Text("${habit.streak} day(s)")
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            // button is disabled once the habit has been marked as done today
            Button(
                onClick = onIncrement,
                enabled = !alreadyCompletedToday,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (alreadyCompletedToday) "Already Completed Today"
                    else "Mark as Done Today"
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onEdit,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Edit Habit")
            }
            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete Habit")
            }
            Spacer(modifier = Modifier.height(10.dp))

            // uses an implicit intent via sharesheet
            Button(
                onClick = {
                    val shareText =
                        "I've built a ${habit.streak} day streak for ${habit.name} on HabitTrakr!"
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(
                        Intent.createChooser(shareIntent, "Share your progress")
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Share Progress")
            }
            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { addHabitToCalendar() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add to Calendar")
            }
            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back")
            }
        }
    }
}
