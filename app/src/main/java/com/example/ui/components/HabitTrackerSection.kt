package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Habit
import com.example.ui.theme.BentoTheme
import com.example.ui.theme.NothingMonoBadge
import com.example.ui.theme.NothingMonoHeader
import com.example.ui.theme.NothingMonoHero
import com.example.ui.theme.NothingRed

@Composable
fun HabitTrackerSection(
    habits: List<Habit>,
    habitCompletions: Map<Long, Set<String>>,
    habitStreaks: Map<Long, Int>,
    todayHabitsDoneCount: Int,
    rolling7Days: List<DayMatrixInfo>,
    todayDateString: String,
    onToggleDate: (habitId: Long, dateString: String) -> Unit,
    onOpenAddHabit: () -> Unit,
    onEditHabit: (Habit) -> Unit,
    onDeleteHabit: (Habit) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategoryFilter by remember { mutableStateOf<String?>(null) }

    val filteredHabits = remember(habits, selectedCategoryFilter) {
        if (selectedCategoryFilter == null) habits
        else habits.filter { it.category.equals(selectedCategoryFilter, ignoreCase = true) }
    }

    val totalHabits = habits.size
    val completionRatio = if (totalHabits > 0) todayHabitsDoneCount.toFloat() / totalHabits else 0f
    val animatedProgress by animateFloatAsState(targetValue = completionRatio, label = "habitProgress")

    val bestStreak = remember(habitStreaks) {
        habitStreaks.values.maxOrNull() ?: 0
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 135.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // --- Hero Habit Matrix Widget ---
        item(key = "habit_hero_card") {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                border = BorderStroke(1.dp, BentoTheme.colors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .testTag("habit_hero_card")
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Dot Matrix Background
                    Canvas(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(22.dp))
                    ) {
                        val dotColor = Color.Gray.copy(alpha = 0.08f)
                        val spacing = 18f
                        val radius = 1.2f
                        var x = 12f
                        while (x < size.width) {
                            var y = 12f
                            while (y < size.height) {
                                drawCircle(
                                    color = dotColor,
                                    radius = radius,
                                    center = Offset(x, y)
                                )
                                y += spacing
                            }
                            x += spacing
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        // Status Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(NothingRed, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "// HABIT DISCIPLINE MATRIX",
                                    style = NothingMonoBadge,
                                    color = NothingRed
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BentoTheme.colors.chipBackground,
                                border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle)
                            ) {
                                Text(
                                    text = "7-DAY ROLLING",
                                    style = NothingMonoBadge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Large Progress Display
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "$todayHabitsDoneCount / $totalHabits",
                                    style = NothingMonoHero,
                                    fontSize = 32.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "HABITS COMPLETED TODAY",
                                    style = NothingMonoBadge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (completionRatio == 1f && totalHabits > 0) NothingRed else BentoTheme.colors.chipBackground,
                                border = BorderStroke(1.dp, if (completionRatio == 1f && totalHabits > 0) NothingRed else BentoTheme.colors.borderSubtle)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (completionRatio == 1f && totalHabits > 0) Icons.Default.CheckCircle else Icons.Default.TrackChanges,
                                        contentDescription = null,
                                        tint = if (completionRatio == 1f && totalHabits > 0) Color.White else NothingRed,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "${(completionRatio * 100).toInt()}%",
                                        style = NothingMonoHeader,
                                        fontSize = 13.sp,
                                        color = if (completionRatio == 1f && totalHabits > 0) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Progress Bar
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = NothingRed,
                            trackColor = BentoTheme.colors.chipBackground,
                            strokeCap = StrokeCap.Round
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Metric Pills Row: Best Streak & Action
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BentoTheme.colors.chipBackground,
                                border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = NothingRed,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = "BEST STREAK",
                                            style = NothingMonoBadge,
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "$bestStreak DAYS",
                                            style = NothingMonoBadge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BentoTheme.colors.chipBackground,
                                border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = "ACTIVE HABITS",
                                            style = NothingMonoBadge,
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "$totalHabits TOTAL",
                                            style = NothingMonoBadge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Category Filters Row ---
        item(key = "habit_categories") {
            val categories = listOf("All") + habits.map { it.category }.distinct()
            if (categories.size > 2) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        val isSelected = (cat == "All" && selectedCategoryFilter == null) ||
                                (selectedCategoryFilter != null && selectedCategoryFilter.equals(cat, ignoreCase = true))

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) NothingRed else BentoTheme.colors.chipBackground,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) NothingRed else BentoTheme.colors.borderSubtle
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedCategoryFilter = if (cat == "All") null else cat
                                }
                        ) {
                            Text(
                                text = cat.uppercase(),
                                style = NothingMonoBadge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- Section Title ---
        item(key = "habit_list_title") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DAILY HABIT CHECKLIST",
                    style = NothingMonoHeader,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = BentoTheme.colors.chipBackground,
                    border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle)
                ) {
                    Text(
                        text = "[ ${filteredHabits.size} ACTIVE ]",
                        style = NothingMonoBadge,
                        color = NothingRed,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // --- Empty State (if no habits) ---
        if (filteredHabits.isEmpty()) {
            item(key = "habit_empty_state") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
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
                            shape = CircleShape,
                            color = BentoTheme.colors.chipBackground,
                            border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.TrackChanges,
                                    contentDescription = null,
                                    tint = NothingRed,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "NO HABITS DEFINED",
                            style = NothingMonoHeader,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Build compounding discipline by tracking daily recurring habits.",
                            style = NothingMonoBadge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = onOpenAddHabit,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NothingRed),
                            modifier = Modifier.testTag("empty_add_habit_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("CREATE HABIT", style = NothingMonoBadge, color = Color.White)
                        }
                    }
                }
            }
        } else {
            // --- Habit List Items ---
            items(
                items = filteredHabits,
                key = { it.id }
            ) { habit ->
                val completedDates = habitCompletions[habit.id] ?: emptySet()
                val streak = habitStreaks[habit.id] ?: 0

                HabitItemCard(
                    habit = habit,
                    completedDates = completedDates,
                    streakDays = streak,
                    rolling7Days = rolling7Days,
                    todayDateString = todayDateString,
                    onToggleDate = { dateString ->
                        onToggleDate(habit.id, dateString)
                    },
                    onEditClick = { onEditHabit(habit) },
                    onDeleteClick = { onDeleteHabit(habit) }
                )
            }
        }
    }
}
