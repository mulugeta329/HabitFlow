
package com.example.habitflow.data.repository

import com.example.habitflow.data.dao.HabitDao
import com.example.habitflow.data.entity.HabitEntity
import com.example.habitflow.data.entity.HabitRecordEntity
import com.example.habitflow.data.entity.ReminderEntity
import com.example.habitflow.data.entity.UserEntity
import kotlinx.coroutines.flow.Flow

class HabitRepository(
    private val habitDao: HabitDao
) {

    // USER OPERATIONS
    suspend fun registerUser(user: UserEntity): Long =
        habitDao.insertUser(user)

    suspend fun getUserByEmail(email: String): UserEntity? =
        habitDao.getUserByEmail(email)

    suspend fun getUserById(userId: Int): UserEntity? =
        habitDao.getUserById(userId)

    // HABIT OPERATIONS
    suspend fun insertHabit(habit: HabitEntity): Long =
        habitDao.insertHabit(habit)

    suspend fun updateHabit(habit: HabitEntity) =
        habitDao.updateHabit(habit)

    suspend fun deleteHabit(habit: HabitEntity) =
        habitDao.deleteHabit(habit)

    fun getActiveHabits(userId: Int): Flow<List<HabitEntity>> =
        habitDao.getActiveHabits(userId)

    suspend fun getHabitById(habitId: Int): HabitEntity? =
        habitDao.getHabitById(habitId)

    // HABIT RECORD OPERATIONS
    suspend fun insertRecord(record: HabitRecordEntity) =
        habitDao.insertRecord(record)

    suspend fun getRecordForDate(
        habitId: Int,
        dateKey: String
    ): HabitRecordEntity? =
        habitDao.getRecordForDate(habitId, dateKey)

    fun getHabitHistory(habitId: Int): Flow<List<HabitRecordEntity>> =
        habitDao.getHabitHistory(habitId)

    fun getUserHabitRecords(userId: Int): Flow<List<HabitRecordEntity>> =
        habitDao.getUserHabitRecords(userId)

    // REMINDER OPERATIONS
    suspend fun insertReminder(reminder: ReminderEntity): Long =
        habitDao.insertReminder(reminder)

    suspend fun updateReminder(reminder: ReminderEntity) =
        habitDao.updateReminder(reminder)

    suspend fun deleteReminder(reminder: ReminderEntity) =
        habitDao.deleteReminder(reminder)

    fun getReminders(habitId: Int): Flow<List<ReminderEntity>> =
        habitDao.getReminders(habitId)

    fun getUserReminders(userId: Int): Flow<List<ReminderEntity>> =
        habitDao.getUserReminders(userId)
}
