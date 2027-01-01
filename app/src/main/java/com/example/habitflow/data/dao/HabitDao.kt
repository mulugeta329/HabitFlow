
package com.example.habitflow.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.habitflow.data.entity.HabitEntity
import com.example.habitflow.data.entity.HabitRecordEntity
import com.example.habitflow.data.entity.ReminderEntity
import com.example.habitflow.data.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    // USER OPERATIONS
    @Insert
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: Int): UserEntity?

    // HABIT OPERATIONS
    @Insert
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("""
        SELECT * FROM habits
        WHERE userId = :userId AND isActive = 1
        ORDER BY createdAt DESC
    """)
    fun getActiveHabits(userId: Int): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE habitId = :habitId LIMIT 1")
    suspend fun getHabitById(habitId: Int): HabitEntity?

    // HABIT RECORD OPERATIONS
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: HabitRecordEntity)

    @Query("""
        SELECT * FROM habit_records
        WHERE habitId = :habitId AND dateKey = :dateKey
        LIMIT 1
    """)
    suspend fun getRecordForDate(
        habitId: Int,
        dateKey: String
    ): HabitRecordEntity?

    @Query("""
        SELECT * FROM habit_records
        WHERE habitId = :habitId
        ORDER BY dateKey DESC
    """)
    fun getHabitHistory(habitId: Int): Flow<List<HabitRecordEntity>>

    @Query("""
        SELECT habit_records.*
        FROM habit_records
        INNER JOIN habits
        ON habit_records.habitId = habits.habitId
        WHERE habits.userId = :userId
        ORDER BY habit_records.dateKey DESC
    """)
    fun getUserHabitRecords(userId: Int): Flow<List<HabitRecordEntity>>

    // REMINDER OPERATIONS
    @Insert
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)

    @Query("SELECT * FROM reminders WHERE habitId = :habitId")
    fun getReminders(habitId: Int): Flow<List<ReminderEntity>>

    @Query("""
        SELECT reminders.*
        FROM reminders
        INNER JOIN habits
        ON reminders.habitId = habits.habitId
        WHERE habits.userId = :userId
        ORDER BY reminders.hour ASC, reminders.minute ASC
    """)
    fun getUserReminders(userId: Int): Flow<List<ReminderEntity>>

    // ALL REMINDERS - USED AFTER DEVICE RESTART
    @Query("SELECT * FROM reminders")
    fun getAllReminders(): Flow<List<ReminderEntity>>
}
