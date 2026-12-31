package com.example.habitflow.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "habit_records",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["habitId"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habitId", "dateKey"], unique = true)
    ]
)
data class HabitRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val recordId: Int = 0,
    val habitId: Int,
    val dateKey: String,
    val completed: Boolean = false,
    val completedAt: Long? = null
)