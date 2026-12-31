
package com.example.habitflow.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.habitflow.data.entity.HabitEntity

@Composable
fun AddHabitScreen(
    userId: Int,
    onSaveClick: (HabitEntity) -> Unit,
    onCancelClick: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Personal") }
    var frequency by remember { mutableStateOf("Daily") }

    val categories = listOf(
        "Personal", "Health", "Study", "Fitness", "Work"
    )

    val frequencies = listOf(
        "Daily", "Weekly"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Add New Habit",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Habit Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Category")

        categories.forEach { item ->
            Row {
                RadioButton(
                    selected = category == item,
                    onClick = { category = item }
                )
                Text(
                    text = item,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Frequency")

        frequencies.forEach { item ->
            Row {
                RadioButton(
                    selected = frequency == item,
                    onClick = { frequency = item }
                )
                Text(
                    text = item,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (title.isNotBlank()) {
                    onSaveClick(
                        HabitEntity(
                            userId = userId,
                            title = title.trim(),
                            description = description.trim(),
                            category = category,
                            frequency = frequency
                        )
                    )
                }
            },
            enabled = title.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Save Habit")
        }

        TextButton(
            onClick = onCancelClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }
}
