package com.example.habitflow.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.habitflow.data.dao.HabitDao
import com.example.habitflow.data.entity.UserEntity
import com.example.habitflow.data.entity.HabitEntity
import com.example.habitflow.data.entity.HabitRecordEntity
import com.example.habitflow.data.entity.ReminderEntity

@Database(
    entities = [
        UserEntity::class,
        HabitEntity::class,
        HabitRecordEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HabitDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao

    companion object {
        @Volatile
        private var INSTANCE: HabitDatabase? = null

        fun getDatabase(context: Context): HabitDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HabitDatabase::class.java,
                    "habitflow_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}