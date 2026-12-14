package com.example.reminder.work

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.RingtoneManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.data.local.AppDatabase
import com.example.receiver.DailyAlarmReceiver

class TaskReminderWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val taskId = inputData.getLong(WorkManagerReminderScheduler.KEY_TASK_ID, -1L)
        val leadMinutes = inputData.getInt(WorkManagerReminderScheduler.KEY_LEAD_MINUTES, 0)
        val isPreview = inputData.getBoolean(WorkManagerReminderScheduler.KEY_IS_PREVIEW, false)
        val isSnooze = inputData.getBoolean(WorkManagerReminderScheduler.KEY_IS_SNOOZE, false)

        Log.d(TAG, "TaskReminderWorker executing for taskId=$taskId (preview=$isPreview, snooze=$isSnooze, lead=${leadMinutes}m)")

        if (taskId == -1L) {
            Log.e(TAG, "Invalid taskId (-1), terminating work")
            return Result.failure()
        }

        val db = AppDatabase.getDatabase(context)
        val task = db.timetableTaskDao().getTaskById(taskId)

        if (task == null) {
            Log.w(TAG, "Task $taskId not found in database (may have been deleted)")
            return Result.success()
        }

        if (!task.isEnabled && !isPreview) {
            Log.d(TAG, "Task $taskId is disabled, skipping reminder")
            return Result.success()
        }

        // Display the notification
        showNotification(
            context = context,
            taskId = task.id,
            title = task.title,
            description = task.description,
            time = task.formattedTime(),
            category = task.category,
            leadMinutes = leadMinutes,
            isPreview = isPreview,
            isSnooze = isSnooze
        )

        // Automatically reschedule for next occurrence if recurring routine
        if (!isPreview && !isSnooze && task.repeatEveryDay) {
            val scheduler = WorkManagerReminderScheduler(context)
            scheduler.scheduleTaskReminder(task)
            Log.d(TAG, "Scheduled next daily recurrence for '${task.title}' via WorkManager")
        }

        return Result.success()
    }

    private fun showNotification(
        context: Context,
        taskId: Long,
        title: String,
        description: String,
        time: String,
        category: String,
        leadMinutes: Int,
        isPreview: Boolean,
        isSnooze: Boolean
    ) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        // 1. Open Application Intent
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("EXTRA_HIGHLIGHT_TASK_ID", taskId)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            taskId.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 2. Mark Done Action
        val markDoneIntent = Intent(context, DailyAlarmReceiver::class.java).apply {
            action = DailyAlarmReceiver.ACTION_TASK_MARK_DONE
            putExtra(DailyAlarmReceiver.EXTRA_TASK_ID, taskId)
        }
        val markDonePendingIntent = PendingIntent.getBroadcast(
            context,
            (taskId + 20000).toInt(),
            markDoneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 3. Snooze 10 Minutes Action
        val snoozeIntent = Intent(context, DailyAlarmReceiver::class.java).apply {
            action = DailyAlarmReceiver.ACTION_TASK_SNOOZE
            putExtra(DailyAlarmReceiver.EXTRA_TASK_ID, taskId)
            putExtra(DailyAlarmReceiver.EXTRA_TASK_TITLE, title)
            putExtra(DailyAlarmReceiver.EXTRA_TASK_DESCRIPTION, description)
            putExtra(DailyAlarmReceiver.EXTRA_TASK_TIME, time)
            putExtra(DailyAlarmReceiver.EXTRA_TASK_CATEGORY, category)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            (taskId + 30000).toInt(),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notificationTitle = when {
            isPreview -> "🔔 Preview Reminder: $title"
            isSnooze -> "⏰ (Snoozed) $title ($time)"
            leadMinutes > 0 -> "⏳ Upcoming in $leadMinutes min: $title"
            else -> "⏰ Routine: $title ($time)"
        }

        val notificationBody = buildString {
            if (leadMinutes > 0) {
                append("Starts at $time • $category")
            } else {
                append("$time • $category")
            }
            if (description.isNotBlank()) {
                append("\n$description")
            } else {
                append(" — Time to focus on your scheduled timetable routine!")
            }
        }

        val notification = NotificationCompat.Builder(context, WorkManagerReminderScheduler.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(notificationTitle)
            .setContentText(notificationBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notificationBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setSound(soundUri)
            .setVibrate(longArrayOf(0, 350, 200, 350))
            .setColor(Color.parseColor("#4F46E5"))
            .setContentIntent(contentPendingIntent)
            .addAction(android.R.drawable.checkbox_on_background, "✓ Mark Done", markDonePendingIntent)
            .addAction(android.R.drawable.ic_popup_sync, "⏳ Snooze 10m", snoozePendingIntent)
            .build()

        notificationManager.notify(taskId.toInt(), notification)
    }

    companion object {
        private const val TAG = "TaskReminderWorker"
    }
}
