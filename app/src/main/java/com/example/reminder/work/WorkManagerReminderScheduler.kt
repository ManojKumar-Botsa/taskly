package com.example.reminder.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.data.local.AppDatabase
import com.example.data.model.TimetableTask
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import java.util.concurrent.TimeUnit

class WorkManagerReminderScheduler(private val context: Context) {

    private val workManager by lazy { WorkManager.getInstance(context) }
    private val notificationManager by lazy {
        context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
    }

    init {
        createNotificationChannel()
    }

    /**
     * Initializes high priority notification channel for upcoming timetable tasks.
     */
    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Timetable routine and task reminder notifications via WorkManager"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
            }
            notificationManager?.createNotificationChannel(channel)
        }
    }

    /**
     * Calculates delay in milliseconds until the upcoming task trigger time.
     * Takes into account lead minutes (e.g. 5m, 10m before).
     * If the target time for today has already elapsed, schedules for tomorrow.
     */
    fun calculateInitialDelay(hour: Int, minute: Int, leadMinutes: Int = 0): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Subtract lead reminder time
        target.add(Calendar.MINUTE, -leadMinutes)

        // If target time for today has passed, roll forward to tomorrow
        if (target.timeInMillis <= now.timeInMillis) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }

        val delay = target.timeInMillis - now.timeInMillis
        return delay.coerceAtLeast(0L)
    }

    /**
     * Schedules a unique WorkManager OneTimeWorkRequest for a task reminder.
     */
    fun scheduleTaskReminder(task: TimetableTask) {
        if (!task.isEnabled) {
            cancelTaskReminder(task.id)
            return
        }

        val delayMillis = calculateInitialDelay(
            hour = task.hour,
            minute = task.minute,
            leadMinutes = task.reminderLeadMinutes
        )

        val inputData: Data = workDataOf(
            KEY_TASK_ID to task.id,
            KEY_LEAD_MINUTES to task.reminderLeadMinutes,
            KEY_IS_PREVIEW to false,
            KEY_IS_SNOOZE to false
        )

        val workRequest = OneTimeWorkRequestBuilder<TaskReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .addTag(TAG_TASK_REMINDER)
            .addTag(taskTag(task.id))
            .build()

        workManager.enqueueUniqueWork(
            uniqueWorkName(task.id),
            ExistingWorkPolicy.REPLACE,
            workRequest
        )

        val delayMinutes = delayMillis / (60 * 1000)
        val delayHours = delayMinutes / 60
        val remainingMins = delayMinutes % 60
        val delayDisplay = if (delayHours > 0) "${delayHours}h ${remainingMins}m" else "${remainingMins}m"

        Log.d(
            TAG,
            "Enqueued WorkManager reminder for '${task.title}' (id=${task.id}) in $delayDisplay (lead=${task.reminderLeadMinutes}m)"
        )
    }

    /**
     * Cancels scheduled reminder work for a specific task.
     */
    fun cancelTaskReminder(taskId: Long) {
        workManager.cancelUniqueWork(uniqueWorkName(taskId))
        workManager.cancelUniqueWork(snoozeWorkName(taskId))
        Log.d(TAG, "Cancelled WorkManager reminder for task id=$taskId")
    }

    /**
     * Schedules a snooze reminder using WorkManager (default 10 minutes).
     */
    fun snoozeTask(taskId: Long, snoozeMinutes: Int = 10) {
        val inputData = workDataOf(
            KEY_TASK_ID to taskId,
            KEY_IS_SNOOZE to true,
            KEY_IS_PREVIEW to false
        )

        val workRequest = OneTimeWorkRequestBuilder<TaskReminderWorker>()
            .setInitialDelay(snoozeMinutes.toLong(), TimeUnit.MINUTES)
            .setInputData(inputData)
            .addTag(TAG_TASK_REMINDER)
            .addTag(TAG_SNOOZE)
            .addTag(taskTag(taskId))
            .build()

        workManager.enqueueUniqueWork(
            snoozeWorkName(taskId),
            ExistingWorkPolicy.REPLACE,
            workRequest
        )

        Log.d(TAG, "Snoozed task id=$taskId for $snoozeMinutes minutes via WorkManager")
    }

    /**
     * Triggers an immediate or short delay preview reminder via WorkManager.
     */
    fun triggerPreviewReminder(task: TimetableTask, delaySeconds: Long = 2) {
        val inputData = workDataOf(
            KEY_TASK_ID to task.id,
            KEY_LEAD_MINUTES to task.reminderLeadMinutes,
            KEY_IS_PREVIEW to true,
            KEY_IS_SNOOZE to false
        )

        val workRequest = OneTimeWorkRequestBuilder<TaskReminderWorker>()
            .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
            .setInputData(inputData)
            .addTag(TAG_PREVIEW)
            .build()

        workManager.enqueue(workRequest)
        Log.d(TAG, "Enqueued WorkManager preview reminder for '${task.title}' with ${delaySeconds}s delay")
    }

    /**
     * Reschedules all enabled tasks from Room database into WorkManager.
     */
    suspend fun rescheduleAllEnabledTasks() {
        try {
            val db = AppDatabase.getDatabase(context)
            val enabledTasks = db.timetableTaskDao().getEnabledTasks()
            for (task in enabledTasks) {
                scheduleTaskReminder(task)
            }
            Log.d(TAG, "Rescheduled ${enabledTasks.size} timetable tasks in WorkManager")
        } catch (e: Exception) {
            Log.e(TAG, "Error rescheduling enabled tasks in WorkManager", e)
        }
    }

    /**
     * Enqueues periodic daily synchronization to maintain scheduled tasks.
     */
    fun scheduleDailyMaintenance() {
        val periodicRequest = PeriodicWorkRequestBuilder<RescheduleAllRemindersWorker>(
            1, TimeUnit.DAYS
        )
            .addTag(TAG_MAINTENANCE)
            .build()

        workManager.enqueueUniquePeriodicWork(
            WORK_DAILY_MAINTENANCE,
            ExistingPeriodicWorkPolicy.KEEP,
            periodicRequest
        )
    }

    /**
     * Observable Flow of scheduled WorkManager tasks for UI diagnostics / status displays.
     */
    fun getWorkInfosByTagFlow(): Flow<List<WorkInfo>> {
        return workManager.getWorkInfosByTagFlow(TAG_TASK_REMINDER)
    }

    companion object {
        const val TAG = "WorkReminderScheduler"
        const val CHANNEL_ID = "timetable_routine_channel"
        const val CHANNEL_NAME = "Taskly Reminders"

        const val KEY_TASK_ID = "key_task_id"
        const val KEY_LEAD_MINUTES = "key_lead_minutes"
        const val KEY_IS_PREVIEW = "key_is_preview"
        const val KEY_IS_SNOOZE = "key_is_snooze"

        const val TAG_TASK_REMINDER = "tag_task_reminder"
        const val TAG_SNOOZE = "tag_snooze"
        const val TAG_PREVIEW = "tag_preview"
        const val TAG_MAINTENANCE = "tag_maintenance"

        const val WORK_DAILY_MAINTENANCE = "work_daily_timetable_maintenance"

        fun uniqueWorkName(taskId: Long): String = "work_task_reminder_$taskId"
        fun snoozeWorkName(taskId: Long): String = "work_task_snooze_$taskId"
        fun taskTag(taskId: Long): String = "task_id_$taskId"
    }
}
