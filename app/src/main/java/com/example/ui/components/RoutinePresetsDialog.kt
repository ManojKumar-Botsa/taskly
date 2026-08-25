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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.BentoBackgroundLight
import com.example.ui.theme.BentoChipBackground
import com.example.ui.theme.BentoDeepPurple
import com.example.ui.theme.BentoHighlightLilac
import com.example.ui.theme.BentoPrimaryContainerLight
import com.example.ui.theme.BentoSurfaceVariantLight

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
            shape = RoundedCornerShape(26.dp),
            color = BentoBackgroundLight,
            tonalElevation = 8.dp,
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
                            shape = RoundedCornerShape(12.dp),
                            color = BentoDeepPurple,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = BentoHighlightLilac,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Timetable Templates",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = BentoDeepPurple
                            )
                            Text(
                                text = "Select a full 24h daily schedule",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("presets_close_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = BentoDeepPurple)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Template 1: Student Study Timetable
                PresetCard(
                    title = "Student Study Timetable",
                    description = "8 structured daily blocks: Early morning prep, Core lectures, Lunch, Labs, Fitness, Dinner, Homework & Sleep routine.",
                    icon = Icons.Default.School,
                    iconTint = Color(0xFF8B5CF6),
                    tagText = "8 Daily Tasks",
                    onClick = { onApplyPreset("STUDENT") },
                    testTag = "preset_student"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Template 2: Productive Workday
                PresetCard(
                    title = "Productive Workday Routine",
                    description = "8 time blocks: Morning workout & cardio, Deep focus sprint, Lunch refresh, Team meetings, Wrap-up & Unplug.",
                    icon = Icons.Default.Work,
                    iconTint = Color(0xFF6366F1),
                    tagText = "8 Daily Tasks",
                    onClick = { onApplyPreset("WORK") },
                    testTag = "preset_work"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Template 3: Healthy Habits & Wellness
                PresetCard(
                    title = "Wellness & Healthy Habits",
                    description = "7 holistic habits: Sunrise meditation, Yoga, Nutrient meal, Creative project, Nature walk, Gratitude journal.",
                    icon = Icons.Default.Favorite,
                    iconTint = Color(0xFF10B981),
                    tagText = "7 Daily Tasks",
                    onClick = { onApplyPreset("WELLNESS") },
                    testTag = "preset_wellness"
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BentoDeepPurple),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Keep Current Timetable", color = BentoHighlightLilac, fontWeight = FontWeight.Bold)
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
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BentoSurfaceVariantLight),
        border = BorderStroke(1.dp, BentoChipBackground),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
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
                        shape = RoundedCornerShape(12.dp),
                        color = iconTint.copy(alpha = 0.15f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BentoDeepPurple
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = iconTint.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = tagText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = iconTint,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
                text = "Tap to load this routine →",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = iconTint
            )
        }
    }
}
