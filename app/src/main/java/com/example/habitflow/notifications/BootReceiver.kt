
package com.example.habitflow.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.habitflow.data.database.HabitDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
            return
        }

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database =
                    HabitDatabase.getDatabase(context.applicationContext)

                val dao = database.habitDao()

                val reminders = dao.getAllReminders().first()

                for (reminder in reminders) {

                    if (!reminder.isEnabled) continue

                    val habit = dao.getHabitById(reminder.habitId)
                        ?: continue

                    ReminderScheduler.scheduleDaily(
                        context = context.applicationContext,
                        reminder = reminder,
                        habitTitle = habit.title
                    )
                }

            } finally {
                pendingResult.finish()
            }
        }
    }
}
