package com.example.receiver

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.model.TaskDailyCompletion
import com.example.reminder.DailyReminderManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DailyAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        val taskTitle = intent.getStringExtra(EXTRA_TASK_TITLE) ?: "Scheduled Task"
        val taskDescription = intent.getStringExtra(EXTRA_TASK_DESCRIPTION) ?: ""
        val taskTime = intent.getStringExtra(EXTRA_TASK_TIME) ?: ""
        val taskCategory = intent.getStringExtra(EXTRA_TASK_CATEGORY) ?: "Routine"
        val isTest = intent.getBooleanExtra(EXTRA_IS_TEST, false)
        val hour = intent.getIntExtra(EXTRA_TASK_HOUR, -1)
        val minute = intent.getIntExtra(EXTRA_TASK_MINUTE, -1)

        Log.d("DailyAlarmReceiver", "Received action: $action for task: $taskTitle (id=$taskId)")

        when (action) {
            ACTION_DAILY_TASK_REMINDER -> {
                showTaskNotification(
                    context = context,
                    taskId = taskId,
                    title = taskTitle,
                    description = taskDescription,
                    time = taskTime,
                    category = taskCategory
                )

                // Reschedule for next day if not a one-shot test and valid hour/minute
                if (!isTest && taskId != -1L && hour != -1 && minute != -1) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val db = AppDatabase.getDatabase(context)
                        val task = db.timetableTaskDao().getTaskById(taskId)
                        if (task != null && task.isEnabled) {
                            val reminderManager = DailyReminderManager(context)
                            reminderManager.scheduleTaskReminder(task)
                        }
                    }
                }
            }

            ACTION_TASK_MARK_DONE -> {
                // Cancel notification
                val notificationManager =
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                notificationManager?.cancel(taskId.toInt())

                if (taskId != -1L) {
                    val dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    CoroutineScope(Dispatchers.IO).launch {
                        val db = AppDatabase.getDatabase(context)
                        val existing = db.taskCompletionDao().getCompletion(taskId, dateString)
                        if (existing == null) {
                            db.taskCompletionDao().insertCompletion(
                                TaskDailyCompletion(
                                    taskId = taskId,
                                    dateString = dateString,
                                    isDone = true
                                )
                            )
                        }
                    }
                }
            }

            ACTION_TASK_SNOOZE -> {
                // Cancel notification
                val notificationManager =
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                notificationManager?.cancel(taskId.toInt())

                // Schedule alarm in 10 minutes
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                val snoozeTime = System.currentTimeMillis() + 10 * 60 * 1000 // 10 minutes

                val snoozeIntent = Intent(context, DailyAlarmReceiver::class.java).apply {
                    this.action = ACTION_DAILY_TASK_REMINDER
                    putExtra(EXTRA_TASK_ID, taskId)
                    putExtra(EXTRA_TASK_TITLE, "⏰ (Snoozed) $taskTitle")
                    putExtra(EXTRA_TASK_DESCRIPTION, taskDescription)
                    putExtra(EXTRA_TASK_TIME, taskTime)
                    putExtra(EXTRA_TASK_CATEGORY, taskCategory)
                    putExtra(EXTRA_IS_TEST, true) // don't re-loop the base daily trigger
                }

                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    (taskId + 50000).toInt(),
                    snoozeIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager?.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        snoozeTime,
                        pendingIntent
                    )
                } else {
                    alarmManager?.set(
                        AlarmManager.RTC_WAKEUP,
                        snoozeTime,
                        pendingIntent
                    )
                }
            }
        }
    }

    private fun showTaskNotification(
        context: Context,
        taskId: Long,
        title: String,
        description: String,
        time: String,
        category: String
    ) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        // Open App Intent
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("EXTRA_HIGHLIGHT_TASK_ID", taskId)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            taskId.toInt(),
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Mark Done Action Intent
        val markDoneIntent = Intent(context, DailyAlarmReceiver::class.java).apply {
            action = ACTION_TASK_MARK_DONE
            putExtra(EXTRA_TASK_ID, taskId)
        }
        val markDonePendingIntent = PendingIntent.getBroadcast(
            context,
            (taskId + 20000).toInt(),
            markDoneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Snooze Action Intent
        val snoozeIntent = Intent(context, DailyAlarmReceiver::class.java).apply {
            action = ACTION_TASK_SNOOZE
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_TASK_TITLE, title)
            putExtra(EXTRA_TASK_DESCRIPTION, description)
            putExtra(EXTRA_TASK_TIME, time)
            putExtra(EXTRA_TASK_CATEGORY, category)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            (taskId + 30000).toInt(),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val bodyText = if (description.isNotBlank()) {
            "$time • $category\n$description"
        } else {
            "$time • $category — Time to start this task!"
        }

        val notification = NotificationCompat.Builder(context, DailyReminderManager.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("⏰ $title")
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setSound(soundUri)
            .setVibrate(longArrayOf(0, 300, 200, 300))
            .setColor(Color.parseColor("#4F46E5"))
            .setContentIntent(contentPendingIntent)
            .addAction(android.R.drawable.checkbox_on_background, "✓ Mark Done", markDonePendingIntent)
            .addAction(android.R.drawable.ic_popup_sync, "⏳ Snooze 10m", snoozePendingIntent)
            .build()

        notificationManager.notify(taskId.toInt(), notification)
    }

    companion object {
        const val ACTION_DAILY_TASK_REMINDER = "com.example.ACTION_DAILY_TASK_REMINDER"
        const val ACTION_TASK_MARK_DONE = "com.example.ACTION_TASK_MARK_DONE"
        const val ACTION_TASK_SNOOZE = "com.example.ACTION_TASK_SNOOZE"

        const val EXTRA_TASK_ID = "EXTRA_TASK_ID"
        const val EXTRA_TASK_TITLE = "EXTRA_TASK_TITLE"
        const val EXTRA_TASK_DESCRIPTION = "EXTRA_TASK_DESCRIPTION"
        const val EXTRA_TASK_TIME = "EXTRA_TASK_TIME"
        const val EXTRA_TASK_CATEGORY = "EXTRA_TASK_CATEGORY"
        const val EXTRA_TASK_COLOR = "EXTRA_TASK_COLOR"
        const val EXTRA_TASK_HOUR = "EXTRA_TASK_HOUR"
        const val EXTRA_TASK_MINUTE = "EXTRA_TASK_MINUTE"
        const val EXTRA_IS_TEST = "EXTRA_IS_TEST"
    }
}
