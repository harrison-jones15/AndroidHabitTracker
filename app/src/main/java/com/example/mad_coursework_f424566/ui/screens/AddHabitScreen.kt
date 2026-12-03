package com.example.mad_coursework_f424566.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mad_coursework_f424566.data.Habit
import com.example.mad_coursework_f424566.viewmodel.HabitViewModel
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import android.app.TimePickerDialog
import android.widget.TimePicker
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Alignment
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import java.util.Calendar
import com.example.mad_coursework_f424566.notifications.NotificationScheduler

@Composable
fun AddHabitScreen(
    habitViewModel: HabitViewModel,
    existingHabit: Habit? = null,
    notificationsEnabled: Boolean = true,
    onBack: () -> Unit
) {
    var name by rememberSaveable(existingHabit) { mutableStateOf(existingHabit?.name ?: "") }
    var description by rememberSaveable(existingHabit) { mutableStateOf(existingHabit?.description ?: "") }
    var isSubmitting by remember { mutableStateOf(false) }
    val categoryOptions = listOf("Health", "Fitness", "Study", "Work", "Personal", "Other")
    var category by rememberSaveable(existingHabit) { mutableStateOf(existingHabit?.category ?: "") }
    var reminderTime by rememberSaveable(existingHabit) { mutableStateOf(existingHabit?.reminderTime ?: "") }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    val timePickerDialog = TimePickerDialog(
        context,
        { _: TimePicker, hour: Int, minute: Int ->
            reminderTime = String.format("%02d:%02d", hour, minute)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    // request notification permission in context for best practice
    val requestNotificationPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // display edit habit or add habit heading depending on whether an existing habit was passed in
            // i.e., screen user is on
            Text(
                text = (if (existingHabit == null) "Add Habit" else "Edit Habit"),
                style = MaterialTheme.typography.headlineMedium
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Habit Name") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Category")
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (category.isNotBlank()) category else "Select Category")
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                categoryOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            category = option
                            expanded = false
                        }
                    )
                }
            }
            Text("Reminder Time")
            OutlinedButton(
                onClick = { timePickerDialog.show() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (reminderTime.isNotBlank()) reminderTime else "Select Time"
                )
            }

            // prevent user from submitting with empty fields
            val canSave =
                !isSubmitting &&
                        name.isNotBlank() &&
                        description.isNotBlank() &&
                        category.isNotBlank() &&
                        reminderTime.isNotBlank()

            Button(
                onClick = {
                    if (canSave) {
                        isSubmitting = true
                        if (existingHabit == null) {
                            habitViewModel.addHabit(
                                name = name.trim(),
                                description = description.trim(),
                                category = category,
                                reminderTime = reminderTime.ifBlank { null }
                            ) { newHabitId ->
                                // only schedule the reminder if notifications are enabled in settings
                                if (notificationsEnabled) {
                                    reminderTime.ifBlank { null }?.let {
                                        NotificationScheduler.scheduleHabitReminder(
                                            context = context,
                                            habitId = newHabitId,
                                            habitName = name.trim(),
                                            reminderTime = it
                                        )
                                    }
                                }
                            }
                        } else {
                            // cancel the old reminder in case the time has changed
                            NotificationScheduler.cancelHabitReminder(context, existingHabit.id)
                            habitViewModel.updateHabit(
                                id = existingHabit.id,
                                name = name.trim(),
                                description = description.trim(),
                                category = category,
                                reminderTime = reminderTime.ifBlank { null }
                            )
                            // only reschedule if notifications are enabled in settings
                            if (notificationsEnabled) {
                                reminderTime.ifBlank { null }?.let {
                                    NotificationScheduler.scheduleHabitReminder(
                                        context = context,
                                        habitId = existingHabit.id,
                                        habitName = name.trim(),
                                        reminderTime = it
                                    )
                                }
                            }
                        }
                        onBack()
                    }
                },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (existingHabit == null) "Save Habit" else "Update Habit")
            }
            Button(
                onClick = onBack,
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancel")
            }
        }
    }
}
