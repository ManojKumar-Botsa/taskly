package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Habit
import com.example.data.model.HabitDailyCompletion
import com.example.data.model.TimetableTask
import com.example.data.repository.TimetableRepository
import com.example.reminder.DailyReminderManager
import com.example.ui.components.DayMatrixInfo
import com.example.ui.theme.AppThemeMode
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

enum class ActiveTab {
    TIMETABLE,
    HABITS,
    STATS
}

enum class TimetableFilter {
    ALL,
    PENDING,
    COMPLETED,
    MORNING,   // 05:00 - 11:59
    AFTERNOON, // 12:00 - 16:59
    EVENING    // 17:00 - 04:59
}

data class TimetableUiState(
    val activeTab: ActiveTab = ActiveTab.TIMETABLE,
    val tasks: List<TimetableTask> = emptyList(),
    val filteredTasks: List<TimetableTask> = emptyList(),
    val todayCompletions: Set<Long> = emptySet(),
    val habits: List<Habit> = emptyList(),
    val habitCompletions: Map<Long, Set<String>> = emptyMap(),
    val todayHabitsDoneCount: Int = 0,
    val totalHabitsCount: Int = 0,
    val habitStreaks: Map<Long, Int> = emptyMap(),
    val rolling7Days: List<DayMatrixInfo> = emptyList(),
    val isAddHabitDialogOpen: Boolean = false,
    val habitToEdit: Habit? = null,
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
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val isAddEditSheetOpen: Boolean = false,
    val taskToEdit: TimetableTask? = null,
    val isPresetsDialogOpen: Boolean = false,
    val isStatsDialogOpen: Boolean = false,
    val scheduledRemindersCount: Int = 0,
    val message: String? = null
)

class TimetableViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("dayflow_prefs", Context.MODE_PRIVATE)
    private val repository: TimetableRepository
    private val reminderManager: DailyReminderManager

    private val _currentCalendar = MutableStateFlow(Calendar.getInstance())
    private val _activeFilter = MutableStateFlow(TimetableFilter.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _is24HourFormat = MutableStateFlow(false)
    private val _themeMode = MutableStateFlow(
        try {
            AppThemeMode.valueOf(prefs.getString("theme_mode", AppThemeMode.SYSTEM.name) ?: AppThemeMode.SYSTEM.name)
        } catch (e: Exception) {
            AppThemeMode.SYSTEM
        }
    )
    private val _activeTab = MutableStateFlow(ActiveTab.TIMETABLE)
    private val _isAddEditSheetOpen = MutableStateFlow(false)
    private val _taskToEdit = MutableStateFlow<TimetableTask?>(null)
    private val _isPresetsDialogOpen = MutableStateFlow(false)
    private val _isStatsDialogOpen = MutableStateFlow(false)
    private val _isAddHabitDialogOpen = MutableStateFlow(false)
    private val _habitToEdit = MutableStateFlow<Habit?>(null)
    private val _userMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TimetableUiState>

    init {
        val db = AppDatabase.getDatabase(application)
        repository = TimetableRepository(db.timetableTaskDao(), db.taskCompletionDao(), db.habitDao())
        reminderManager = DailyReminderManager(application)

        val todayDateString = getTodayDateString()

        // Combine repository flows with UI state
        val tasksFlow = repository.allTasks
        val completionsFlow = repository.getCompletionsForToday(todayDateString)
        val activeDaysFlow = repository.totalActiveDays
        val habitsFlow = repository.allHabits
        val habitCompletionsFlow = repository.allHabitCompletions

        uiState = combine(
            tasksFlow,
            completionsFlow,
            activeDaysFlow,
            _currentCalendar,
            _activeFilter,
            _searchQuery,
            _is24HourFormat,
            _themeMode,
            _isAddEditSheetOpen,
            _taskToEdit,
            _isPresetsDialogOpen,
            _isStatsDialogOpen,
            _userMessage,
            habitsFlow,
            habitCompletionsFlow,
            _activeTab,
            _isAddHabitDialogOpen,
            _habitToEdit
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
            val theme = args[7] as? AppThemeMode ?: AppThemeMode.SYSTEM
            val isAddOpen = args[8] as? Boolean ?: false
            val editTask = args[9] as? TimetableTask
            val isPresetsOpen = args[10] as? Boolean ?: false
            val isStatsOpen = args[11] as? Boolean ?: false
            val msg = args[12] as? String
            @Suppress("UNCHECKED_CAST")
            val habitsList = (args[13] as? List<Habit>) ?: emptyList()
            @Suppress("UNCHECKED_CAST")
            val habitCompletionsList = (args[14] as? List<HabitDailyCompletion>) ?: emptyList()
            val currentTab = args[15] as? ActiveTab ?: ActiveTab.TIMETABLE
            val isAddHabitOpen = args[16] as? Boolean ?: false
            val editHabit = args[17] as? Habit

            val completedTaskIds = completions.filter { it.isDone }.map { it.taskId }.toSet()
            val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
            val currentMinute = calendar.get(Calendar.MINUTE)
            val currentTotalMinutes = currentHour * 60 + currentMinute

            // Calculate rolling 7 days
            val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val sdfDay = SimpleDateFormat("EEE", Locale.getDefault())
            val rollingDays = (6 downTo 0).map { offset ->
                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
                DayMatrixInfo(
                    dateString = sdfDate.format(cal.time),
                    shortLabel = sdfDay.format(cal.time).take(1).uppercase(),
                    dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
                    isToday = offset == 0
                )
            }

            // Map habit completions: habitId -> Set of dateStrings
            val habitCompletionsMap = mutableMapOf<Long, MutableSet<String>>()
            for (hc in habitCompletionsList) {
                if (hc.isDone) {
                    habitCompletionsMap.getOrPut(hc.habitId) { mutableSetOf() }.add(hc.dateString)
                }
            }

            // Calculate habit streaks
            val habitStreaksMap = mutableMapOf<Long, Int>()
            for (h in habitsList) {
                val dates = habitCompletionsMap[h.id] ?: emptySet()
                habitStreaksMap[h.id] = calculateStreak(dates, todayDateString)
            }
            val todayHabitsDone = habitsList.count { (habitCompletionsMap[it.id] ?: emptySet()).contains(todayDateString) }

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
                activeTab = currentTab,
                tasks = tasks,
                filteredTasks = filtered,
                todayCompletions = completedTaskIds,
                habits = habitsList,
                habitCompletions = habitCompletionsMap,
                todayHabitsDoneCount = todayHabitsDone,
                totalHabitsCount = habitsList.size,
                habitStreaks = habitStreaksMap,
                rolling7Days = rollingDays,
                isAddHabitDialogOpen = isAddHabitOpen,
                habitToEdit = editHabit,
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
                themeMode = theme,
                isAddEditSheetOpen = isAddOpen,
                taskToEdit = editTask,
                isPresetsDialogOpen = isPresetsOpen,
                isStatsDialogOpen = isStatsOpen,
                scheduledRemindersCount = tasks.count { it.isEnabled },
                message = msg
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TimetableUiState(
                todayDateString = todayDateString,
                todayFormattedDate = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date()),
                themeMode = _themeMode.value
            )
        )

        // Reschedule reminders on app startup & populate default routine if empty
        viewModelScope.launch {
            reminderManager.rescheduleAllEnabledTasks()
            checkAndPopulateDefaultIfEmpty()
            repository.checkAndSeedDefaultHabits()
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
        isEnabled: Boolean,
        reminderLeadMinutes: Int = 0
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
                isEnabled = isEnabled,
                reminderLeadMinutes = reminderLeadMinutes
            )

            if (id == 0L) {
                val newId = repository.insertTask(task)
                val savedTask = task.copy(id = newId)
                if (savedTask.isEnabled) {
                    reminderManager.scheduleTaskReminder(savedTask)
                }
                val leadMsg = if (reminderLeadMinutes > 0) " (${savedTask.reminderLeadText()})" else ""
                _userMessage.value = "WorkManager reminder scheduled for '${savedTask.title}' at ${savedTask.formattedTime()}$leadMsg"
            } else {
                repository.updateTask(task)
                if (task.isEnabled) {
                    reminderManager.scheduleTaskReminder(task)
                } else {
                    reminderManager.cancelTaskReminder(task.id)
                }
                val leadMsg = if (reminderLeadMinutes > 0) " (${task.reminderLeadText()})" else ""
                _userMessage.value = "Updated WorkManager reminder for '${task.title}' (${task.formattedTime()})$leadMsg"
            }

            closeAddEditSheet()
        }
    }

    fun rescheduleAllWorkReminders() {
        viewModelScope.launch {
            reminderManager.rescheduleAllEnabledTasks()
            _userMessage.value = "⚡ Refreshed all timetable reminders via WorkManager"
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

    fun resetAllTodayCompletions() {
        viewModelScope.launch {
            repository.clearCompletionsForDate(getTodayDateString())
            _userMessage.value = "Reset today's routine progress"
        }
    }

    fun testReminder(task: TimetableTask) {
        reminderManager.triggerTestReminder(task)
        _userMessage.value = "🔔 Test reminder enqueued in WorkManager (triggers in 2s)"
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

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString("theme_mode", mode.name).apply()
        _userMessage.value = when (mode) {
            AppThemeMode.SYSTEM -> "Theme: Follow System"
            AppThemeMode.LIGHT -> "Light Mode enabled"
            AppThemeMode.DARK -> "Dark Mode enabled"
        }
    }

    fun toggleThemeMode() {
        val nextMode = when (_themeMode.value) {
            AppThemeMode.LIGHT -> AppThemeMode.DARK
            AppThemeMode.DARK -> AppThemeMode.SYSTEM
            AppThemeMode.SYSTEM -> AppThemeMode.LIGHT
        }
        setThemeMode(nextMode)
    }

    fun clearMessage() {
        _userMessage.value = null
    }

    // --- Habit Tracker Methods ---

    fun setActiveTab(tab: ActiveTab) {
        _activeTab.value = tab
    }

    fun openAddHabitDialog() {
        _habitToEdit.value = null
        _isAddHabitDialogOpen.value = true
    }

    fun openEditHabitDialog(habit: Habit) {
        _habitToEdit.value = habit
        _isAddHabitDialogOpen.value = true
    }

    fun closeAddHabitDialog() {
        _isAddHabitDialogOpen.value = false
        _habitToEdit.value = null
    }

    fun toggleHabitCompletion(habitId: Long, dateString: String) {
        viewModelScope.launch {
            repository.toggleHabitCompletion(habitId, dateString)
        }
    }

    fun saveHabit(
        id: Long,
        title: String,
        description: String,
        category: String,
        iconName: String,
        targetDaysPerWeek: Int
    ) {
        viewModelScope.launch {
            if (id == 0L) {
                val newHabit = Habit(
                    title = title,
                    description = description,
                    category = category,
                    iconName = iconName,
                    targetDaysPerWeek = targetDaysPerWeek
                )
                repository.insertHabit(newHabit)
                _userMessage.value = "Habit created: $title"
            } else {
                val updatedHabit = Habit(
                    id = id,
                    title = title,
                    description = description,
                    category = category,
                    iconName = iconName,
                    targetDaysPerWeek = targetDaysPerWeek
                )
                repository.updateHabit(updatedHabit)
                _userMessage.value = "Habit updated: $title"
            }
            closeAddHabitDialog()
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
            _userMessage.value = "Habit deleted: ${habit.title}"
        }
    }

    private fun calculateStreak(completedDates: Set<String>, todayDateString: String): Int {
        var streak = 0
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()

        // Check if today is marked done
        if (completedDates.contains(todayDateString)) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        } else {
            // Check if yesterday was marked done
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val yesterday = sdf.format(cal.time)
            if (!completedDates.contains(yesterday)) {
                return 0
            }
        }

        while (true) {
            val dateStr = sdf.format(cal.time)
            if (completedDates.contains(dateStr)) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }
}
