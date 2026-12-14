package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.TaskDailyCompletion
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskCompletionDao {
    @Query("SELECT * FROM task_completions WHERE dateString = :dateString")
    fun getCompletionsForDate(dateString: String): Flow<List<TaskDailyCompletion>>

    @Query("SELECT * FROM task_completions WHERE taskId = :taskId AND dateString = :dateString LIMIT 1")
    suspend fun getCompletion(taskId: Long, dateString: String): TaskDailyCompletion?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: TaskDailyCompletion): Long

    @Query("DELETE FROM task_completions WHERE taskId = :taskId AND dateString = :dateString")
    suspend fun deleteCompletion(taskId: Long, dateString: String)

    @Query("SELECT * FROM task_completions ORDER BY completedAt DESC")
    fun getAllCompletions(): Flow<List<TaskDailyCompletion>>

    @Query("DELETE FROM task_completions WHERE taskId = :taskId")
    suspend fun deleteAllForTask(taskId: Long)

    @Query("DELETE FROM task_completions WHERE dateString = :dateString")
    suspend fun deleteCompletionsForDate(dateString: String)

    @Query("SELECT COUNT(DISTINCT dateString) FROM task_completions WHERE isDone = 1")
    fun getTotalActiveDays(): Flow<Int>
}
