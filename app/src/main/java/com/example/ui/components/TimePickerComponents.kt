package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BentoTheme
import com.example.ui.theme.NothingMonoBadge
import com.example.ui.theme.NothingMonoHeader
import com.example.ui.theme.NothingMonoHero
import com.example.ui.theme.NothingMonoTime
import com.example.ui.theme.NothingRed
import java.util.Locale

@Composable
fun TimePickerControl(
    selectedHour: Int, // 0-23
    selectedMinute: Int, // 0-59
    onTimeChange: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPm = selectedHour >= 12
    val displayHour = when (selectedHour % 12) {
        0 -> 12
        else -> selectedHour % 12
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = BentoTheme.colors.chipBackground
        ),
        border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "SCHEDULED START TIME",
                style = NothingMonoBadge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Hour Selector Block
                TimeDigitBlock(
                    value = String.format(Locale.getDefault(), "%02d", displayHour),
                    label = "Hour",
                    onIncrement = {
                        val newDisplay = if (displayHour == 12) 1 else displayHour + 1
                        val new24Hour = if (isPm) {
                            if (newDisplay == 12) 12 else newDisplay + 12
                        } else {
                            if (newDisplay == 12) 0 else newDisplay
                        }
                        onTimeChange(new24Hour, selectedMinute)
                    },
                    onDecrement = {
                        val newDisplay = if (displayHour == 1) 12 else displayHour - 1
                        val new24Hour = if (isPm) {
                            if (newDisplay == 12) 12 else newDisplay + 12
                        } else {
                            if (newDisplay == 12) 0 else newDisplay
                        }
                        onTimeChange(new24Hour, selectedMinute)
                    },
                    tag = "hour_picker"
                )

                Text(
                    text = ":",
                    style = NothingMonoHero,
                    fontSize = 32.sp,
                    color = NothingRed,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                // Minute Selector Block
                TimeDigitBlock(
                    value = String.format(Locale.getDefault(), "%02d", selectedMinute),
                    label = "Minute",
                    onIncrement = {
                        val newMinute = (selectedMinute + 5) % 60
                        onTimeChange(selectedHour, newMinute)
                    },
                    onDecrement = {
                        val newMinute = if (selectedMinute - 5 < 0) 55 else selectedMinute - 5
                        onTimeChange(selectedHour, newMinute)
                    },
                    tag = "minute_picker"
                )

                Spacer(modifier = Modifier.width(16.dp))

                // AM/PM Toggle Buttons
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AmPmButton(
                        text = "AM",
                        isSelected = !isPm,
                        onClick = {
                            if (isPm) {
                                onTimeChange(selectedHour - 12, selectedMinute)
                            }
                        }
                    )
                    AmPmButton(
                        text = "PM",
                        isSelected = isPm,
                        onClick = {
                            if (!isPm) {
                                onTimeChange(selectedHour + 12, selectedMinute)
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Preset Times
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickTimeChip(label = "07:00", hour = 7, min = 0, isCurrent = selectedHour == 7 && selectedMinute == 0, onSelect = onTimeChange)
                QuickTimeChip(label = "09:00", hour = 9, min = 0, isCurrent = selectedHour == 9 && selectedMinute == 0, onSelect = onTimeChange)
                QuickTimeChip(label = "13:00", hour = 13, min = 0, isCurrent = selectedHour == 13 && selectedMinute == 0, onSelect = onTimeChange)
                QuickTimeChip(label = "18:00", hour = 18, min = 0, isCurrent = selectedHour == 18 && selectedMinute == 0, onSelect = onTimeChange)
                QuickTimeChip(label = "21:30", hour = 21, min = 30, isCurrent = selectedHour == 21 && selectedMinute == 30, onSelect = onTimeChange)
            }
        }
    }
}

@Composable
private fun TimeDigitBlock(
    value: String,
    label: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
            modifier = Modifier.size(width = 68.dp, height = 60.dp)
        ) {
            Column(
                modifier = Modifier.padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = value,
                    style = NothingMonoHero,
                    fontSize = 28.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag(tag)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = BentoTheme.colors.chipBackground,
                border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle),
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onDecrement() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("-", style = NothingMonoBadge, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = BentoTheme.colors.chipBackground,
                border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle),
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onIncrement() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("+", style = NothingMonoBadge, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun AmPmButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) NothingRed else BentoTheme.colors.chipBackground,
        border = BorderStroke(1.dp, if (isSelected) NothingRed else BentoTheme.colors.borderSubtle),
        modifier = Modifier
            .size(width = 52.dp, height = 30.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .testTag("ampm_${text.lowercase()}")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = NothingMonoBadge,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun QuickTimeChip(
    label: String,
    hour: Int,
    min: Int,
    isCurrent: Boolean,
    onSelect: (Int, Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (isCurrent) NothingRed else BentoTheme.colors.chipBackground,
        border = BorderStroke(0.5.dp, if (isCurrent) NothingRed else BentoTheme.colors.borderSubtle),
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable { onSelect(hour, min) }
    ) {
        Text(
            text = label,
            style = NothingMonoTime,
            fontSize = 11.sp,
            color = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DurationSelector(
    selectedDuration: Int,
    onDurationChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val durationOptions = listOf(15, 30, 45, 60, 90, 120, 180)

    Column(modifier = modifier) {
        Text(
            text = "DURATION",
            style = NothingMonoBadge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            durationOptions.forEach { mins ->
                val label = when {
                    mins < 60 -> "${mins}M"
                    mins == 60 -> "1H"
                    mins == 90 -> "1.5H"
                    mins == 120 -> "2H"
                    mins == 180 -> "3H"
                    else -> "${mins / 60}H"
                }
                val isSelected = selectedDuration == mins

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) NothingRed else BentoTheme.colors.chipBackground,
                    border = BorderStroke(1.dp, if (isSelected) NothingRed else BentoTheme.colors.borderSubtle),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onDurationChange(mins) }
                ) {
                    Text(
                        text = label,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategorySelector(
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf("Work", "Study", "Fitness", "Meal", "Routine", "Health", "Rest", "Personal")

    Column(modifier = modifier) {
        Text(
            text = "CATEGORY",
            style = NothingMonoBadge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategory.equals(cat, ignoreCase = true)

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else BentoTheme.colors.chipBackground,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.onSurface else BentoTheme.colors.borderSubtle
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onCategoryChange(cat) }
                ) {
                    Text(
                        text = "// ${cat.uppercase()}",
                        style = NothingMonoBadge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun IconPickerRow(
    selectedIcon: String,
    onIconSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val icons = listOf(
        "alarm" to Icons.Default.Alarm,
        "fitness" to Icons.Default.FitnessCenter,
        "run" to Icons.Default.DirectionsRun,
        "book" to Icons.Default.MenuBook,
        "computer" to Icons.Default.Computer,
        "restaurant" to Icons.Default.Restaurant,
        "coffee" to Icons.Default.LocalCafe,
        "water" to Icons.Default.WaterDrop,
        "bed" to Icons.Default.Bed,
        "checklist" to Icons.Default.CheckCircle,
        "music" to Icons.Default.MusicNote
    )

    Column(modifier = modifier) {
        Text(
            text = "ICON GLYPH",
            style = NothingMonoBadge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            icons.forEach { (name, iconVec) ->
                val isSelected = selectedIcon == name
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) NothingRed else BentoTheme.colors.chipBackground,
                    border = BorderStroke(1.dp, if (isSelected) NothingRed else BentoTheme.colors.borderSubtle),
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onIconSelect(name) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = iconVec,
                            contentDescription = name,
                            tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

fun getIconVector(name: String): ImageVector {
    return when (name.lowercase()) {
        "alarm" -> Icons.Default.Alarm
        "fitness" -> Icons.Default.FitnessCenter
        "run" -> Icons.Default.DirectionsRun
        "book" -> Icons.Default.MenuBook
        "computer" -> Icons.Default.Computer
        "restaurant" -> Icons.Default.Restaurant
        "coffee" -> Icons.Default.LocalCafe
        "water" -> Icons.Default.WaterDrop
        "bed" -> Icons.Default.Bed
        "checklist" -> Icons.Default.CheckCircle
        "music" -> Icons.Default.MusicNote
        else -> Icons.Default.Alarm
    }
}

fun getCategoryColor(category: String): Color {
    return when (category.lowercase()) {
        "work" -> Color(0xFF6366F1)
        "study" -> Color(0xFF8B5CF6)
        "fitness" -> Color(0xFF10B981)
        "meal" -> Color(0xFFF59E0B)
        "routine" -> Color(0xFF3B82F6)
        "health" -> Color(0xFF0D9488)
        "rest" -> Color(0xFFEC4899)
        "personal" -> Color(0xFF06B6D4)
        else -> Color(0xFF6366F1)
    }
}



