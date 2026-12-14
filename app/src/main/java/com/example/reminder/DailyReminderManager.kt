package com.example.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import com.example.data.model.TimetableTask
import com.example.reminder.work.WorkManagerReminderScheduler

/**
 * High-level manager coordinating timetable reminders via WorkManager.
 */
class DailyReminderManager(private val context: Context) {

    val workScheduler = WorkManagerReminderScheduler(context)
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

    init {
        createNotificationChannel()
        // Ensure background daily synchronization is active
        workScheduler.scheduleDailyMaintenance()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily notifications for scheduled timetable tasks via WorkManager"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
            }
            notificationManager?.createNotificationChannel(channel)
        }
    }

    /**
     * Schedules an upcoming or daily recurring reminder for a timetable task using WorkManager.
     */
    fun scheduleTaskReminder(task: TimetableTask) {
        if (!task.isEnabled) {
            cancelTaskReminder(task.id)
            return
        }
        workScheduler.scheduleTaskReminder(task)
        Log.d("DailyReminderManager", "Scheduled WorkManager reminder for '${task.title}' at ${task.formattedTime()} (lead=${task.reminderLeadMinutes}m)")
    }

    /**
     * Cancels an existing reminder for a task via WorkManager.
     */
    fun cancelTaskReminder(taskId: Long) {
        workScheduler.cancelTaskReminder(taskId)
    }

    /**
     * Triggers a test reminder preview via WorkManager (runs with short delay).
     */
    fun triggerTestReminder(task: TimetableTask) {
        workScheduler.triggerPreviewReminder(task, delaySeconds = 2)
    }

    /**
     * Reschedules all enabled reminders via WorkManager (called on reboot or app start).
     */
    suspend fun rescheduleAllEnabledTasks() {
        workScheduler.rescheduleAllEnabledTasks()
    }

    companion object {
        const val CHANNEL_ID = WorkManagerReminderScheduler.CHANNEL_ID
        const val CHANNEL_NAME = WorkManagerReminderScheduler.CHANNEL_NAME

        fun calculateNextTriggerTime(hour: Int, minute: Int, leadMinutes: Int = 0): Long {
            val now = java.util.Calendar.getInstance()
            val target = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, hour)
                set(java.util.Calendar.MINUTE, minute)
                set(java.util.Calendar.SECOND, 0)
                set(java.util.Calendar.MILLISECOND, 0)
                add(java.util.Calendar.MINUTE, -leadMinutes)
            }
            if (target.timeInMillis <= now.timeInMillis) {
                target.add(java.util.Calendar.DAY_OF_YEAR, 1)
            }
            return target.timeInMillis
        }
    }
}
