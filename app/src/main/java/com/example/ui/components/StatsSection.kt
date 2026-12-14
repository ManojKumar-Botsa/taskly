package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Habit
import com.example.data.model.TimetableTask
import com.example.ui.theme.BentoTheme
import com.example.ui.theme.NothingMonoBadge
import com.example.ui.theme.NothingMonoHeader
import com.example.ui.theme.NothingMonoHero
import com.example.ui.theme.NothingRed

@Composable
fun StatsSection(
    tasks: List<TimetableTask>,
    completedCount: Int,
    totalCount: Int,
    totalActiveDays: Int,
    habits: List<Habit>,
    habitCompletions: Map<Long, Set<String>>,
    habitStreaks: Map<Long, Int>,
    todayHabitsDoneCount: Int,
    rolling7Days: List<DayMatrixInfo>,
    todayDateString: String,
    onOpenPresets: () -> Unit,
    onResetTodayCompletions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val completionRate = if (totalCount > 0) (completedCount.toFloat() / totalCount * 100).toInt() else 0
    val totalHoursScheduled = tasks.sumOf { it.durationMinutes } / 60.0
    val habitCompletionRate = if (habits.isNotEmpty()) (todayHabitsDoneCount.toFloat() / habits.size * 100).toInt() else 0
    val maxHabitStreak = habitStreaks.values.maxOrNull() ?: 0

    val animatedRoutineRate by animateFloatAsState(
        targetValue = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "routineProgress"
    )

    val animatedHabitRate by animateFloatAsState(
        targetValue = if (habits.isNotEmpty()) todayHabitsDoneCount.toFloat() / habits.size else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "habitProgress"
    )

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 125.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // --- 1. Header Bento Hero ---
        item(key = "stats_header") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = BentoTheme.colors.cardBackground,
                border = BorderStroke(1.dp, BentoTheme.colors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stats_hero_header")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = NothingRed,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Insights,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "SYSTEM ANALYTICS",
                                    style = NothingMonoHeader,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "// PERFORMANCE DASHBOARD",
                                    style = NothingMonoBadge,
                                    color = NothingRed
                                )
                            }
                        }

                        // Live Pulse Dot
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(BentoTheme.colors.chipBackground, RoundedCornerShape(10.dp))
                                .border(1.dp, BentoTheme.colors.borderSubtle, RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(NothingRed, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ACTIVE",
                                style = NothingMonoBadge.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Dual Progress Indicators (Routine & Habits)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Radial Routine Gauge
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(86.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = { 1f },
                                modifier = Modifier.fillMaxSize(),
                                color = BentoTheme.colors.chipBackground,
                                strokeWidth = 8.dp,
                                trackColor = Color.Transparent,
                                strokeCap = StrokeCap.Round
                            )
                            CircularProgressIndicator(
                                progress = { animatedRoutineRate },
                                modifier = Modifier.fillMaxSize(),
                                color = NothingRed,
                                strokeWidth = 8.dp,
                                trackColor = Color.Transparent,
                                strokeCap = StrokeCap.Round
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$completionRate%",
                                    style = NothingMonoHero,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "ROUTINE",
                                    style = NothingMonoBadge.copy(fontSize = 7.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Text summary bars
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Routine bar
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "ROUTINES DONE",
                                        style = NothingMonoBadge.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "$completedCount / $totalCount",
                                        style = NothingMonoBadge.copy(fontSize = 10.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { animatedRoutineRate },
                                    color = NothingRed,
                                    trackColor = BentoTheme.colors.chipBackground,
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                            }

                            // Habits bar
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "HABITS TODAY",
                                        style = NothingMonoBadge.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "$todayHabitsDoneCount / ${habits.size}",
                                        style = NothingMonoBadge.copy(fontSize = 10.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { animatedHabitRate },
                                    color = Color(0xFFE55812),
                                    trackColor = BentoTheme.colors.chipBackground,
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 2. Bento Metrics Grid (4 Key Metric Tiles) ---
        item(key = "stats_metrics_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBentoTile(
                        title = "ACTIVE STREAK",
                        value = "${maxOf(totalActiveDays, if (completedCount > 0) 1 else 0)} DAYS",
                        subtext = "TIMETABLE STREAK",
                        icon = Icons.Default.EmojiEvents,
                        tint = NothingRed,
                        modifier = Modifier.weight(1f),
                        testTag = "metric_timetable_streak"
                    )

                    MetricBentoTile(
                        title = "BEST HABIT STREAK",
                        value = "$maxHabitStreak DAYS",
                        subtext = "🔥 CONTINUOUS",
                        icon = Icons.Default.LocalFireDepartment,
                        tint = Color(0xFFE55812),
                        modifier = Modifier.weight(1f),
                        testTag = "metric_habit_streak"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBentoTile(
                        title = "SCHEDULED LOAD",
                        value = "${String.format("%.1f", totalHoursScheduled)} HRS",
                        subtext = "${tasks.size} TIME BLOCKS",
                        icon = Icons.Default.Schedule,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        testTag = "metric_scheduled_load"
                    )

                    MetricBentoTile(
                        title = "ACTIVE NOTIFICATIONS",
                        value = "${tasks.count { it.isEnabled }} ALARMS",
                        subtext = "TIME-ORIENTED",
                        icon = Icons.Default.Alarm,
                        tint = NothingRed,
                        modifier = Modifier.weight(1f),
                        testTag = "metric_active_alarms"
                    )
                }
            }
        }

        // --- 3. Weekly 7-Day Consistency Matrix ---
        item(key = "stats_weekly_consistency") {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BentoTheme.colors.cardBackground),
                border = BorderStroke(1.dp, BentoTheme.colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "WEEKLY CONSISTENCY MATRIX",
                            style = NothingMonoBadge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "ROLLING 7D",
                            style = NothingMonoBadge,
                            color = NothingRed
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rolling7Days.forEach { day ->
                            val habitsDoneOnDay = habits.count { h ->
                                (habitCompletions[h.id] ?: emptySet()).contains(day.dateString)
                            }
                            val ratio = if (habits.isNotEmpty()) habitsDoneOnDay.toFloat() / habits.size else 0f

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = day.shortLabel,
                                    style = NothingMonoBadge.copy(fontSize = 11.sp),
                                    color = if (day.isToday) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (day.isToday) FontWeight.Black else FontWeight.Medium
                                )

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        ratio >= 1.0f -> NothingRed
                                        ratio >= 0.5f -> NothingRed.copy(alpha = 0.55f)
                                        ratio > 0f -> NothingRed.copy(alpha = 0.25f)
                                        else -> BentoTheme.colors.chipBackground
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (day.isToday) NothingRed else BentoTheme.colors.borderSubtle
                                    ),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (habitsDoneOnDay > 0) "$habitsDoneOnDay" else "-",
                                            style = NothingMonoBadge.copy(fontSize = 11.sp),
                                            fontWeight = FontWeight.Bold,
                                            color = if (ratio > 0.5f) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Text(
                                    text = "${day.dayOfMonth}",
                                    style = NothingMonoBadge.copy(fontSize = 9.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 4. Category Time Allocation Breakdown ---
        item(key = "stats_category_breakdown") {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BentoTheme.colors.cardBackground),
                border = BorderStroke(1.dp, BentoTheme.colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Text(
                        text = "TIME ALLOCATION BY CATEGORY",
                        style = NothingMonoBadge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val categories = tasks.groupBy { it.category }
                    val totalMinutesAll = tasks.sumOf { it.durationMinutes }.coerceAtLeast(1)

                    if (categories.isEmpty()) {
                        Text(
                            text = "NO ROUTINE TASKS RECORDED YET.",
                            style = NothingMonoBadge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        categories.forEach { (category, list) ->
                            val totalCategoryMins = list.sumOf { it.durationMinutes }
                            val catFraction = totalCategoryMins.toFloat() / totalMinutesAll

                            Column(modifier = Modifier.padding(vertical = 5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .background(NothingRed, CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = category.uppercase(),
                                            style = NothingMonoBadge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "${list.size} BLOCKS // ${totalCategoryMins}M (${(catFraction * 100).toInt()}%)",
                                        style = NothingMonoBadge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                LinearProgressIndicator(
                                    progress = { catFraction },
                                    color = NothingRed,
                                    trackColor = BentoTheme.colors.chipBackground,
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(2.5.dp))
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 5. Quick Tools / Maintenance Actions ---
        item(key = "stats_quick_actions") {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BentoTheme.colors.cardBackground),
                border = BorderStroke(1.dp, BentoTheme.colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Text(
                        text = "QUICK CONFIGURATION",
                        style = NothingMonoBadge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenPresets,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stats_open_presets_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = NothingRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PRESETS",
                                style = NothingMonoBadge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = onResetTodayCompletions,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stats_reset_completions_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "RESET TODAY",
                                style = NothingMonoBadge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBentoTile(
    title: String,
    value: String,
    subtext: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BentoTheme.colors.cardBackground),
        border = BorderStroke(1.dp, BentoTheme.colors.cardBorder),
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = NothingMonoBadge.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(17.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                style = NothingMonoHero,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtext,
                style = NothingMonoBadge.copy(fontSize = 9.5.sp),
                color = NothingRed
            )
        }
    }
}
