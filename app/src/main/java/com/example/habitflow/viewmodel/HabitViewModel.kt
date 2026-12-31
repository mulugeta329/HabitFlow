
package com.example.habitflow.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitflow.data.PasswordHasher
import com.example.habitflow.data.entity.HabitEntity
import com.example.habitflow.data.entity.HabitRecordEntity
import com.example.habitflow.data.entity.ReminderEntity
import com.example.habitflow.data.entity.UserEntity
import com.example.habitflow.data.repository.HabitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HabitViewModel(
    private val repository: HabitRepository
) : ViewModel() {

    private val _habits =
        MutableStateFlow<List<HabitEntity>>(emptyList())

    val habits: StateFlow<List<HabitEntity>> =
        _habits.asStateFlow()

    private val _progressRecords =
        MutableStateFlow<List<HabitRecordEntity>>(emptyList())

    val progressRecords: StateFlow<List<HabitRecordEntity>> =
        _progressRecords.asStateFlow()

    // REMINDER STATE
    private val _reminders =
        MutableStateFlow<List<ReminderEntity>>(emptyList())

    val reminders: StateFlow<List<ReminderEntity>> =
        _reminders.asStateFlow()

    private fun getTodayDate(): String {
        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).format(Date())
    }

    // USER REGISTRATION
    fun registerUser(
        fullName: String,
        email: String,
        password: String,
        onResult: (Long?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val cleanEmail = email.trim()
                val existingUser =
                    repository.getUserByEmail(cleanEmail)

                if (existingUser != null) {
                    onResult(null)
                    return@launch
                }

                val (passwordHash, passwordSalt) =
                    PasswordHasher.hashPassword(password)

                val user = UserEntity(
                    fullName = fullName.trim(),
                    email = cleanEmail,
                    passwordHash = passwordHash,
                    passwordSalt = passwordSalt
                )

                onResult(repository.registerUser(user))
            } catch (exception: Exception) {
                onResult(null)
            }
        }
    }

    // USER LOGIN
    fun loginUser(
        email: String,
        password: String,
        onResult: (UserEntity?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val user =
                    repository.getUserByEmail(email.trim())

                if (user != null) {
                    val correct =
                        PasswordHasher.verifyPassword(
                            password,
                            user.passwordHash,
                            user.passwordSalt
                        )

                    onResult(if (correct) user else null)
                } else {
                    onResult(null)
                }
            } catch (exception: Exception) {
                onResult(null)
            }
        }
    }

    // LOAD HABITS
    fun loadHabits(userId: Int) {
        viewModelScope.launch {
            repository.getActiveHabits(userId)
                .collectLatest {
                    _habits.value = it
                }
        }
    }

    // LOAD PROGRESS RECORDS
    fun loadProgress(userId: Int) {
        viewModelScope.launch {
            repository.getUserHabitRecords(userId)
                .collectLatest {
                    _progressRecords.value = it
                }
        }
    }

    // LOAD REMINDERS FOR A USER
    fun loadReminders(userId: Int) {
        viewModelScope.launch {
            repository.getUserReminders(userId)
                .collectLatest {
                    _reminders.value = it
                }
        }
    }

    // ADD REMINDER
    fun addReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.insertReminder(reminder)
        }
    }

    // UPDATE REMINDER
    fun updateReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.updateReminder(reminder)
        }
    }

    // DELETE REMINDER
    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }

    // ADD HABIT
    fun addHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.insertHabit(habit)
        }
    }

    // UPDATE HABIT
    fun updateHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.updateHabit(habit)
        }
    }

    // DELETE HABIT
    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    // MARK HABIT AS COMPLETED
    fun completeHabit(habitId: Int) {
        viewModelScope.launch {
            try {
                val today = getTodayDate()

                val existing =
                    repository.getRecordForDate(habitId, today)

                if (existing == null) {
                    repository.insertRecord(
                        HabitRecordEntity(
                            habitId = habitId,
                            dateKey = today,
                            completed = true,
                            completedAt = System.currentTimeMillis()
                        )
                    )
                }
            } catch (exception: Exception) {
                // Completion could not be saved.
            }
        }
    }

    // CHECK HABIT COMPLETION
    fun checkHabitCompletion(
        habitId: Int,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val record =
                    repository.getRecordForDate(
                        habitId,
                        getTodayDate()
                    )

                onResult(record?.completed == true)
            } catch (exception: Exception) {
                onResult(false)
            }
        }
    }

    // CALCULATE CURRENT HABIT STREAK
    fun getHabitStreak(habitId: Int): Int {
        val completedDates = _progressRecords.value
            .filter {
                it.habitId == habitId && it.completed
            }
            .map { it.dateKey }
            .toSet()

        val dateFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        val calendar = Calendar.getInstance()
        var streak = 0

        // Allow a streak to continue if today
        // has not yet been completed.
        if (!completedDates.contains(getTodayDate())) {
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }

        while (true) {
            val date = dateFormat.format(calendar.time)

            if (date in completedDates) {
                streak++
                calendar.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }

        return streak
    }
}
