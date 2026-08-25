package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "task_completions",
    indices = [Index(value = ["taskId", "dateString"], unique = true)]
)
data class TaskDailyCompletion(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val taskId: Long,
    val dateString: String, // format: "yyyy-MM-dd" e.g., "2026-08-25"
    val completedAt: Long = System.currentTimeMillis(),
    val isDone: Boolean = true
)
