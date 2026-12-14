package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.TrackChanges
import com.example.ui.components.AddEditHabitDialog
import com.example.ui.components.AddEditTaskDialog
import com.example.ui.components.DailyStatsDialog
import com.example.ui.components.FloatingLiquidGlassDock
import com.example.ui.components.HabitTrackerSection
import com.example.ui.components.RoutinePresetsDialog
import com.example.ui.components.StatsSection
import com.example.ui.components.TimeTimelineHeader
import com.example.ui.components.TimetableItemCard
import com.example.ui.viewmodel.ActiveTab
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.BentoTheme
import com.example.ui.theme.NothingMonoBadge
import com.example.ui.theme.NothingMonoHeader
import com.example.ui.theme.NothingMonoHero
import com.example.ui.theme.NothingMonoTime
import com.example.ui.theme.NothingRed
import com.example.ui.viewmodel.TimetableFilter
import com.example.ui.viewmodel.TimetableViewModel
import kotlinx.coroutines.launch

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
    var showThemeMenu by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    // HorizontalPager state for swipeable pages (Timetable, Habits, Stats)
    val tabs = remember { listOf(ActiveTab.TIMETABLE, ActiveTab.HABITS, ActiveTab.STATS) }
    val initialPageIndex = tabs.indexOf(uiState.activeTab).coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = initialPageIndex, pageCount = { tabs.size })

    // Sync pagerState -> ViewModel activeTab when user swipes horizontally
    LaunchedEffect(pagerState.currentPage) {
        val targetTab = tabs[pagerState.currentPage]
        if (uiState.activeTab != targetTab) {
            viewModel.setActiveTab(targetTab)
        }
    }

    // Sync ViewModel activeTab -> pagerState when user clicks dock item or changes tab programmatically
    LaunchedEffect(uiState.activeTab) {
        val targetPageIndex = tabs.indexOf(uiState.activeTab).coerceAtLeast(0)
        if (pagerState.currentPage != targetPageIndex) {
            pagerState.animateScrollToPage(targetPageIndex)
        }
    }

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
                            shape = CircleShape,
                            color = NothingRed,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = when (uiState.activeTab) {
                                    ActiveTab.TIMETABLE -> "TASKLY"
                                    ActiveTab.HABITS -> "HABIT TRACKER"
                                    ActiveTab.STATS -> "PRODUCTIVITY STATS"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onBackground,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = when (uiState.activeTab) {
                                    ActiveTab.TIMETABLE -> "// SCHEDULE & ALARMS"
                                    ActiveTab.HABITS -> "// CONSISTENCY & STREAKS"
                                    ActiveTab.STATS -> "// PERFORMANCE & ARCHIVE"
                                },
                                style = com.example.ui.theme.NothingMonoBadge,
                                color = BentoTheme.colors.redAccent,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                },
                actions = {
                    // Search toggle
                    IconButton(
                        onClick = { showSearchBar = !showSearchBar },
                        modifier = Modifier.testTag("toggle_search_btn")
                    ) {
                        Icon(
                            imageVector = if (showSearchBar) Icons.Default.Clear else Icons.Default.Search,
                            contentDescription = "Search tasks",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Dark / Light Theme Toggle & Menu
                    Box {
                        IconButton(
                            onClick = { showThemeMenu = true },
                            modifier = Modifier.testTag("theme_mode_btn")
                        ) {
                            val themeIcon = when (uiState.themeMode) {
                                AppThemeMode.LIGHT -> Icons.Default.LightMode
                                AppThemeMode.DARK -> Icons.Default.DarkMode
                                AppThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                            }
                            Icon(
                                imageVector = themeIcon,
                                contentDescription = "Switch Theme Mode (${uiState.themeMode.name})",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        DropdownMenu(
                            expanded = showThemeMenu,
                            onDismissRequest = { showThemeMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Follow System", style = com.example.ui.theme.NothingMonoBadge) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.BrightnessAuto,
                                        contentDescription = null,
                                        tint = if (uiState.themeMode == AppThemeMode.SYSTEM) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                onClick = {
                                    showThemeMenu = false
                                    viewModel.setThemeMode(AppThemeMode.SYSTEM)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Light Mode", style = com.example.ui.theme.NothingMonoBadge) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.LightMode,
                                        contentDescription = null,
                                        tint = if (uiState.themeMode == AppThemeMode.LIGHT) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                onClick = {
                                    showThemeMenu = false
                                    viewModel.setThemeMode(AppThemeMode.LIGHT)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Dark Mode", style = com.example.ui.theme.NothingMonoBadge) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.DarkMode,
                                        contentDescription = null,
                                        tint = if (uiState.themeMode == AppThemeMode.DARK) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                onClick = {
                                    showThemeMenu = false
                                    viewModel.setThemeMode(AppThemeMode.DARK)
                                }
                            )
                        }
                    }

                    // Templates
                    IconButton(
                        onClick = { viewModel.openPresetsDialog() },
                        modifier = Modifier.testTag("top_presets_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Templates",
                            tint = NothingRed
                        )
                    }

                    // Analytics
                    IconButton(
                        onClick = { viewModel.openStatsDialog() },
                        modifier = Modifier.testTag("top_stats_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Insights,
                            contentDescription = "Analytics",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .background(MaterialTheme.colorScheme.background)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                key = { pageIndex -> tabs[pageIndex].name }
            ) { pageIndex ->
                when (tabs[pageIndex]) {
                    ActiveTab.TIMETABLE -> {
                        LazyColumn(
                    contentPadding = PaddingValues(
                        bottom = innerPadding.calculateBottomPadding() + 135.dp
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
            // --- Notification Permission Banner (if needed) ---
            if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                item(key = "permission_banner") {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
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
                                    tint = BentoTheme.colors.accent
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Enable notifications for daily scheduled alarm alerts",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Button(
                                onClick = {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoTheme.colors.accent),
                                modifier = Modifier.testTag("enable_notifications_btn")
                            ) {
                                Text(
                                    "Enable",
                                    fontSize = 12.sp,
                                    color = if (BentoTheme.colors.isDark) MaterialTheme.colorScheme.onPrimary else BentoTheme.colors.heroBackground
                                )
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
                        placeholder = { Text("Search tasks, categories...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BentoTheme.colors.accent) },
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
                    onOpenStats = { viewModel.setActiveTab(ActiveTab.STATS) }
                )
            }

            // --- Habit Tracker Glance Capsule ---
            item(key = "habit_glance_capsule") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BentoTheme.colors.chipBackground.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { viewModel.setActiveTab(ActiveTab.HABITS) }
                        .testTag("habit_glance_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TrackChanges,
                                contentDescription = null,
                                tint = NothingRed,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "HABITS TODAY: ${uiState.todayHabitsDoneCount}/${uiState.totalHabitsCount} DONE",
                                style = NothingMonoBadge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = "OPEN MATRIX ->",
                            style = NothingMonoBadge,
                            color = NothingRed
                        )
                    }
                }
            }

            // --- Filter Chips Row (Nothing OS Capsules) ---
            item(key = "filter_chips_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val filters = listOf(
                        TimetableFilter.ALL to "ALL (${uiState.tasks.size})",
                        TimetableFilter.PENDING to "PENDING (${uiState.tasks.size - uiState.completedCount})",
                        TimetableFilter.COMPLETED to "DONE (${uiState.completedCount})",
                        TimetableFilter.MORNING to "MORNING",
                        TimetableFilter.AFTERNOON to "AFTERNOON",
                        TimetableFilter.EVENING to "NIGHT"
                    )

                    items(filters.size) { index ->
                        val (filter, label) = filters[index]
                        val isSelected = uiState.activeFilter == filter
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) NothingRed else BentoTheme.colors.chipBackground,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) NothingRed else BentoTheme.colors.borderSubtle
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.setFilter(filter) }
                                .testTag("filter_${filter.name.lowercase()}")
                        ) {
                            Text(
                                text = label,
                                style = com.example.ui.theme.NothingMonoBadge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // --- Notification Permission Banner (Android 13+) ---
            if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                item(key = "notification_permission_banner") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NothingRed.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, NothingRed.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = NothingRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "WORKMANAGER REMINDERS",
                                        style = com.example.ui.theme.NothingMonoBadge,
                                        fontWeight = FontWeight.Bold,
                                        color = NothingRed
                                    )
                                    Text(
                                        text = "Enable notifications for scheduled task alarms",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Button(
                                onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NothingRed),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("enable_notifications_btn")
                            ) {
                                Text(
                                    text = "ENABLE",
                                    style = com.example.ui.theme.NothingMonoBadge,
                                    color = Color.White
                                )
                            }
                        }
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
                        text = "TIMETABLE SEQUENCE",
                        style = com.example.ui.theme.NothingMonoHeader,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (uiState.scheduledRemindersCount > 0) NothingRed.copy(alpha = 0.12f) else BentoTheme.colors.chipBackground,
                            border = BorderStroke(0.5.dp, if (uiState.scheduledRemindersCount > 0) NothingRed.copy(alpha = 0.4f) else BentoTheme.colors.borderSubtle),
                            modifier = Modifier
                                .clickable { viewModel.rescheduleAllWorkReminders() }
                                .testTag("workmanager_sync_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = "WorkManager active",
                                    tint = if (uiState.scheduledRemindersCount > 0) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${uiState.scheduledRemindersCount} REMINDERS",
                                    style = com.example.ui.theme.NothingMonoBadge,
                                    fontSize = 9.sp,
                                    color = if (uiState.scheduledRemindersCount > 0) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BentoTheme.colors.chipBackground,
                            border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle)
                        ) {
                            Text(
                                text = "[ ${uiState.filteredTasks.size} ENTRIES ]",
                                style = com.example.ui.theme.NothingMonoBadge,
                                color = NothingRed,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // --- Empty State ---
            if (uiState.filteredTasks.isEmpty()) {
                item(key = "empty_state") {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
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
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = BentoTheme.colors.accent,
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
                                color = BentoTheme.colors.textPrimary,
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
                                    colors = ButtonDefaults.buttonColors(containerColor = BentoTheme.colors.accent),
                                    modifier = Modifier.testTag("empty_add_task_btn")
                                ) {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = null,
                                        tint = if (BentoTheme.colors.isDark) MaterialTheme.colorScheme.onPrimary else BentoTheme.colors.heroBackground,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "Add Task",
                                        color = if (BentoTheme.colors.isDark) MaterialTheme.colorScheme.onPrimary else BentoTheme.colors.heroBackground
                                    )
                                }

                                OutlinedButton(
                                    onClick = { viewModel.openPresetsDialog() },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("empty_presets_btn")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BentoTheme.colors.accent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Templates", color = BentoTheme.colors.textPrimary)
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
        ActiveTab.HABITS -> {
            HabitTrackerSection(
                habits = uiState.habits,
                habitCompletions = uiState.habitCompletions,
                habitStreaks = uiState.habitStreaks,
                todayHabitsDoneCount = uiState.todayHabitsDoneCount,
                rolling7Days = uiState.rolling7Days,
                todayDateString = uiState.todayDateString,
                onToggleDate = { habitId, dateString ->
                    viewModel.toggleHabitCompletion(habitId, dateString)
                },
                onOpenAddHabit = { viewModel.openAddHabitDialog() },
                onEditHabit = { habit -> viewModel.openEditHabitDialog(habit) },
                onDeleteHabit = { habit -> viewModel.deleteHabit(habit) },
                modifier = Modifier.fillMaxSize()
            )
        }
        ActiveTab.STATS -> {
            StatsSection(
                tasks = uiState.tasks,
                completedCount = uiState.completedCount,
                totalCount = uiState.totalCount,
                totalActiveDays = uiState.totalActiveDays,
                habits = uiState.habits,
                habitCompletions = uiState.habitCompletions,
                habitStreaks = uiState.habitStreaks,
                todayHabitsDoneCount = uiState.todayHabitsDoneCount,
                rolling7Days = uiState.rolling7Days,
                todayDateString = uiState.todayDateString,
                onOpenPresets = { viewModel.openPresetsDialog() },
                onResetTodayCompletions = { viewModel.resetAllTodayCompletions() },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

    // Floating Round "+" Action Button (In Timetable and Habits tabs)
    AnimatedVisibility(
        visible = uiState.activeTab == ActiveTab.TIMETABLE || uiState.activeTab == ActiveTab.HABITS,
        enter = fadeIn() + scaleIn(initialScale = 0.8f),
        exit = fadeOut() + scaleOut(targetScale = 0.8f),
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(bottom = innerPadding.calculateBottomPadding() + 84.dp, end = 20.dp)
    ) {
        val isTimetable = uiState.activeTab == ActiveTab.TIMETABLE
        FloatingActionButton(
            onClick = {
                if (isTimetable) {
                    viewModel.openAddTaskSheet()
                } else {
                    viewModel.openAddHabitDialog()
                }
            },
            shape = CircleShape,
            containerColor = NothingRed,
            contentColor = Color.White,
            modifier = Modifier
                .size(56.dp)
                .testTag(if (isTimetable) "fab_add_routine" else "fab_add_habit")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = if (isTimetable) "Add Routine" else "Add Habit",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }

    // Apple-Style Floating Liquid Glass Dock
    FloatingLiquidGlassDock(
        activeTab = uiState.activeTab,
        onTabSelected = { selectedTab ->
            val pageIdx = tabs.indexOf(selectedTab).coerceAtLeast(0)
            coroutineScope.launch {
                pagerState.animateScrollToPage(pageIdx)
            }
            viewModel.setActiveTab(selectedTab)
        },
        timetableTaskCount = uiState.filteredTasks.size,
        habitStreakCount = uiState.habitStreaks.values.maxOrNull() ?: 0,
        todayHabitsDoneCount = uiState.todayHabitsDoneCount,
        totalHabitsCount = uiState.totalHabitsCount,
        completionPercentage = (uiState.completionPercentage * 100).toInt(),
        pagerPosition = pagerState.currentPage + pagerState.currentPageOffsetFraction,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = innerPadding.calculateBottomPadding() + 6.dp)
    )
}
}

    // --- Dialogs ---
    if (uiState.isAddHabitDialogOpen) {
        AddEditHabitDialog(
            habitToEdit = uiState.habitToEdit,
            onDismiss = { viewModel.closeAddHabitDialog() },
            onSave = { id, title, description, category, iconName, targetDays ->
                viewModel.saveHabit(
                    id = id,
                    title = title,
                    description = description,
                    category = category,
                    iconName = iconName,
                    targetDaysPerWeek = targetDays
                )
            }
        )
    }
    if (uiState.isAddEditSheetOpen) {
        AddEditTaskDialog(
            taskToEdit = uiState.taskToEdit,
            onDismiss = { viewModel.closeAddEditSheet() },
            onSave = { id, title, description, hour, minute, duration, category, colorHex, iconName, isEnabled, leadMinutes ->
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
                    isEnabled = isEnabled,
                    reminderLeadMinutes = leadMinutes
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
