package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TimetableTask
import com.example.ui.theme.BentoTheme
import com.example.ui.theme.NothingMonoBadge
import com.example.ui.theme.NothingMonoHeader
import com.example.ui.theme.NothingMonoHero
import com.example.ui.theme.NothingMonoTime
import com.example.ui.theme.NothingRed
import java.util.Locale

@Composable
fun TimeTimelineHeader(
    currentHour: Int,
    currentMinute: Int,
    todayFormattedDate: String,
    completedCount: Int,
    totalCount: Int,
    completionPercentage: Float,
    currentActiveTask: TimetableTask?,
    nextUpcomingTask: TimetableTask?,
    minutesUntilNextTask: Int?,
    is24Hour: Boolean,
    onToggle24Hour: () -> Unit,
    onOpenPresets: () -> Unit,
    onOpenStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayCurrentTime = if (is24Hour) {
        String.format(Locale.getDefault(), "%02d:%02d", currentHour, currentMinute)
    } else {
        val period = if (currentHour >= 12) "PM" else "AM"
        val h = when (currentHour % 12) {
            0 -> 12
            else -> currentHour % 12
        }
        String.format(Locale.getDefault(), "%d:%02d %s", h, currentMinute, period)
    }

    val remainingCount = (totalCount - completedCount).coerceAtLeast(0)

    // Pulsing radar animation for live active task / Nothing Red Glyph
    val infiniteTransition = rememberInfiniteTransition(label = "pulseTransition")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // --- Top Bar: Nothing Header & Live Glyph Clock ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(NothingRed)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "// DAILY SCHEDULE",
                        style = NothingMonoBadge,
                        color = BentoTheme.colors.redAccent,
                        letterSpacing = 1.5.sp
                    )
                }

                Text(
                    text = "TASKLY",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onBackground,
                    letterSpacing = 0.5.sp
                )
            }

            // Live Time Badge - Nothing OS Pill with Red Dot Blinker
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onToggle24Hour() }
                    .testTag("clock_badge")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(NothingRed.copy(alpha = pulseAlpha))
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = displayCurrentTime,
                        style = NothingMonoTime,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // --- NOTHING OS WIDGET 1: Hero Active Task Matrix Widget ---
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            border = BorderStroke(
                1.dp,
                if (currentActiveTask != null) NothingRed.copy(alpha = 0.6f) else BentoTheme.colors.cardBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Subtle Nothing Dot Matrix Canvas in background
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    val dotColor = if (currentActiveTask != null) NothingRed.copy(alpha = 0.05f) else Color.Gray.copy(alpha = 0.06f)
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
                    // Widget Top Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Status Badge Pill
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (currentActiveTask != null) NothingRed.copy(alpha = 0.15f) else BentoTheme.colors.chipBackground,
                            border = BorderStroke(
                                1.dp,
                                if (currentActiveTask != null) NothingRed.copy(alpha = 0.4f) else BentoTheme.colors.borderSubtle
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                if (currentActiveTask != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .scale(pulseScale)
                                            .clip(CircleShape)
                                            .background(NothingRed)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = if (currentActiveTask != null) "● ACTIVE NOW" else if (nextUpcomingTask != null) "UPCOMING" else "STANDBY",
                                    style = NothingMonoBadge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (currentActiveTask != null) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Date indicator
                        Text(
                            text = todayFormattedDate.uppercase(),
                            style = NothingMonoBadge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val bannerTask = currentActiveTask ?: nextUpcomingTask
                    if (bannerTask != null) {
                        Text(
                            text = bannerTask.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BentoTheme.colors.chipBackground,
                                border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = if (currentActiveTask != null) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "${bannerTask.formattedTime(is24Hour)} – ${bannerTask.formattedEndTime(is24Hour)}",
                                        style = NothingMonoTime,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BentoTheme.colors.chipBackground,
                                border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle)
                            ) {
                                Text(
                                    text = "[ ${bannerTask.category.uppercase()} ]",
                                    style = NothingMonoBadge,
                                    color = if (currentActiveTask != null) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = if (totalCount == 0) "No tasks scheduled yet" else "All routines completed today",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (totalCount == 0) "Apply a preset or tap '+' to create your timetable." else "Daily target achieved.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Nothing OS Segmented Progress Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "STATUS // $completedCount OF $totalCount COMPLETED",
                            style = NothingMonoBadge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(completionPercentage * 100).toInt()}%",
                            style = NothingMonoTime,
                            fontWeight = FontWeight.Bold,
                            color = if (completionPercentage >= 1.0f) Color(0xFF10B981) else if (currentActiveTask != null) NothingRed else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Segmented Blocks for Nothing OS Look (10 segments)
                    val totalSegments = 10
                    val filledSegments = (completionPercentage * totalSegments).toInt().coerceIn(0, totalSegments)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (i in 0 until totalSegments) {
                            val isFilled = i < filledSegments
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        when {
                                            isFilled && currentActiveTask != null -> NothingRed
                                            isFilled -> MaterialTheme.colorScheme.onSurface
                                            else -> BentoTheme.colors.borderSubtle
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }

        // --- NOTHING OS WIDGET 2 & 3: Secondary Modules ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left Card: Next in Queue
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
                modifier = Modifier
                    .weight(1f)
                    .height(108.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "// NEXT",
                            style = NothingMonoBadge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BentoTheme.colors.chipBackground,
                            border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle)
                        ) {
                            Text(
                                text = if (minutesUntilNextTask != null) "+${minutesUntilNextTask}m" else "--",
                                style = NothingMonoBadge,
                                color = if (minutesUntilNextTask != null) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = nextUpcomingTask?.title ?: if (totalCount == 0) "Queue empty" else "All done",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = nextUpcomingTask?.let { "${it.formattedTime(is24Hour)} • ${it.category}" } ?: "Free time",
                            style = NothingMonoBadge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Right Column: Done & Remaining Pill Widgets
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(108.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Done Widget
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "DONE",
                            style = NothingMonoBadge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$completedCount / $totalCount",
                            style = NothingMonoTime,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    }
                }

                // Remaining Widget
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (remainingCount > 0) MaterialTheme.colorScheme.surfaceVariant else BentoTheme.colors.chipBackground,
                    border = BorderStroke(1.dp, if (remainingCount > 0) NothingRed.copy(alpha = 0.35f) else BentoTheme.colors.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PENDING",
                            style = NothingMonoBadge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$remainingCount REMAINING",
                            style = NothingMonoBadge,
                            fontWeight = FontWeight.Bold,
                            color = if (remainingCount > 0) NothingRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // --- NOTHING OS ACTION MODULES: Presets & Analytics ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenPresets() }
                    .testTag("btn_routine_presets")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = NothingRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "// PRESETS",
                        style = NothingMonoBadge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenStats() }
                    .testTag("btn_daily_stats")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Insights,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "// INSIGHTS",
                        style = NothingMonoBadge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}



