package com.example.data.repository

import com.example.data.local.HabitDao
import com.example.data.local.TaskCompletionDao
import com.example.data.local.TimetableTaskDao
import com.example.data.model.Habit
import com.example.data.model.HabitDailyCompletion
import com.example.data.model.TaskDailyCompletion
import com.example.data.model.TimetableTask
import kotlinx.coroutines.flow.Flow

class TimetableRepository(
    private val taskDao: TimetableTaskDao,
    private val completionDao: TaskCompletionDao,
    private val habitDao: HabitDao
) {
    val allTasks: Flow<List<TimetableTask>> = taskDao.getAllTasks()
    val allCompletions: Flow<List<TaskDailyCompletion>> = completionDao.getAllCompletions()
    val totalActiveDays: Flow<Int> = completionDao.getTotalActiveDays()

    // Habit Flows
    val allHabits: Flow<List<Habit>> = habitDao.getAllHabits()
    val allHabitCompletions: Flow<List<HabitDailyCompletion>> = habitDao.getAllCompletions()

    suspend fun checkAndSeedDefaultHabits() {
        if (habitDao.getHabitsCount() == 0) {
            val starterHabits = listOf(
                Habit(
                    title = "Morning Hydration (2L)",
                    description = "Drink a full glass upon waking, reach 2L daily",
                    category = "Health",
                    iconName = "water",
                    targetDaysPerWeek = 7
                ),
                Habit(
                    title = "30-Min Deep Reading",
                    description = "Read physical book or technical documentation",
                    category = "Learning",
                    iconName = "book",
                    targetDaysPerWeek = 7
                ),
                Habit(
                    title = "Daily Workout or 10k Steps",
                    description = "Cardio, gym session, or brisk outdoor walk",
                    category = "Fitness",
                    iconName = "fitness",
                    targetDaysPerWeek = 5
                ),
                Habit(
                    title = "Mindful Meditation & Reset",
                    description = "10 minutes intentional stillness and breathing",
                    category = "Mind",
                    iconName = "meditate",
                    targetDaysPerWeek = 7
                )
            )
            habitDao.insertHabits(starterHabits)
        }
    }

    suspend fun insertHabit(habit: Habit): Long {
        return habitDao.insertHabit(habit)
    }

    suspend fun updateHabit(habit: Habit) {
        habitDao.updateHabit(habit)
    }

    suspend fun deleteHabit(habit: Habit) {
        habitDao.deleteCompletionsForHabit(habit.id)
        habitDao.deleteHabit(habit)
    }

    suspend fun toggleHabitCompletion(habitId: Long, dateString: String) {
        val existing = habitDao.getCompletion(habitId, dateString)
        if (existing != null) {
            habitDao.deleteCompletion(habitId, dateString)
        } else {
            habitDao.insertCompletion(
                HabitDailyCompletion(
                    habitId = habitId,
                    dateString = dateString,
                    isDone = true
                )
            )
        }
    }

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

    suspend fun clearCompletionsForDate(dateString: String) {
        completionDao.deleteCompletionsForDate(dateString)
    }

    suspend fun clearAll() {
        taskDao.deleteAllTasks()
    }
}
