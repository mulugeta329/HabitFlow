
package com.example.habitflow.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.habitflow.data.entity.ReminderEntity

@Composable
fun ReminderScreen(
    reminders: List<ReminderEntity>,
    onAddReminderClick: () -> Unit,
    onToggleReminder: (ReminderEntity) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "My Reminders",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onAddReminderClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Add Reminder")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (reminders.isEmpty()) {
            Text("No reminders added yet.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reminders, key = { it.reminderId }) { reminder ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = String.format(
                                        "%02d:%02d",
                                        reminder.hour,
                                        reminder.minute
                                    ),
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Text(
                                    if (reminder.isEnabled) "Enabled" else "Disabled"
                                )
                            }

                            Row {
                                Switch(
                                    checked = reminder.isEnabled,
                                    onCheckedChange = {
                                        onToggleReminder(reminder)
                                    }
                                )

                                IconButton(
                                    onClick = {
                                        onDeleteReminder(reminder)
                                    }
                                ) {
                                    Text("✕")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
