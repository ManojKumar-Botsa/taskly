package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "Health", // Health, Focus, Fitness, Mind, Routine, Learning
    val iconName: String = "fire", // water, fitness, book, meditate, sleep, heart, timer, leaf, star, check, coffee
    val colorHex: Long = 0xFFD71921,
    val targetDaysPerWeek: Int = 7,
    val reminderHour: Int? = null,
    val reminderMinute: Int? = null,
    val createdAt: Long = System.currentTimeMillis()
)
