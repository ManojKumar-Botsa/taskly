package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.TimetableTask
import com.example.ui.theme.BentoTheme
import com.example.ui.theme.NothingMonoBadge
import com.example.ui.theme.NothingMonoHeader
import com.example.ui.theme.NothingRed

@Composable
fun AddEditTaskDialog(
    taskToEdit: TimetableTask?,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        title: String,
        description: String,
        hour: Int,
        minute: Int,
        durationMinutes: Int,
        category: String,
        colorHex: Long,
        iconName: String,
        isEnabled: Boolean,
        reminderLeadMinutes: Int
    ) -> Unit
) {
    val isEditing = taskToEdit != null

    var title by remember { mutableStateOf(taskToEdit?.title ?: "") }
    var description by remember { mutableStateOf(taskToEdit?.description ?: "") }
    var selectedHour by remember { mutableIntStateOf(taskToEdit?.hour ?: 8) }
    var selectedMinute by remember { mutableIntStateOf(taskToEdit?.minute ?: 0) }
    var selectedDuration by remember { mutableIntStateOf(taskToEdit?.durationMinutes ?: 45) }
    var selectedCategory by remember { mutableStateOf(taskToEdit?.category ?: "Routine") }
    var selectedColorHex by remember { mutableLongStateOf(taskToEdit?.colorHex ?: 0xFF6366F1) }
    var selectedIcon by remember { mutableStateOf(taskToEdit?.iconName ?: "alarm") }
    var isDailyAlarmEnabled by remember { mutableStateOf(taskToEdit?.isEnabled ?: true) }
    var selectedLeadMinutes by remember { mutableIntStateOf(taskToEdit?.reminderLeadMinutes ?: 0) }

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
                .fillMaxWidth(0.94f)
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isEditing) "EDIT ROUTINE" else "NEW ROUTINE",
                            style = NothingMonoHeader,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "// RECURRING DAILY SCHEDULE",
                            style = NothingMonoBadge,
                            color = NothingRed
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dialog_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Task Name Field
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) titleError = false
                    },
                    label = { Text("ROUTINE NAME *", style = NothingMonoBadge) },
                    placeholder = { Text("e.g. Morning Workout, Deep Study, Lunch") },
                    isError = titleError,
                    supportingText = {
                        if (titleError) {
                            Text("Routine name is required", color = MaterialTheme.colorScheme.error, style = NothingMonoBadge)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_name_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Time Picker
                TimePickerControl(
                    selectedHour = selectedHour,
                    selectedMinute = selectedMinute,
                    onTimeChange = { hour, min ->
                        selectedHour = hour
                        selectedMinute = min
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Duration Selector
                DurationSelector(
                    selectedDuration = selectedDuration,
                    onDurationChange = { selectedDuration = it }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Category Selector
                CategorySelector(
                    selectedCategory = selectedCategory,
                    onCategoryChange = { cat ->
                        selectedCategory = cat
                        // Auto match icon & color for convenience
                        when (cat.lowercase()) {
                            "work" -> {
                                selectedIcon = "computer"
                                selectedColorHex = 0xFF6366F1
                            }
                            "study" -> {
                                selectedIcon = "book"
                                selectedColorHex = 0xFF8B5CF6
                            }
                            "fitness" -> {
                                selectedIcon = "fitness"
                                selectedColorHex = 0xFF10B981
                            }
                            "meal" -> {
                                selectedIcon = "restaurant"
                                selectedColorHex = 0xFFF59E0B
                            }
                            "health" -> {
                                selectedIcon = "water"
                                selectedColorHex = 0xFF0D9488
                            }
                            "rest" -> {
                                selectedIcon = "bed"
                                selectedColorHex = 0xFFEC4899
                            }
                            "personal" -> {
                                selectedIcon = "music"
                                selectedColorHex = 0xFF06B6D4
                            }
                            else -> {
                                selectedIcon = "alarm"
                                selectedColorHex = 0xFF3B82F6
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Icon Picker
                IconPickerRow(
                    selectedIcon = selectedIcon,
                    onIconSelect = { selectedIcon = it }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Optional Notes / Description Field
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("NOTES (OPTIONAL)", style = NothingMonoBadge) },
                    placeholder = { Text("e.g. Chapter 5 notes, 30 min cardio") },
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Notes, contentDescription = null, tint = NothingRed)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_notes_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Daily Alarm Reminder Card Switch
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = BentoTheme.colors.chipBackground
                    ),
                    border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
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
                                imageVector = Icons.Default.Alarm,
                                contentDescription = null,
                                tint = NothingRed,
                                modifier = Modifier.padding(end = 10.dp)
                            )
                            Column {
                                Text(
                                    text = "DAILY REMINDER ALARM",
                                    style = NothingMonoBadge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Rings every day at specified time",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = isDailyAlarmEnabled,
                            onCheckedChange = { isDailyAlarmEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = NothingRed
                            ),
                            modifier = Modifier.testTag("daily_alarm_switch")
                        )
                    }

                    if (isDailyAlarmEnabled) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "TRIGGER TIMING (WORKMANAGER)",
                            style = NothingMonoBadge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        val leadOptions = listOf(
                            0 to "At Start",
                            5 to "5m Before",
                            10 to "10m Before",
                            15 to "15m Before",
                            30 to "30m Before"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            leadOptions.forEach { (mins, label) ->
                                val isSelected = selectedLeadMinutes == mins
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) NothingRed else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) NothingRed else BentoTheme.colors.cardBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("lead_time_option_$mins"),
                                    onClick = { selectedLeadMinutes = mins }
                                ) {
                                    Text(
                                        text = label,
                                        style = NothingMonoBadge,
                                        fontSize = 10.sp,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Normal,
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Text(
                            text = "⚡ Scheduled via WorkManager with recurring notifications, vibration & action buttons",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons (Cancel / Save)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("cancel_task_btn")
                    ) {
                        Text("CANCEL", style = NothingMonoBadge, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                titleError = true
                            } else {
                                onSave(
                                    taskToEdit?.id ?: 0L,
                                    title,
                                    description,
                                    selectedHour,
                                    selectedMinute,
                                    selectedDuration,
                                    selectedCategory,
                                    selectedColorHex,
                                    selectedIcon,
                                    isDailyAlarmEnabled,
                                    selectedLeadMinutes
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NothingRed
                        ),
                        modifier = Modifier.testTag("save_task_btn")
                    ) {
                        Text(
                            if (isEditing) "SAVE CHANGES" else "SAVE ROUTINE",
                            color = Color.White,
                            style = NothingMonoBadge,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}


