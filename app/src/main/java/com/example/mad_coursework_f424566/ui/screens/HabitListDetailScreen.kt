package com.example.mad_coursework_f424566.ui.screens

import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mad_coursework_f424566.data.Habit
import com.example.mad_coursework_f424566.viewmodel.HabitViewModel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

// adaptive layout version of the app that combines detail and list screeens
@Composable
fun HabitListDetailScreen(
    habits: List<Habit>,
    selectedHabit: Habit?,
    habitViewModel: HabitViewModel,
    onHabitSelected: (Int) -> Unit,
    onGoToAddHabit: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onGoToSettings: () -> Unit
) {
    val today = LocalDate.now().toString()
    val yesterday = LocalDate.now().minusDays(1).toString()
    val context = LocalContext.current

    Row(modifier = Modifier.fillMaxSize()) {

        // left panel - habit list
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(16.dp)
        ) {
            Text(
                text = "HabitTrakr",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onGoToAddHabit,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Habit")
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (habits.isEmpty()) {
                Text(
                    text = "No habits yet. Add your first habit to get started.",
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(habits) { habit ->

                        // highlight the currently selected habit with a different card color
                        val isSelected = habit.id == selectedHabit?.id

                        val (statusText, statusColor) = when (habit.lastCompletedDate) {
                            today -> Pair("Completed today", Color(0xFF2E7D32))
                            yesterday -> Pair("Incomplete today", Color(0xFFF57F17))
                            null -> Pair("Incomplete today", Color(0xFFF57F17))
                            else -> Pair("Missed day", Color(0xFFC62828))
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onHabitSelected(habit.id) },
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = if (isSelected) 8.dp else 4.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = habit.name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Streak: ${habit.streak} day(s)",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = statusColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // vertical divider between the two panels
        VerticalDivider(modifier = Modifier.fillMaxHeight())

        // right panel - habit detail or prompt to select one
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (selectedHabit == null) {
                Text(
                    text = "Select a habit to see its details",
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                val alreadyCompletedToday = selectedHabit.lastCompletedDate == today

                Text(
                    text = selectedHabit.name,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Description", style = MaterialTheme.typography.titleMedium)
                        Text(selectedHabit.description)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Category", style = MaterialTheme.typography.titleMedium)
                        Text(selectedHabit.category)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Reminder Time", style = MaterialTheme.typography.titleMedium)
                        Text(selectedHabit.reminderTime ?: "Not set")
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Current Streak", style = MaterialTheme.typography.titleMedium)
                        Text("${selectedHabit.streak} day(s)")
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))

                // button is disabled once the habit has been marked as done today
                Button(
                    onClick = { habitViewModel.incrementStreak(selectedHabit.id) },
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

                // uses an implicit intent via the android share sheet to share progress with any app
                Button(
                    onClick = {
                        val shareText =
                            "I've built a ${selectedHabit.streak} day streak for ${selectedHabit.name} on HabitTrakr!"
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

                // launches an implicit intent to add the habit as a calendar event
                Button(
                    onClick = {
                        val reminderTime = selectedHabit.reminderTime ?: "09:00"
                        val time = try {
                            LocalTime.parse(reminderTime)
                        } catch (e: Exception) {
                            LocalTime.of(9, 0)
                        }
                        val startDateTime = LocalDateTime.of(LocalDate.now(), time)
                        val endDateTime = startDateTime.plusMinutes(30)
                        val startMillis = startDateTime
                            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                        val endMillis = endDateTime
                            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

                        val calendarIntent = Intent(Intent.ACTION_INSERT).apply {
                            data = CalendarContract.Events.CONTENT_URI
                            putExtra(CalendarContract.Events.TITLE, selectedHabit.name)
                            putExtra(CalendarContract.Events.DESCRIPTION, selectedHabit.description)
                            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
                            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
                        }
                        context.startActivity(calendarIntent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add to Calendar")
                }
            }
        }
    }
}
