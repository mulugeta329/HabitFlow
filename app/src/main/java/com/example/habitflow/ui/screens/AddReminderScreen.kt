
package com.example.habitflow.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.habitflow.data.entity.HabitEntity
import com.example.habitflow.data.entity.ReminderEntity
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddReminderScreen(
    habits: List<HabitEntity>,
    onSaveReminder: (ReminderEntity) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current

    var selectedHabitId by remember {
        mutableIntStateOf(0)
    }

    var selectedHour by remember {
        mutableIntStateOf(8)
    }

    var selectedMinute by remember {
        mutableIntStateOf(0)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    val selectedHabit = habits.firstOrNull {
        it.habitId == selectedHabitId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Add Reminder",
            style = MaterialTheme.typography.headlineMedium
        )

        if (habits.isEmpty()) {
            Text("Please create a habit before adding a reminder.")
        } else {
            Text("Select Habit")

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = {
                    expanded = !expanded
                }
            ) {
                OutlinedTextField(
                    value = selectedHabit?.title ?: "Choose a habit",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Habit") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = expanded
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = true
                        )
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = {
                        expanded = false
                    }
                ) {
                    habits.forEach { habit ->
                        DropdownMenuItem(
                            text = { Text(habit.title) },
                            onClick = {
                                selectedHabitId = habit.habitId
                                expanded = false
                            }
                        )
                    }
                }
            }

            Text("Reminder Time")

            Button(
                onClick = {
                    TimePickerDialog(
                        context,
                        { _, hour, minute ->
                            selectedHour = hour
                            selectedMinute = minute
                        },
                        selectedHour,
                        selectedMinute,
                        true
                    ).show()
                }
            ) {
                Text(
                    String.format(
                        Locale.getDefault(),
                        "%02d:%02d",
                        selectedHour,
                        selectedMinute
                    )
                )
            }

            Button(
                onClick = {
                    if (selectedHabitId != 0) {
                        onSaveReminder(
                            ReminderEntity(
                                habitId = selectedHabitId,
                                hour = selectedHour,
                                minute = selectedMinute,
                                isEnabled = true
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedHabitId != 0
            ) {
                Text("Save Reminder")
            }
        }

        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }
}
