package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.BentoTheme
import com.example.ui.theme.NothingMonoBadge
import com.example.ui.theme.NothingMonoHeader
import com.example.ui.theme.NothingRed

@Composable
fun RoutinePresetsDialog(
    onDismiss: () -> Unit,
    onApplyPreset: (String) -> Unit
) {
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
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Title & Close Header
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
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "ROUTINE PRESETS",
                                style = NothingMonoHeader,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "// 24H DAILY BLUEPRINTS",
                                style = NothingMonoBadge,
                                color = NothingRed
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("presets_close_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Template 1: Student Study Timetable
                PresetCard(
                    title = "STUDENT STUDY",
                    description = "8 structured daily blocks: Early morning prep, Core lectures, Lunch, Labs, Fitness, Dinner, Homework & Sleep routine.",
                    icon = Icons.Default.School,
                    iconTint = NothingRed,
                    tagText = "[ 8 ENTRIES ]",
                    onClick = { onApplyPreset("STUDENT") },
                    testTag = "preset_student"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Template 2: Productive Workday
                PresetCard(
                    title = "PRODUCTIVE WORKDAY",
                    description = "8 time blocks: Morning workout & cardio, Deep focus sprint, Lunch refresh, Team meetings, Wrap-up & Unplug.",
                    icon = Icons.Default.Work,
                    iconTint = MaterialTheme.colorScheme.onSurface,
                    tagText = "[ 8 ENTRIES ]",
                    onClick = { onApplyPreset("WORK") },
                    testTag = "preset_work"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Template 3: Healthy Habits & Wellness
                PresetCard(
                    title = "WELLNESS & HABITS",
                    description = "7 holistic habits: Sunrise meditation, Yoga, Nutrient meal, Creative project, Nature walk, Gratitude journal.",
                    icon = Icons.Default.Favorite,
                    iconTint = Color(0xFF10B981),
                    tagText = "[ 7 ENTRIES ]",
                    onClick = { onApplyPreset("WELLNESS") },
                    testTag = "preset_wellness"
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NothingRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("KEEP CURRENT TIMETABLE", color = Color.White, style = NothingMonoBadge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PresetCard(
    title: String,
    description: String,
    icon: ImageVector,
    iconTint: Color,
    tagText: String,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BentoTheme.colors.chipBackground),
        border = BorderStroke(1.dp, BentoTheme.colors.borderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BentoTheme.colors.chipBackground,
                        border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = NothingMonoHeader,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = BentoTheme.colors.chipBackground,
                    border = BorderStroke(0.5.dp, BentoTheme.colors.borderSubtle)
                ) {
                    Text(
                        text = tagText,
                        style = NothingMonoBadge,
                        color = iconTint,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "[ LOAD BLUEPRINT → ]",
                style = NothingMonoBadge,
                color = NothingRed
            )
        }
    }
}


