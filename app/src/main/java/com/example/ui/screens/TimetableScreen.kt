package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AddEditTaskDialog
import com.example.ui.components.DailyStatsDialog
import com.example.ui.components.RoutinePresetsDialog
import com.example.ui.components.TimeTimelineHeader
import com.example.ui.components.TimetableItemCard
import com.example.ui.theme.BentoBackgroundLight
import com.example.ui.theme.BentoChipBackground
import com.example.ui.theme.BentoDeepPurple
import com.example.ui.theme.BentoHighlightLilac
import com.example.ui.theme.BentoPrimaryContainerLight
import com.example.ui.theme.BentoSurfaceVariantLight
import com.example.ui.viewmodel.TimetableFilter
import com.example.ui.viewmodel.TimetableViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(
    viewModel: TimetableViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Notification Permission Request for Android 13+
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
    }

    var showSearchBar by remember { mutableStateOf(false) }

    // Display Snackbars when user message occurs
    LaunchedEffect(uiState.message) {
        uiState.message?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BentoDeepPurple,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = BentoHighlightLilac,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Dayflow Bento",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = BentoDeepPurple
                            )
                            Text(
                                text = "Daily Timetable & Alarms",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showSearchBar = !showSearchBar },
                        modifier = Modifier.testTag("toggle_search_btn")
                    ) {
                        Icon(
                            imageVector = if (showSearchBar) Icons.Default.Clear else Icons.Default.Search,
                            contentDescription = "Search tasks",
                            tint = BentoDeepPurple
                        )
                    }

                    IconButton(
                        onClick = { viewModel.openPresetsDialog() },
                        modifier = Modifier.testTag("top_presets_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Templates",
                            tint = BentoDeepPurple
                        )
                    }

                    IconButton(
                        onClick = { viewModel.openStatsDialog() },
                        modifier = Modifier.testTag("top_stats_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Insights,
                            contentDescription = "Analytics",
                            tint = BentoDeepPurple
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BentoBackgroundLight
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.openAddTaskSheet() },
                icon = { Icon(Icons.Default.Add, contentDescription = null, tint = BentoHighlightLilac) },
                text = { Text("Add Task", fontWeight = FontWeight.Bold, color = BentoHighlightLilac) },
                containerColor = BentoDeepPurple,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("fab_add_task")
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + 80.dp
            ),
            modifier = Modifier
                .fillMaxSize()
                .background(BentoBackgroundLight)
        ) {
            // --- Notification Permission Banner (if needed) ---
            if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                item(key = "permission_banner") {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = BentoPrimaryContainerLight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = BentoDeepPurple
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Enable notifications for daily scheduled alarm alerts",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = BentoDeepPurple
                                )
                            }
                            Button(
                                onClick = {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoDeepPurple),
                                modifier = Modifier.testTag("enable_notifications_btn")
                            ) {
                                Text("Enable", fontSize = 12.sp, color = BentoHighlightLilac)
                            }
                        }
                    }
                }
            }

            // --- Search Bar (Collapsible) ---
            if (showSearchBar) {
                item(key = "search_bar_item") {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("Search timetable tasks, categories...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BentoDeepPurple) },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .testTag("search_input")
                    )
                }
            }

            // --- Header Bento Grid (Active Task Hero + Mini Stats Tiles) ---
            item(key = "header_timeline") {
                TimeTimelineHeader(
                    currentHour = uiState.currentHour,
                    currentMinute = uiState.currentMinute,
                    todayFormattedDate = uiState.todayFormattedDate,
                    completedCount = uiState.completedCount,
                    totalCount = uiState.totalCount,
                    completionPercentage = uiState.completionPercentage,
                    currentActiveTask = uiState.currentActiveTask,
                    nextUpcomingTask = uiState.nextUpcomingTask,
                    minutesUntilNextTask = uiState.minutesUntilNextTask,
                    is24Hour = uiState.is24HourFormat,
                    onToggle24Hour = { viewModel.toggle24HourFormat() },
                    onOpenPresets = { viewModel.openPresetsDialog() },
                    onOpenStats = { viewModel.openStatsDialog() }
                )
            }

            // --- Filter Chips Row (Bento Capsule Pills) ---
            item(key = "filter_chips_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val filters = listOf(
                        TimetableFilter.ALL to "All (${uiState.tasks.size})",
                        TimetableFilter.PENDING to "Pending (${uiState.tasks.size - uiState.completedCount})",
                        TimetableFilter.COMPLETED to "Done (${uiState.completedCount})",
                        TimetableFilter.MORNING to "Morning",
                        TimetableFilter.AFTERNOON to "Afternoon",
                        TimetableFilter.EVENING to "Evening"
                    )

                    items(filters.size) { index ->
                        val (filter, label) = filters[index]
                        val isSelected = uiState.activeFilter == filter
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setFilter(filter) },
                            label = { Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BentoDeepPurple,
                                selectedLabelColor = BentoHighlightLilac,
                                containerColor = BentoSurfaceVariantLight,
                                labelColor = BentoDeepPurple
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            // --- Section Title: 24h Timetable Schedule ---
            item(key = "schedule_section_title") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daily Schedule",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BentoDeepPurple
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BentoChipBackground
                    ) {
                        Text(
                            text = "${uiState.filteredTasks.size} tasks",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BentoDeepPurple,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // --- Empty State ---
            if (uiState.filteredTasks.isEmpty()) {
                item(key = "empty_state") {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = BentoSurfaceVariantLight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = BentoPrimaryContainerLight,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = BentoDeepPurple,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = if (uiState.searchQuery.isNotBlank()) "No matching tasks found"
                                else if (uiState.activeFilter != TimetableFilter.ALL) "No tasks in this category filter"
                                else "Your daily timetable is empty",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BentoDeepPurple,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = if (uiState.searchQuery.isNotBlank()) "Try a different search term"
                                else "Add tasks with specific times to create your daily recurring schedule and alarms.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { viewModel.openAddTaskSheet() },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BentoDeepPurple),
                                    modifier = Modifier.testTag("empty_add_task_btn")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = BentoHighlightLilac, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Task", color = BentoHighlightLilac)
                                }

                                OutlinedButton(
                                    onClick = { viewModel.openPresetsDialog() },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("empty_presets_btn")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BentoDeepPurple, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Templates", color = BentoDeepPurple)
                                }
                            }
                        }
                    }
                }
            } else {
                // --- Chronological Task List ---
                itemsIndexed(
                    items = uiState.filteredTasks,
                    key = { _, task -> task.id }
                ) { index, task ->
                    val isDone = uiState.todayCompletions.contains(task.id)
                    val isActive = uiState.currentActiveTask?.id == task.id
                    val isFirst = index == 0
                    val isLast = index == uiState.filteredTasks.size - 1

                    TimetableItemCard(
                        task = task,
                        isCompletedToday = isDone,
                        isCurrentlyActive = isActive,
                        is24Hour = uiState.is24HourFormat,
                        onToggleCompletion = { viewModel.toggleTaskCompletion(task.id) },
                        onToggleAlarm = { viewModel.toggleTaskEnabled(task) },
                        onEditClick = { viewModel.openEditTaskSheet(task) },
                        onDeleteClick = { viewModel.deleteTask(task) },
                        onTestAlarmClick = { viewModel.testReminder(task) },
                        isFirst = isFirst,
                        isLast = isLast
                    )
                }
            }
        }
    }

    // --- Dialogs ---
    if (uiState.isAddEditSheetOpen) {
        AddEditTaskDialog(
            taskToEdit = uiState.taskToEdit,
            onDismiss = { viewModel.closeAddEditSheet() },
            onSave = { id, title, description, hour, minute, duration, category, colorHex, iconName, isEnabled ->
                viewModel.saveTask(
                    id = id,
                    title = title,
                    description = description,
                    hour = hour,
                    minute = minute,
                    durationMinutes = duration,
                    category = category,
                    colorHex = colorHex,
                    iconName = iconName,
                    isEnabled = isEnabled
                )
            }
        )
    }

    if (uiState.isPresetsDialogOpen) {
        RoutinePresetsDialog(
            onDismiss = { viewModel.closePresetsDialog() },
            onApplyPreset = { presetType ->
                viewModel.applyPresetRoutine(presetType)
            }
        )
    }

    if (uiState.isStatsDialogOpen) {
        DailyStatsDialog(
            tasks = uiState.tasks,
            completedCount = uiState.completedCount,
            totalCount = uiState.totalCount,
            totalActiveDays = uiState.totalActiveDays,
            onDismiss = { viewModel.closeStatsDialog() }
        )
    }
}
