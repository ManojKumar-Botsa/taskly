package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.TimetableTask
import kotlinx.coroutines.flow.Flow

@Dao
interface TimetableTaskDao {
    @Query("SELECT * FROM timetable_tasks ORDER BY hour ASC, minute ASC, id ASC")
    fun getAllTasks(): Flow<List<TimetableTask>>

    @Query("SELECT * FROM timetable_tasks WHERE isEnabled = 1 ORDER BY hour ASC, minute ASC")
    suspend fun getEnabledTasks(): List<TimetableTask>

    @Query("SELECT * FROM timetable_tasks WHERE id = :id")
    suspend fun getTaskById(id: Long): TimetableTask?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TimetableTask): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TimetableTask>): List<Long>

    @Update
    suspend fun updateTask(task: TimetableTask)

    @Delete
    suspend fun deleteTask(task: TimetableTask)

    @Query("DELETE FROM timetable_tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)

    @Query("UPDATE timetable_tasks SET isEnabled = :isEnabled WHERE id = :id")
    suspend fun updateTaskEnabled(id: Long, isEnabled: Boolean)

    @Query("DELETE FROM timetable_tasks")
    suspend fun deleteAllTasks()
}
