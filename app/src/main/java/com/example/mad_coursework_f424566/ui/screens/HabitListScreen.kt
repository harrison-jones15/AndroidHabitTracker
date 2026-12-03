package com.example.mad_coursework_f424566.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.mad_coursework_f424566.data.Habit
import java.time.LocalDate

@Composable
fun HabitListScreen(
    habits: List<Habit>,
    onGoToAddHabit: () -> Unit,
    onGoToHabitDetail: (Int) -> Unit,
    onGoToSettings: () -> Unit
) {
    val today = LocalDate.now().toString()
    val yesterday = LocalDate.now().minusDays(1).toString()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "HabitTrakr",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onGoToAddHabit,
                modifier = Modifier.weight(1f)
            ) {
                Text("Add Habit")
            }
            Button(
                onClick = onGoToSettings,
                modifier = Modifier.weight(1f)
            ) {
                Text("Settings")
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        // show an empty state message if no habits have been added yet
        if (habits.isEmpty()) {
            Text(
                text = "No habits yet. Add your first habit to get started.",
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            // lazycoluumn only renders visible items so it handles large lists efficiently
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(habits) { habit ->

                    // work out the completion status based on when the habit was last completed
                    // completed today = green, incomplete today or never done = amber, missed a day = red
                    val (statusText, statusColor) = when (habit.lastCompletedDate) {
                        today -> Pair("Completed today", Color(0xFF2E7D32))
                        yesterday -> Pair("Incomplete today", Color(0xFFF57F17))
                        null -> Pair("Incomplete today", Color(0xFFF57F17))
                        else -> Pair("Missed day", Color(0xFFC62828))
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onGoToHabitDetail(habit.id) },
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = habit.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Streak: ${habit.streak} day(s)",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Reminder Time: ${habit.reminderTime ?: "Not set"}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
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
}
