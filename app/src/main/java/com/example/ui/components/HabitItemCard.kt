package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Habit
import com.example.ui.theme.BentoTheme
import com.example.ui.theme.NothingMonoBadge
import com.example.ui.theme.NothingMonoHeader
import com.example.ui.theme.NothingRed

data class DayMatrixInfo(
    val dateString: String,
    val shortLabel: String, // e.g. "M", "T", "W"
    val dayOfMonth: Int,
    val isToday: Boolean
)

@Composable
fun HabitItemCard(
    habit: Habit,
    completedDates: Set<String>,
    streakDays: Int,
    rolling7Days: List<DayMatrixInfo>,
    todayDateString: String,
    onToggleDate: (dateString: String) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDoneToday = completedDates.contains(todayDateString)
    var showMenu by remember { mutableStateOf(false) }

    val cardBorderColor by animateColorAsState(
        targetValue = if (isDoneToday) NothingRed.copy(alpha = 0.5f) else BentoTheme.colors.cardBorder,
        animationSpec = spring(),
        label = "cardBorderColor"
    )

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(1.dp, cardBorderColor),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("habit_card_${habit.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // --- Card Header: Category Tag, Title, Streak, Menu ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Category Icon Circle
                    Surface(
                        shape = CircleShape,
                        color = if (isDoneToday) NothingRed else BentoTheme.colors.chipBackground,
                        border = BorderStroke(1.dp, if (isDoneToday) NothingRed else BentoTheme.colors.borderSubtle),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = getHabitIcon(habit.iconName),
                                contentDescription = null,
                                tint = if (isDoneToday) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "// ${habit.category.uppercase()}",
                                style = NothingMonoBadge,
                                color = if (isDoneToday) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (habit.targetDaysPerWeek < 7) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "• ${habit.targetDaysPerWeek}D/WK",
                                    style = NothingMonoBadge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = habit.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Streak Badge & Overflow Menu
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (streakDays > 0) NothingRed.copy(alpha = 0.15f) else BentoTheme.colors.chipBackground,
                        border = BorderStroke(
                            1.dp,
                            if (streakDays > 0) NothingRed.copy(alpha = 0.4f) else BentoTheme.colors.borderSubtle
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = if (streakDays > 0) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "$streakDays D",
                                style = NothingMonoBadge,
                                fontWeight = FontWeight.Bold,
                                color = if (streakDays > 0) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("habit_menu_btn_${habit.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More options",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit Habit", style = NothingMonoBadge) },
                                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showMenu = false
                                    onEditClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete Habit", style = NothingMonoBadge, color = NothingRed) },
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = NothingRed) },
                                onClick = {
                                    showMenu = false
                                    onDeleteClick()
                                }
                            )
                        }
                    }
                }
            }

            if (habit.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = habit.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 44.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // --- 7-Day Dot Matrix Row ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = BentoTheme.colors.chipBackground.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .border(BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                rolling7Days.forEach { dayInfo ->
                    val isDone = completedDates.contains(dayInfo.dateString)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleDate(dayInfo.dateString) }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("habit_${habit.id}_day_${dayInfo.dateString}")
                    ) {
                        Text(
                            text = dayInfo.shortLabel,
                            style = NothingMonoBadge,
                            fontSize = 9.sp,
                            color = if (dayInfo.isToday) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Dot Matrix Node
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isDone -> NothingRed
                                        dayInfo.isToday -> BentoTheme.colors.chipBackground
                                        else -> Color.Transparent
                                    }
                                )
                                .border(
                                    width = if (dayInfo.isToday) 1.5.dp else 1.dp,
                                    color = when {
                                        isDone -> NothingRed
                                        dayInfo.isToday -> NothingRed.copy(alpha = 0.8f)
                                        else -> BentoTheme.colors.borderSubtle
                                    },
                                    shape = CircleShape
                                )
                        ) {
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            } else {
                                Text(
                                    text = "${dayInfo.dayOfMonth}",
                                    style = NothingMonoBadge,
                                    fontSize = 8.sp,
                                    color = if (dayInfo.isToday) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- Primary Action: Check Today ---
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isDoneToday) NothingRed else Color.Transparent,
                border = BorderStroke(
                    1.dp,
                    if (isDoneToday) NothingRed else BentoTheme.colors.borderSubtle
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleDate(todayDateString) }
                    .testTag("habit_toggle_today_${habit.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isDoneToday) Icons.Default.CheckCircle else Icons.Default.Check,
                        contentDescription = null,
                        tint = if (isDoneToday) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isDoneToday) "COMPLETED TODAY // TAP TO UNDO" else "MARK AS COMPLETED TODAY",
                        style = NothingMonoBadge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDoneToday) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

fun getHabitIcon(iconName: String): ImageVector {
    return when (iconName.lowercase()) {
        "water" -> Icons.Default.LocalDrink
        "fitness", "gym", "workout" -> Icons.Default.FitnessCenter
        "book", "read" -> Icons.Default.Book
        "meditate", "mind" -> Icons.Default.SelfImprovement
        "run", "walk", "steps" -> Icons.Default.DirectionsRun
        "sleep" -> Icons.Default.Bedtime
        "heart", "health" -> Icons.Default.Favorite
        "timer", "focus" -> Icons.Default.Timer
        "leaf", "diet" -> Icons.Default.Spa
        "star" -> Icons.Default.Star
        else -> Icons.Default.Check
    }
}
