package com.example.habitflow.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val habitId: Int = 0,
    val userId: Int,
    val title: String,
    val description: String = "",
    val category: String = "Personal",
    val frequency: String = "Daily",
    val targetCount: Int = 1,
    val color: String = "#7056A8",
    val icon: String = "check_circle",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)