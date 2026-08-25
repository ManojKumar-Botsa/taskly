package com.example.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.MainActivity
import com.example.data.local.AppDatabase
import com.example.data.model.TimetableTask
import com.example.receiver.DailyAlarmReceiver
import java.util.Calendar

class DailyReminderManager(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily notifications for scheduled timetable tasks"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
            }
            notificationManager?.createNotificationChannel(channel)
        }
    }

    /**
     * Schedules a daily recurring reminder for a timetable task.
     */
    fun scheduleTaskReminder(task: TimetableTask) {
        if (!task.isEnabled || alarmManager == null) {
            cancelTaskReminder(task.id)
            return
        }

        val triggerTime = calculateNextTriggerTime(task.hour, task.minute)
        val intent = Intent(context, DailyAlarmReceiver::class.java).apply {
            action = DailyAlarmReceiver.ACTION_DAILY_TASK_REMINDER
            putExtra(DailyAlarmReceiver.EXTRA_TASK_ID, task.id)
            putExtra(DailyAlarmReceiver.EXTRA_TASK_TITLE, task.title)
            putExtra(DailyAlarmReceiver.EXTRA_TASK_DESCRIPTION, task.description)
            putExtra(DailyAlarmReceiver.EXTRA_TASK_TIME, task.formattedTime())
            putExtra(DailyAlarmReceiver.EXTRA_TASK_CATEGORY, task.category)
            putExtra(DailyAlarmReceiver.EXTRA_TASK_COLOR, task.colorHex)
            putExtra(DailyAlarmReceiver.EXTRA_TASK_HOUR, task.hour)
            putExtra(DailyAlarmReceiver.EXTRA_TASK_MINUTE, task.minute)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            task.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    val showIntent = Intent(context, MainActivity::class.java)
                    val showPendingIntent = PendingIntent.getActivity(
                        context,
                        task.id.toInt() + 100000,
                        showIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    alarmManager.setAlarmClock(
                        AlarmManager.AlarmClockInfo(triggerTime, showPendingIntent),
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
            Log.d("DailyReminderManager", "Scheduled daily alarm for '${task.title}' at $triggerTime")
        } catch (e: Exception) {
            Log.e("DailyReminderManager", "Error scheduling alarm for task ${task.id}", e)
            try {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } catch (fallbackEx: Exception) {
                Log.e("DailyReminderManager", "Fallback alarm failed", fallbackEx)
            }
        }
    }

    /**
     * Cancels an existing reminder for a task.
     */
    fun cancelTaskReminder(taskId: Long) {
        val intent = Intent(context, DailyAlarmReceiver::class.java).apply {
            action = DailyAlarmReceiver.ACTION_DAILY_TASK_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null && alarmManager != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    /**
     * Triggers a test reminder for immediate preview (in 3 seconds).
     */
    fun triggerTestReminder(task: TimetableTask) {
        if (alarmManager == null) return
        val testTrigger = System.currentTimeMillis() + 3000

        val intent = Intent(context, DailyAlarmReceiver::class.java).apply {
            action = DailyAlarmReceiver.ACTION_DAILY_TASK_REMINDER
            putExtra(DailyAlarmReceiver.EXTRA_TASK_ID, task.id)
            putExtra(DailyAlarmReceiver.EXTRA_TASK_TITLE, "🔔 Test: ${task.title}")
            putExtra(DailyAlarmReceiver.EXTRA_TASK_DESCRIPTION, if (task.description.isNotBlank()) task.description else "This is a preview reminder for ${task.formattedTime()}!")
            putExtra(DailyAlarmReceiver.EXTRA_TASK_TIME, task.formattedTime())
            putExtra(DailyAlarmReceiver.EXTRA_TASK_CATEGORY, task.category)
            putExtra(DailyAlarmReceiver.EXTRA_TASK_COLOR, task.colorHex)
            putExtra(DailyAlarmReceiver.EXTRA_TASK_HOUR, task.hour)
            putExtra(DailyAlarmReceiver.EXTRA_TASK_MINUTE, task.minute)
            putExtra(DailyAlarmReceiver.EXTRA_IS_TEST, true)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            (task.id + 9999).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    testTrigger,
                    pendingIntent
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    testTrigger,
                    pendingIntent
                )
            }
        } catch (e: Exception) {
            Log.e("DailyReminderManager", "Failed to trigger test reminder", e)
        }
    }

    /**
     * Reschedules all enabled reminders (called on reboot or app start).
     */
    suspend fun rescheduleAllEnabledTasks() {
        try {
            val db = AppDatabase.getDatabase(context)
            val enabledTasks = db.timetableTaskDao().getEnabledTasks()
            for (task in enabledTasks) {
                scheduleTaskReminder(task)
            }
            Log.d("DailyReminderManager", "Rescheduled ${enabledTasks.size} daily tasks")
        } catch (e: Exception) {
            Log.e("DailyReminderManager", "Failed to reschedule tasks", e)
        }
    }

    companion object {
        const val CHANNEL_ID = "timetable_routine_channel"
        const val CHANNEL_NAME = "Daily Timetable Reminders"

        fun calculateNextTriggerTime(hour: Int, minute: Int): Long {
            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            // If the time has already passed today, schedule for tomorrow
            if (target.timeInMillis <= now.timeInMillis) {
                target.add(Calendar.DAY_OF_YEAR, 1)
            }
            return target.timeInMillis
        }
    }
}
