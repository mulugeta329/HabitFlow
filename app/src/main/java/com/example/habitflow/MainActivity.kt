
package com.example.habitflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.habitflow.data.database.HabitDatabase
import com.example.habitflow.data.repository.HabitRepository
import com.example.habitflow.navigation.HabitNavigation

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = HabitDatabase.getDatabase(applicationContext)
        val repository = HabitRepository(database.habitDao())

        setContent {
            MaterialTheme {
                Surface {
                    HabitNavigation(repository)
                }
            }
        }
    }
}
