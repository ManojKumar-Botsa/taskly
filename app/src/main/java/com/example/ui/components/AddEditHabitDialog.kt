package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Habit
import com.example.ui.theme.BentoTheme
import com.example.ui.theme.NothingMonoBadge
import com.example.ui.theme.NothingMonoHeader
import com.example.ui.theme.NothingRed

private data class HabitPreset(
    val title: String,
    val description: String,
    val category: String,
    val iconName: String,
    val targetDays: Int = 7
)

private val HABIT_PRESETS = listOf(
    HabitPreset("Drink 2L Water", "Daily optimal hydration", "Health", "water", 7),
    HabitPreset("10,000 Steps", "Maintain daily movement", "Fitness", "run", 7),
    HabitPreset("Read 30 Mins", "Reading non-fiction or code", "Learning", "book", 7),
    HabitPreset("Morning Meditation", "Intentional silence and breathwork", "Mind", "meditate", 7),
    HabitPreset("Workout / Gym", "Strength or cardio session", "Fitness", "fitness", 5),
    HabitPreset("Sleep Before 11PM", "Consistent sleep schedule", "Health", "sleep", 7)
)

private val CATEGORIES = listOf("Health", "Focus", "Fitness", "Mind", "Routine", "Learning")
private val ICONS = listOf("water", "fitness", "book", "meditate", "run", "sleep", "heart", "timer", "leaf", "star")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditHabitDialog(
    habitToEdit: Habit?,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        title: String,
        description: String,
        category: String,
        iconName: String,
        targetDaysPerWeek: Int
    ) -> Unit
) {
    var title by remember { mutableStateOf(habitToEdit?.title ?: "") }
    var description by remember { mutableStateOf(habitToEdit?.description ?: "") }
    var category by remember { mutableStateOf(habitToEdit?.category ?: "Health") }
    var iconName by remember { mutableStateOf(habitToEdit?.iconName ?: "water") }
    var targetDaysPerWeek by remember { mutableIntStateOf(habitToEdit?.targetDaysPerWeek ?: 7) }
    var titleError by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, BentoTheme.colors.cardBorder),
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = NothingRed,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (habitToEdit != null) "EDIT HABIT" else "NEW HABIT",
                                style = NothingMonoHeader,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "// HABIT MATRIX NODE",
                                style = NothingMonoBadge,
                                color = NothingRed
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dialog_close_habit")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick Preset Suggestions (if adding new)
                if (habitToEdit == null) {
                    Text(
                        text = "QUICK TEMPLATES",
                        style = NothingMonoBadge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        HABIT_PRESETS.forEach { preset ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BentoTheme.colors.chipBackground,
                                border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        title = preset.title
                                        description = preset.description
                                        category = preset.category
                                        iconName = preset.iconName
                                        targetDaysPerWeek = preset.targetDays
                                        titleError = false
                                    }
                            ) {
                                Text(
                                    text = "+ ${preset.title}",
                                    style = NothingMonoBadge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Title Input
                Text(
                    text = "HABIT NAME *",
                    style = NothingMonoBadge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) titleError = false
                    },
                    isError = titleError,
                    placeholder = { Text("e.g. 2L Water, Read 30 Mins...", style = MaterialTheme.typography.bodyMedium) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("habit_title_input")
                )
                if (titleError) {
                    Text(
                        text = "Please enter a title for the habit",
                        color = NothingRed,
                        style = NothingMonoBadge,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Description Input
                Text(
                    text = "MOTIVATION / GOAL NOTE (OPTIONAL)",
                    style = NothingMonoBadge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = { Text("e.g. Drink glass upon waking & keep bottle nearby", style = MaterialTheme.typography.bodyMedium) },
                    maxLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("habit_desc_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Category Chips
                Text(
                    text = "CATEGORY",
                    style = NothingMonoBadge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CATEGORIES.forEach { cat ->
                        val isSelected = category == cat
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) NothingRed else BentoTheme.colors.chipBackground,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) NothingRed else BentoTheme.colors.borderSubtle
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { category = cat }
                        ) {
                            Text(
                                text = cat.uppercase(),
                                style = NothingMonoBadge,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Target Frequency
                Text(
                    text = "WEEKLY TARGET FREQUENCY",
                    style = NothingMonoBadge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(7 to "7 DAYS (DAILY)", 5 to "5 DAYS (WEEKDAYS)", 3 to "3 DAYS").forEach { (days, label) ->
                        val isSelected = targetDaysPerWeek == days
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) NothingRed else BentoTheme.colors.chipBackground,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) NothingRed else BentoTheme.colors.borderSubtle
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { targetDaysPerWeek = days }
                        ) {
                            Text(
                                text = label,
                                style = NothingMonoBadge,
                                fontSize = 9.sp,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Icon Picker
                Text(
                    text = "GLYPH ICON",
                    style = NothingMonoBadge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ICONS.forEach { iconKey ->
                        val isSelected = iconName == iconKey
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) NothingRed else BentoTheme.colors.chipBackground,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) NothingRed else BentoTheme.colors.borderSubtle
                            ),
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable { iconName = iconKey }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = getHabitIcon(iconKey),
                                    contentDescription = iconKey,
                                    tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("CANCEL", style = NothingMonoBadge, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                titleError = true
                                return@Button
                            }
                            onSave(
                                habitToEdit?.id ?: 0L,
                                title.trim(),
                                description.trim(),
                                category,
                                iconName,
                                targetDaysPerWeek
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NothingRed),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_habit_btn")
                    ) {
                        Text(
                            text = if (habitToEdit != null) "UPDATE" else "CREATE",
                            style = NothingMonoBadge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
