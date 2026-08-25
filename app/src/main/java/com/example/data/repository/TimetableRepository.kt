package com.example.data.repository

import com.example.data.local.TaskCompletionDao
import com.example.data.local.TimetableTaskDao
import com.example.data.model.TaskDailyCompletion
import com.example.data.model.TimetableTask
import kotlinx.coroutines.flow.Flow

class TimetableRepository(
    private val taskDao: TimetableTaskDao,
    private val completionDao: TaskCompletionDao
) {
    val allTasks: Flow<List<TimetableTask>> = taskDao.getAllTasks()
    val allCompletions: Flow<List<TaskDailyCompletion>> = completionDao.getAllCompletions()
    val totalActiveDays: Flow<Int> = completionDao.getTotalActiveDays()

    fun getCompletionsForToday(dateString: String): Flow<List<TaskDailyCompletion>> {
        return completionDao.getCompletionsForDate(dateString)
    }

    suspend fun getTaskById(id: Long): TimetableTask? {
        return taskDao.getTaskById(id)
    }

    suspend fun getEnabledTasks(): List<TimetableTask> {
        return taskDao.getEnabledTasks()
    }

    suspend fun insertTask(task: TimetableTask): Long {
        return taskDao.insertTask(task)
    }

    suspend fun updateTask(task: TimetableTask) {
        taskDao.updateTask(task)
    }

    suspend fun deleteTask(task: TimetableTask) {
        completionDao.deleteAllForTask(task.id)
        taskDao.deleteTask(task)
    }

    suspend fun deleteTaskById(id: Long) {
        completionDao.deleteAllForTask(id)
        taskDao.deleteTaskById(id)
    }

    suspend fun toggleTaskEnabled(id: Long, isEnabled: Boolean) {
        taskDao.updateTaskEnabled(id, isEnabled)
    }

    suspend fun toggleTaskCompletion(taskId: Long, dateString: String) {
        val existing = completionDao.getCompletion(taskId, dateString)
        if (existing != null) {
            completionDao.deleteCompletion(taskId, dateString)
        } else {
            completionDao.insertCompletion(
                TaskDailyCompletion(
                    taskId = taskId,
                    dateString = dateString,
                    isDone = true
                )
            )
        }
    }

    suspend fun setTaskCompletion(taskId: Long, dateString: String, isDone: Boolean) {
        if (isDone) {
            val existing = completionDao.getCompletion(taskId, dateString)
            if (existing == null) {
                completionDao.insertCompletion(
                    TaskDailyCompletion(
                        taskId = taskId,
                        dateString = dateString,
                        isDone = true
                    )
                )
            }
        } else {
            completionDao.deleteCompletion(taskId, dateString)
        }
    }

    suspend fun insertPresetRoutine(tasks: List<TimetableTask>) {
        taskDao.insertTasks(tasks)
    }

    suspend fun clearAll() {
        taskDao.deleteAllTasks()
    }
}
