package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.TimetableTask
import com.example.data.repository.TimetableRepository
import com.example.reminder.DailyReminderManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class TimetableFilter {
    ALL,
    PENDING,
    COMPLETED,
    MORNING,   // 05:00 - 11:59
    AFTERNOON, // 12:00 - 16:59
    EVENING    // 17:00 - 04:59
}

data class TimetableUiState(
    val tasks: List<TimetableTask> = emptyList(),
    val filteredTasks: List<TimetableTask> = emptyList(),
    val todayCompletions: Set<Long> = emptySet(),
    val currentHour: Int = 0,
    val currentMinute: Int = 0,
    val todayDateString: String = "",
    val todayFormattedDate: String = "",
    val activeFilter: TimetableFilter = TimetableFilter.ALL,
    val searchQuery: String = "",
    val currentActiveTask: TimetableTask? = null,
    val nextUpcomingTask: TimetableTask? = null,
    val minutesUntilNextTask: Int? = null,
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val completionPercentage: Float = 0f,
    val totalActiveDays: Int = 0,
    val is24HourFormat: Boolean = false,
    val isAddEditSheetOpen: Boolean = false,
    val taskToEdit: TimetableTask? = null,
    val isPresetsDialogOpen: Boolean = false,
    val isStatsDialogOpen: Boolean = false,
    val message: String? = null
)

class TimetableViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TimetableRepository
    private val reminderManager: DailyReminderManager

    private val _currentCalendar = MutableStateFlow(Calendar.getInstance())
    private val _activeFilter = MutableStateFlow(TimetableFilter.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _is24HourFormat = MutableStateFlow(false)
    private val _isAddEditSheetOpen = MutableStateFlow(false)
    private val _taskToEdit = MutableStateFlow<TimetableTask?>(null)
    private val _isPresetsDialogOpen = MutableStateFlow(false)
    private val _isStatsDialogOpen = MutableStateFlow(false)
    private val _userMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TimetableUiState>

    init {
        val db = AppDatabase.getDatabase(application)
        repository = TimetableRepository(db.timetableTaskDao(), db.taskCompletionDao())
        reminderManager = DailyReminderManager(application)

        val todayDateString = getTodayDateString()

        // Combine repository flows with UI state
        val tasksFlow = repository.allTasks
        val completionsFlow = repository.getCompletionsForToday(todayDateString)
        val activeDaysFlow = repository.totalActiveDays

        uiState = combine(
            tasksFlow,
            completionsFlow,
            activeDaysFlow,
            _currentCalendar,
            _activeFilter,
            _searchQuery,
            _is24HourFormat,
            _isAddEditSheetOpen,
            _taskToEdit,
            _isPresetsDialogOpen,
            _isStatsDialogOpen,
            _userMessage
        ) { args: Array<Any?> ->
            @Suppress("UNCHECKED_CAST")
            val tasks = args[0] as? List<TimetableTask> ?: emptyList()
            @Suppress("UNCHECKED_CAST")
            val completions = (args[1] as? List<com.example.data.model.TaskDailyCompletion>) ?: emptyList()
            val totalDays = args[2] as? Int ?: 0
            val calendar = args[3] as? Calendar ?: Calendar.getInstance()
            val filter = args[4] as? TimetableFilter ?: TimetableFilter.ALL
            val query = args[5] as? String ?: ""
            val is24Hr = args[6] as? Boolean ?: false
            val isAddOpen = args[7] as? Boolean ?: false
            val editTask = args[8] as? TimetableTask
            val isPresetsOpen = args[9] as? Boolean ?: false
            val isStatsOpen = args[10] as? Boolean ?: false
            val msg = args[11] as? String

            val completedTaskIds = completions.filter { it.isDone }.map { it.taskId }.toSet()
            val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
            val currentMinute = calendar.get(Calendar.MINUTE)
            val currentTotalMinutes = currentHour * 60 + currentMinute

            // Determine currently active task and next upcoming task
            var activeTask: TimetableTask? = null
            var nextTask: TimetableTask? = null
            var minMinutesToNext: Int? = null

            for (task in tasks) {
                val startMinutes = task.minutesFromMidnight
                val endMinutes = startMinutes + task.durationMinutes

                // Check if actively happening
                if (currentTotalMinutes in startMinutes until endMinutes) {
                    activeTask = task
                }

                // Check next upcoming task for today
                if (startMinutes > currentTotalMinutes) {
                    val diff = startMinutes - currentTotalMinutes
                    if (minMinutesToNext == null || diff < minMinutesToNext) {
                        minMinutesToNext = diff
                        nextTask = task
                    }
                }
            }

            // Filter tasks
            val filtered = tasks.filter { task ->
                val matchesQuery = query.isBlank() ||
                        task.title.contains(query, ignoreCase = true) ||
                        task.category.contains(query, ignoreCase = true) ||
                        task.description.contains(query, ignoreCase = true)

                val isDone = completedTaskIds.contains(task.id)

                val matchesFilter = when (filter) {
                    TimetableFilter.ALL -> true
                    TimetableFilter.PENDING -> !isDone
                    TimetableFilter.COMPLETED -> isDone
                    TimetableFilter.MORNING -> task.hour in 5..11
                    TimetableFilter.AFTERNOON -> task.hour in 12..16
                    TimetableFilter.EVENING -> task.hour in 17..23 || task.hour in 0..4
                }

                matchesQuery && matchesFilter
            }

            val completedCount = tasks.count { completedTaskIds.contains(it.id) }
            val totalCount = tasks.size
            val completionPct = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

            val dateFormat = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
            val formattedDate = dateFormat.format(calendar.time)

            TimetableUiState(
                tasks = tasks,
                filteredTasks = filtered,
                todayCompletions = completedTaskIds,
                currentHour = currentHour,
                currentMinute = currentMinute,
                todayDateString = todayDateString,
                todayFormattedDate = formattedDate,
                activeFilter = filter,
                searchQuery = query,
                currentActiveTask = activeTask,
                nextUpcomingTask = nextTask,
                minutesUntilNextTask = minMinutesToNext,
                completedCount = completedCount,
                totalCount = totalCount,
                completionPercentage = completionPct,
                totalActiveDays = totalDays,
                is24HourFormat = is24Hr,
                isAddEditSheetOpen = isAddOpen,
                taskToEdit = editTask,
                isPresetsDialogOpen = isPresetsOpen,
                isStatsDialogOpen = isStatsOpen,
                message = msg
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TimetableUiState(
                todayDateString = todayDateString,
                todayFormattedDate = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
            )
        )

        // Reschedule reminders on app startup & populate default routine if empty
        viewModelScope.launch {
            reminderManager.rescheduleAllEnabledTasks()
            checkAndPopulateDefaultIfEmpty()
        }

        // Live clock ticker every 15 seconds
        viewModelScope.launch {
            while (true) {
                delay(15000)
                _currentCalendar.value = Calendar.getInstance()
            }
        }
    }

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private suspend fun checkAndPopulateDefaultIfEmpty() {
        val initialTasks = repository.getEnabledTasks()
        if (initialTasks.isEmpty()) {
            val defaultRoutine = listOf(
                TimetableTask(
                    title = "Morning Wakeup & Hydration",
                    description = "Drink 500ml water and light stretches",
                    hour = 7,
                    minute = 0,
                    durationMinutes = 30,
                    category = "Health",
                    colorHex = 0xFF10B981,
                    iconName = "water",
                    isEnabled = true
                ),
                TimetableTask(
                    title = "Healthy Breakfast",
                    description = "Nutritious meal & vitamins",
                    hour = 8,
                    minute = 0,
                    durationMinutes = 45,
                    category = "Meal",
                    colorHex = 0xFFF59E0B,
                    iconName = "restaurant",
                    isEnabled = true
                ),
                TimetableTask(
                    title = "Deep Focus / Priority Task",
                    description = "Tackle the most important high-value task",
                    hour = 9,
                    minute = 0,
                    durationMinutes = 90,
                    category = "Work",
                    colorHex = 0xFF6366F1,
                    iconName = "computer",
                    isEnabled = true
                ),
                TimetableTask(
                    title = "Lunch & Walk",
                    description = "Recharge energy and step outside",
                    hour = 13,
                    minute = 0,
                    durationMinutes = 60,
                    category = "Meal",
                    colorHex = 0xFFF59E0B,
                    iconName = "restaurant",
                    isEnabled = true
                ),
                TimetableTask(
                    title = "Study / Skill Practice",
                    description = "Reading, coursework or coding practice",
                    hour = 15,
                    minute = 30,
                    durationMinutes = 60,
                    category = "Study",
                    colorHex = 0xFF8B5CF6,
                    iconName = "book",
                    isEnabled = true
                ),
                TimetableTask(
                    title = "Workout / Fitness Session",
                    description = "Gym, cardio, or outdoor run",
                    hour = 18,
                    minute = 0,
                    durationMinutes = 60,
                    category = "Fitness",
                    colorHex = 0xFF10B981,
                    iconName = "fitness",
                    isEnabled = true
                ),
                TimetableTask(
                    title = "Evening Wind-Down & Reading",
                    description = "Plan tomorrow and read 20 pages",
                    hour = 21,
                    minute = 30,
                    durationMinutes = 45,
                    category = "Routine",
                    colorHex = 0xFFEC4899,
                    iconName = "bed",
                    isEnabled = true
                )
            )
            for (task in defaultRoutine) {
                val id = repository.insertTask(task)
                val taskWithId = task.copy(id = id)
                reminderManager.scheduleTaskReminder(taskWithId)
            }
        }
    }

    fun saveTask(
        id: Long = 0,
        title: String,
        description: String,
        hour: Int,
        minute: Int,
        durationMinutes: Int,
        category: String,
        colorHex: Long,
        iconName: String,
        isEnabled: Boolean
    ) {
        if (title.isBlank()) {
            _userMessage.value = "Task title cannot be empty"
            return
        }

        viewModelScope.launch {
            val task = TimetableTask(
                id = id,
                title = title.trim(),
                description = description.trim(),
                hour = hour,
                minute = minute,
                durationMinutes = durationMinutes,
                category = category,
                colorHex = colorHex,
                iconName = iconName,
                isEnabled = isEnabled
            )

            if (id == 0L) {
                val newId = repository.insertTask(task)
                val savedTask = task.copy(id = newId)
                if (savedTask.isEnabled) {
                    reminderManager.scheduleTaskReminder(savedTask)
                }
                _userMessage.value = "Daily reminder set for '${savedTask.title}' at ${savedTask.formattedTime()}"
            } else {
                repository.updateTask(task)
                if (task.isEnabled) {
                    reminderManager.scheduleTaskReminder(task)
                } else {
                    reminderManager.cancelTaskReminder(task.id)
                }
                _userMessage.value = "Updated '${task.title}' (${task.formattedTime()})"
            }

            closeAddEditSheet()
        }
    }

    fun deleteTask(task: TimetableTask) {
        viewModelScope.launch {
            reminderManager.cancelTaskReminder(task.id)
            repository.deleteTask(task)
            _userMessage.value = "Removed '${task.title}' from timetable"
        }
    }

    fun toggleTaskEnabled(task: TimetableTask) {
        val updatedState = !task.isEnabled
        viewModelScope.launch {
            repository.toggleTaskEnabled(task.id, updatedState)
            val updatedTask = task.copy(isEnabled = updatedState)
            if (updatedState) {
                reminderManager.scheduleTaskReminder(updatedTask)
                _userMessage.value = "Daily reminder active for ${task.formattedTime()}"
            } else {
                reminderManager.cancelTaskReminder(task.id)
                _userMessage.value = "Reminder turned off for '${task.title}'"
            }
        }
    }

    fun toggleTaskCompletion(taskId: Long) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(taskId, getTodayDateString())
        }
    }

    fun testReminder(task: TimetableTask) {
        reminderManager.triggerTestReminder(task)
        _userMessage.value = "🔔 Test reminder will ring in 3 seconds!"
    }

    fun applyPresetRoutine(routineType: String) {
        viewModelScope.launch {
            val tasks = when (routineType) {
                "STUDENT" -> listOf(
                    TimetableTask(title = "Morning Prep & Quick Review", description = "Review daily notes", hour = 6, minute = 30, durationMinutes = 45, category = "Study", colorHex = 0xFF8B5CF6, iconName = "book"),
                    TimetableTask(title = "Class & Lectures (Session 1)", description = "Attend core classes", hour = 8, minute = 30, durationMinutes = 180, category = "Study", colorHex = 0xFF6366F1, iconName = "computer"),
                    TimetableTask(title = "Healthy Lunch & Relax", description = "Refuel and rest", hour = 12, minute = 30, durationMinutes = 60, category = "Meal", colorHex = 0xFFF59E0B, iconName = "restaurant"),
                    TimetableTask(title = "Afternoon Lab / Class (Session 2)", description = "Practical session", hour = 14, minute = 0, durationMinutes = 120, category = "Study", colorHex = 0xFF6366F1, iconName = "computer"),
                    TimetableTask(title = "Sports / Exercise", description = "Outdoor activity or gym", hour = 17, minute = 0, durationMinutes = 60, category = "Fitness", colorHex = 0xFF10B981, iconName = "fitness"),
                    TimetableTask(title = "Dinner", description = "Family dinner", hour = 19, minute = 0, durationMinutes = 45, category = "Meal", colorHex = 0xFFF59E0B, iconName = "restaurant"),
                    TimetableTask(title = "Self Study & Homework", description = "Assignments and revision", hour = 20, minute = 0, durationMinutes = 90, category = "Study", colorHex = 0xFF8B5CF6, iconName = "book"),
                    TimetableTask(title = "Sleep & Rest", description = "Rest for next productive day", hour = 22, minute = 30, durationMinutes = 60, category = "Rest", colorHex = 0xFFEC4899, iconName = "bed")
                )
                "WORK" -> listOf(
                    TimetableTask(title = "Wake up & Cardio", description = "Morning run / workout", hour = 6, minute = 30, durationMinutes = 45, category = "Fitness", colorHex = 0xFF10B981, iconName = "fitness"),
                    TimetableTask(title = "Breakfast & News", description = "Coffee and industry updates", hour = 7, minute = 45, durationMinutes = 45, category = "Meal", colorHex = 0xFFF59E0B, iconName = "coffee"),
                    TimetableTask(title = "Deep Focus Block 1", description = "High-priority strategic deliverables", hour = 9, minute = 0, durationMinutes = 120, category = "Work", colorHex = 0xFF6366F1, iconName = "computer"),
                    TimetableTask(title = "Lunch & Refresh", description = "Step away from screens", hour = 12, minute = 30, durationMinutes = 60, category = "Meal", colorHex = 0xFFF59E0B, iconName = "restaurant"),
                    TimetableTask(title = "Meetings & Collaboration", description = "Team sync and communication", hour = 14, minute = 0, durationMinutes = 90, category = "Work", colorHex = 0xFF3B82F6, iconName = "computer"),
                    TimetableTask(title = "Daily Review & Inbox Zero", description = "Organize tomorrow's priorities", hour = 17, minute = 0, durationMinutes = 45, category = "Routine", colorHex = 0xFF06B6D4, iconName = "checklist"),
                    TimetableTask(title = "Dinner & Family Time", description = "Relaxation time", hour = 19, minute = 0, durationMinutes = 90, category = "Personal", colorHex = 0xFFEC4899, iconName = "restaurant"),
                    TimetableTask(title = "Reading & Unplug", description = "No blue light before sleep", hour = 22, minute = 0, durationMinutes = 45, category = "Rest", colorHex = 0xFF8B5CF6, iconName = "book")
                )
                "WELLNESS" -> listOf(
                    TimetableTask(title = "Meditation & Hydration", description = "Mindfulness and 500ml water", hour = 6, minute = 0, durationMinutes = 30, category = "Health", colorHex = 0xFF10B981, iconName = "water"),
                    TimetableTask(title = "Yoga / Stretching", description = "Flexibility routine", hour = 6, minute = 45, durationMinutes = 45, category = "Fitness", colorHex = 0xFF10B981, iconName = "fitness"),
                    TimetableTask(title = "Green Smoothie & Breakfast", description = "Organic fuel", hour = 8, minute = 0, durationMinutes = 45, category = "Meal", colorHex = 0xFFF59E0B, iconName = "restaurant"),
                    TimetableTask(title = "Creative Passion Project", description = "Writing, art, or learning", hour = 10, minute = 0, durationMinutes = 90, category = "Personal", colorHex = 0xFFEC4899, iconName = "music"),
                    TimetableTask(title = "Wholesome Lunch", description = "Clean balanced nutrition", hour = 12, minute = 30, durationMinutes = 60, category = "Meal", colorHex = 0xFFF59E0B, iconName = "restaurant"),
                    TimetableTask(title = "Afternoon Nature Walk", description = "Get sunlight & 5k steps", hour = 16, minute = 30, durationMinutes = 45, category = "Health", colorHex = 0xFF10B981, iconName = "fitness"),
                    TimetableTask(title = "Gratitude Journal & Sleep", description = "Write 3 wins today", hour = 21, minute = 30, durationMinutes = 30, category = "Routine", colorHex = 0xFF8B5CF6, iconName = "bed")
                )
                else -> emptyList()
            }

            if (tasks.isNotEmpty()) {
                repository.clearAll()
                for (task in tasks) {
                    val id = repository.insertTask(task)
                    reminderManager.scheduleTaskReminder(task.copy(id = id))
                }
                _userMessage.value = "Imported ${tasks.size} tasks into your daily timetable!"
                closePresetsDialog()
            }
        }
    }

    fun openAddTaskSheet() {
        _taskToEdit.value = null
        _isAddEditSheetOpen.value = true
    }

    fun openEditTaskSheet(task: TimetableTask) {
        _taskToEdit.value = task
        _isAddEditSheetOpen.value = true
    }

    fun closeAddEditSheet() {
        _isAddEditSheetOpen.value = false
        _taskToEdit.value = null
    }

    fun openPresetsDialog() {
        _isPresetsDialogOpen.value = true
    }

    fun closePresetsDialog() {
        _isPresetsDialogOpen.value = false
    }

    fun openStatsDialog() {
        _isStatsDialogOpen.value = true
    }

    fun closeStatsDialog() {
        _isStatsDialogOpen.value = false
    }

    fun setFilter(filter: TimetableFilter) {
        _activeFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggle24HourFormat() {
        _is24HourFormat.value = !_is24HourFormat.value
    }

    fun clearMessage() {
        _userMessage.value = null
    }
}
