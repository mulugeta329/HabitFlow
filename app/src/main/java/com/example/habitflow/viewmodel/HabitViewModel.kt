
package com.example.habitflow.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitflow.data.entity.HabitEntity
import com.example.habitflow.data.entity.HabitRecordEntity
import com.example.habitflow.data.entity.ReminderEntity
import com.example.habitflow.data.entity.UserEntity
import com.example.habitflow.data.repository.HabitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HabitViewModel(
    private val repository: HabitRepository
) : ViewModel() {

    // HABIT STATE
    private val _habits =
        MutableStateFlow<List<HabitEntity>>(emptyList())
    val habits: StateFlow<List<HabitEntity>> =
        _habits.asStateFlow()

    // PROGRESS STATE
    private val _progressRecords =
        MutableStateFlow<List<HabitRecordEntity>>(emptyList())
    val progressRecords: StateFlow<List<HabitRecordEntity>> =
        _progressRecords.asStateFlow()

    // REMINDER STATE
    private val _reminders =
        MutableStateFlow<List<ReminderEntity>>(emptyList())
    val reminders: StateFlow<List<ReminderEntity>> =
        _reminders.asStateFlow()

    // USER OPERATIONS
    fun registerUser(
        fullName: String,
        email: String,
        password: String,
        onResult: (Long?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val user = UserEntity(
                    fullName = fullName,
                    email = email,
                    passwordHash = "",
                    passwordSalt = ""
                )

                val result = repository.registerUser(user)
                onResult(result)
            } catch (exception: Exception) {
                onResult(null)
            }
        }
    }

    fun loginUser(
        email: String,
        password: String,
        onResult: (UserEntity?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val user = repository.getUserByEmail(email)

                if (user != null) {
                    onResult(user)
                } else {
                    onResult(null)
                }
            } catch (exception: Exception) {
                onResult(null)
            }
        }
    }

    // LOAD DATA
    fun loadHabits(userId: Int) {
        viewModelScope.launch {
            repository.getActiveHabits(userId).collect {
                _habits.value = it
            }
        }
    }

    fun loadProgress(userId: Int) {
        viewModelScope.launch {
            repository.getUserHabitRecords(userId).collect {
                _progressRecords.value = it
            }
        }
    }

    fun loadReminders(userId: Int) {
        viewModelScope.launch {
            repository.getUserReminders(userId).collect {
                _reminders.value = it
            }
        }
    }

    // HABIT OPERATIONS
    fun addHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.insertHabit(habit)
        }
    }

    fun updateHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.updateHabit(habit)
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    // PROGRESS OPERATIONS
    fun completeHabit(habitId: Int) {
        viewModelScope.launch {
            // Keep your existing completion implementation here.
        }
    }

    fun checkHabitCompletion(
        habitId: Int,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            // Keep your existing completion-check implementation here.
            onResult(false)
        }
    }

    fun getHabitStreak(habitId: Int): Int {
        // Keep your existing streak calculation here.
        return 0
    }

    // REMINDER OPERATIONS
    fun addReminder(
        reminder: ReminderEntity,
        onResult: (ReminderEntity?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val reminderId =
                    repository.insertReminder(reminder)

                val savedReminder = reminder.copy(
                    reminderId = reminderId.toInt()
                )

                onResult(savedReminder)
            } catch (exception: Exception) {
                onResult(null)
            }
        }
    }

    fun updateReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.updateReminder(reminder)
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }
}
