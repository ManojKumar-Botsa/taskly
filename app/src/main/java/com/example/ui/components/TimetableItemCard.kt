package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmOff
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TimetableTask
import com.example.ui.theme.BentoTheme
import com.example.ui.theme.NothingMonoBadge
import com.example.ui.theme.NothingMonoTime
import com.example.ui.theme.NothingRed

@Composable
fun TimetableItemCard(
    task: TimetableTask,
    isCompletedToday: Boolean = false,
    isCurrentlyActive: Boolean,
    is24Hour: Boolean,
    onToggleCompletion: () -> Unit = {},
    onToggleAlarm: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onTestAlarmClick: () -> Unit,
    isFirst: Boolean = false,
    isLast: Boolean = false,
    modifier: Modifier = Modifier
) {
    val categoryColor = getCategoryColor(task.category)
    val taskIcon = getIconVector(task.iconName)
    var showMenu by remember { mutableStateOf(false) }

    // Pulsing animation for active task node
    val infiniteTransition = rememberInfiniteTransition(label = "taskCardPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "taskPulseAlpha"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "taskPulseScale"
    )

    val cardBorderColor by animateColorAsState(
        targetValue = when {
            isCurrentlyActive -> NothingRed.copy(alpha = 0.7f)
            else -> BentoTheme.colors.cardBorder
        },
        animationSpec = tween(250),
        label = "cardBorderColor"
    )

    val cardBgColor by animateColorAsState(
        targetValue = when {
            isCurrentlyActive -> if (BentoTheme.colors.isDark) Color(0xFF141414) else Color(0xFFF7F7F7)
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = tween(250),
        label = "cardBgColor"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        // --- Nothing OS Glyph Connector ---
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            // Top connector line
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .height(14.dp)
                    .background(
                        if (isFirst) Color.Transparent
                        else BentoTheme.colors.borderSubtle
                    )
            )

            // Timeline Node Circle
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCurrentlyActive -> NothingRed
                            task.isEnabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                            else -> BentoTheme.colors.chipBackground
                        }
                    )
                    .border(
                        1.dp,
                        when {
                            isCurrentlyActive -> NothingRed.copy(alpha = pulseAlpha)
                            task.isEnabled -> BentoTheme.colors.borderSubtle
                            else -> BentoTheme.colors.borderSubtle
                        },
                        CircleShape
                    )
            ) {
                if (isCurrentlyActive) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (task.isEnabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
                    )
                }
            }

            // Bottom connector line
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .height(84.dp)
                    .background(
                        if (isLast) Color.Transparent
                        else BentoTheme.colors.borderSubtle
                    )
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // --- Nothing OS Task Card ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("task_card_${task.id}"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardBgColor),
            border = BorderStroke(
                width = 1.dp,
                color = cardBorderColor
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // Header Row: Time range Pill + Live Badge + Menu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BentoTheme.colors.chipBackground,
                            border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = if (isCurrentlyActive) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${task.formattedTime(is24Hour)} – ${task.formattedEndTime(is24Hour)}",
                                    style = NothingMonoTime,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BentoTheme.colors.chipBackground,
                            border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle)
                        ) {
                            Text(
                                text = "${task.durationMinutes}M",
                                style = NothingMonoBadge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (task.isEnabled) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.5.dp, BentoTheme.colors.cardBorder),
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Alarm,
                                        contentDescription = "WorkManager Reminder Active",
                                        tint = if (isCurrentlyActive) NothingRed else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    if (task.reminderLeadMinutes > 0) {
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "-${task.reminderLeadMinutes}m",
                                            style = NothingMonoBadge,
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        if (isCurrentlyActive) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = NothingRed.copy(alpha = 0.15f),
                                border = BorderStroke(0.5.dp, NothingRed.copy(alpha = 0.5f)),
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(NothingRed)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "LIVE",
                                        style = NothingMonoBadge,
                                        fontWeight = FontWeight.Bold,
                                        color = NothingRed
                                    )
                                }
                            }
                        }

                        Box {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("task_menu_btn_${task.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Task options",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Test Reminder (WorkManager)", style = NothingMonoBadge) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.NotificationsActive,
                                            contentDescription = null,
                                            tint = NothingRed
                                        )
                                    },
                                    onClick = {
                                        showMenu = false
                                        onTestAlarmClick()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Edit Task", style = NothingMonoBadge) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        showMenu = false
                                        onEditClick()
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "Delete Task",
                                            style = NothingMonoBadge,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        showMenu = false
                                        onDeleteClick()
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Title & Icon Row with Checkbox
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Category Icon Tile
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BentoTheme.colors.chipBackground,
                        border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = taskIcon,
                                contentDescription = task.category,
                                tint = if (isCurrentlyActive) NothingRed else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Title & Description
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (task.description.isNotBlank()) {
                            Text(
                                text = task.description,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Footer Row: Category Tag & Daily Reminder Alarm Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BentoTheme.colors.chipBackground,
                        border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle)
                    ) {
                        Text(
                            text = "// ${task.category.uppercase()}",
                            style = NothingMonoBadge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }

                    // Daily Alarm Toggle
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onToggleAlarm() }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = if (task.isEnabled) Icons.Default.Alarm else Icons.Default.AlarmOff,
                            contentDescription = if (task.isEnabled) "Alarm on" else "Alarm off",
                            tint = if (task.isEnabled) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (task.isEnabled) "ALARM ON" else "MUTED",
                            style = NothingMonoBadge,
                            color = if (task.isEnabled) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }
    }
}



