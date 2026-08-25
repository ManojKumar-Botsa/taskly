package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.filled.Schedule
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TimetableTask
import com.example.ui.theme.BentoBorderSubtle
import com.example.ui.theme.BentoChipBackground
import com.example.ui.theme.BentoDeepPurple
import com.example.ui.theme.BentoHighlightLilac
import com.example.ui.theme.BentoPrimaryContainerLight
import com.example.ui.theme.BentoSurfaceVariantLight

@Composable
fun TimetableItemCard(
    task: TimetableTask,
    isCompletedToday: Boolean,
    isCurrentlyActive: Boolean,
    is24Hour: Boolean,
    onToggleCompletion: () -> Unit,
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

    val cardBorderColor by animateColorAsState(
        targetValue = when {
            isCurrentlyActive -> BentoDeepPurple
            isCompletedToday -> Color(0xFF10B981)
            else -> BentoBorderSubtle
        },
        animationSpec = tween(300),
        label = "cardBorderColor"
    )

    val cardBgColor by animateColorAsState(
        targetValue = when {
            isCurrentlyActive -> BentoPrimaryContainerLight.copy(alpha = 0.5f)
            isCompletedToday -> BentoSurfaceVariantLight.copy(alpha = 0.6f)
            else -> MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(300),
        label = "cardBgColor"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        // --- Bento Timeline Connector ---
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(32.dp)
        ) {
            // Top connector line
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(14.dp)
                    .background(
                        if (isFirst) Color.Transparent
                        else BentoDeepPurple.copy(alpha = 0.2f)
                    )
            )

            // Timeline Node Circle - Bento Capsule Node
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCompletedToday -> Color(0xFF10B981)
                            isCurrentlyActive -> BentoDeepPurple
                            task.isEnabled -> BentoPrimaryContainerLight
                            else -> BentoSurfaceVariantLight
                        }
                    )
            ) {
                if (isCompletedToday) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                } else if (isCurrentlyActive) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Active",
                        tint = BentoHighlightLilac,
                        modifier = Modifier.size(14.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (task.isEnabled) BentoDeepPurple else MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }

            // Bottom connector line
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(72.dp)
                    .background(
                        if (isLast) Color.Transparent
                        else BentoDeepPurple.copy(alpha = 0.2f)
                    )
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // --- Bento Task Card ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("task_card_${task.id}"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = cardBgColor),
            border = BorderStroke(
                width = if (isCurrentlyActive) 1.5.dp else 1.dp,
                color = cardBorderColor
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = if (isCurrentlyActive) 1.dp else 0.dp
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
                            shape = RoundedCornerShape(10.dp),
                            color = BentoChipBackground
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = BentoDeepPurple,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${task.formattedTime(is24Hour)} – ${task.formattedEndTime(is24Hour)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoDeepPurple
                                )
                            }
                        }

                        Text(
                            text = "${task.durationMinutes}m",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isCurrentlyActive) {
                            Surface(
                                shape = CircleShape,
                                color = BentoDeepPurple,
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Text(
                                    text = "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoHighlightLilac,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp
                                )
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
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Test Alarm (in 3s)") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.NotificationsActive,
                                            contentDescription = null,
                                            tint = BentoDeepPurple
                                        )
                                    },
                                    onClick = {
                                        showMenu = false
                                        onTestAlarmClick()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Edit Task") },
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
                    // Category Icon Bento Tile
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BentoPrimaryContainerLight,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = taskIcon,
                                contentDescription = task.category,
                                tint = BentoDeepPurple,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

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
                            textDecoration = if (isCompletedToday) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (isCompletedToday) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            else MaterialTheme.colorScheme.onSurface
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

                    Spacer(modifier = Modifier.width(8.dp))

                    // Done Toggle Button for Today - Bento Circle Pill
                    Surface(
                        shape = CircleShape,
                        color = if (isCompletedToday) BentoDeepPurple else BentoSurfaceVariantLight,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { onToggleCompletion() }
                            .border(
                                1.5.dp,
                                if (isCompletedToday) BentoDeepPurple else BentoBorderSubtle,
                                CircleShape
                            )
                            .testTag("task_check_${task.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isCompletedToday) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Completed for today",
                                    tint = BentoHighlightLilac,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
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
                        shape = RoundedCornerShape(8.dp),
                        color = BentoSurfaceVariantLight
                    ) {
                        Text(
                            text = task.category,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    // Daily Alarm Toggle
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleAlarm() }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = if (task.isEnabled) Icons.Default.Alarm else Icons.Default.AlarmOff,
                            contentDescription = if (task.isEnabled) "Alarm on" else "Alarm off",
                            tint = if (task.isEnabled) BentoDeepPurple else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (task.isEnabled) "Daily Alarm ON" else "Alarm Muted",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (task.isEnabled) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (task.isEnabled) BentoDeepPurple else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

