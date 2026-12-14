package com.example.reminder.work

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.local.AppDatabase

class RescheduleAllRemindersWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            Log.d(TAG, "RescheduleAllRemindersWorker started, refreshing all active timetable tasks")
            val db = AppDatabase.getDatabase(context)
            val enabledTasks = db.timetableTaskDao().getEnabledTasks()
            val scheduler = WorkManagerReminderScheduler(context)

            for (task in enabledTasks) {
                scheduler.scheduleTaskReminder(task)
            }

            Log.d(TAG, "Successfully refreshed ${enabledTasks.size} tasks in WorkManager")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to reschedule timetable reminders", e)
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "RescheduleReminders"
    }
}
