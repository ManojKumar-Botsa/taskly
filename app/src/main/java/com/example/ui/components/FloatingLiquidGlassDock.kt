package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import com.example.ui.theme.BentoTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NothingMonoBadge
import com.example.ui.theme.NothingRed
import com.example.ui.viewmodel.ActiveTab

/**
 * Apple-style floating dock with a liquid glassmorphic effect.
 * Features:
 * - Liquid glass refraction and specular rim highlight
 * - Active running indicator dot underneath selected tab (macOS / iOS style)
 * - Elevated crimson liquid glass Quick-Add button in center
 * - Streak & task badges
 * - macOS-style divider and Stats utility icon
 */
@Composable
fun FloatingLiquidGlassDock(
    activeTab: ActiveTab,
    onTabSelected: (ActiveTab) -> Unit,
    timetableTaskCount: Int,
    habitStreakCount: Int,
    todayHabitsDoneCount: Int,
    totalHabitsCount: Int,
    completionPercentage: Int,
    pagerPosition: Float = 0f,
    modifier: Modifier = Modifier
) {
    val isDark = BentoTheme.colors.isDark
    val haptic = LocalHapticFeedback.current

    // Liquid Frosted Glass palette with low transparency (70-80% opacity)
    val glassBgBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xC82E3036), // Frosted glass refractive top edge (~78% opacity)
                Color(0xB01C1D22), // Frosted glass body with low transparency (~69% opacity)
                Color(0xD4121215)  // Grounded bottom bevel (~83% opacity)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xF0FFFFFF), // Bright frosted white glass refractive top (~94% opacity)
                Color(0xD2F1F4F9), // Luminous light frosted glass body (~82% opacity)
                Color(0xE0E2E6EF)  // Grounded bottom light bevel (~88% opacity)
            )
        )
    }

    // Specular border reflection (light catching top curved edge)
    val specularBorderBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xAAFFFFFF), // Crisp bright specular rim at top
                Color(0x40FFFFFF),
                Color(0x14FFFFFF),
                Color(0x28000000)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFFFFF), // Pure crisp white specular rim
                Color(0xB3FFFFFF),
                Color(0x35000000)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer ambient glow & shadow diffusion
        Surface(
            shape = RoundedCornerShape(36.dp),
            color = Color.Transparent,
            shadowElevation = 20.dp,
            tonalElevation = 4.dp,
            modifier = Modifier
                .shadow(
                    elevation = 18.dp,
                    shape = RoundedCornerShape(36.dp),
                    ambientColor = if (isDark) Color.Black.copy(alpha = 0.5f) else Color(0x28000000),
                    spotColor = if (isDark) Color.Black.copy(alpha = 0.7f) else Color(0x38000000)
                )
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(36.dp))
                    .background(glassBgBrush)
                    .border(
                        border = BorderStroke(1.2.dp, specularBorderBrush),
                        shape = RoundedCornerShape(36.dp)
                    )
                    .drawBehind {
                        // Liquid Glass Top Sheen Arc (simulates optical glass curvature)
                        val sheenHeight = size.height * 0.48f
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (isDark) 0.22f else 0.50f),
                                    Color.White.copy(alpha = if (isDark) 0.04f else 0.12f),
                                    Color.Transparent
                                ),
                                startY = 0f,
                                endY = sheenHeight
                            ),
                            size = Size(size.width, sheenHeight),
                            cornerRadius = CornerRadius(36.dp.toPx(), 36.dp.toPx())
                        )
                        // Subtle bottom specular rim reflection
                        val rimHeight = 2.dp.toPx()
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = if (isDark) 0.10f else 0.25f)
                                ),
                                startY = size.height - rimHeight,
                                endY = size.height
                            ),
                            topLeft = Offset(0f, size.height - rimHeight),
                            size = Size(size.width, rimHeight),
                            cornerRadius = CornerRadius(36.dp.toPx(), 36.dp.toPx())
                        )
                    }
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                // Dock item definitions
                val tabs = listOf(ActiveTab.TIMETABLE, ActiveTab.HABITS, ActiveTab.STATS)
                val targetIndex = pagerPosition.coerceIn(0f, (tabs.size - 1).toFloat())
                val animatedIndex by animateFloatAsState(
                    targetValue = targetIndex,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "dockPillPosition"
                )

                Box(
                    modifier = Modifier.wrapContentSize(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    // Shared sliding indicator pill behind the active dock item
                    // Each item is 64.dp wide with 10.dp spacing = 74.dp pitch
                    val itemWidth = 64.dp
                    val itemHeight = 48.dp
                    val itemSpacing = 10.dp
                    val pillWidth = 58.dp
                    val pillHeight = 42.dp
                    val startOffset = 3.dp
                    val pillOffsetX = startOffset + (itemWidth + itemSpacing) * animatedIndex

                    Box(
                        modifier = Modifier
                            .offset(x = pillOffsetX)
                            .size(width = pillWidth, height = pillHeight)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isDark) Color(0x35FFFFFF) else Color(0x65FFFFFF)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isDark) Color(0x28FFFFFF) else Color(0x50FFFFFF),
                                shape = RoundedCornerShape(16.dp)
                            )
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(itemSpacing)
                    ) {
                        // 1. Timetable Dock App Icon
                        AppleDockItem(
                            icon = Icons.Default.Schedule,
                            label = "Timetable",
                            isSelected = activeTab == ActiveTab.TIMETABLE,
                            badgeText = if (timetableTaskCount > 0) "$timetableTaskCount" else null,
                            testTag = "dock_item_timetable",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTabSelected(ActiveTab.TIMETABLE)
                            }
                        )

                        // 2. Habits Dock App Icon
                        AppleDockItem(
                            icon = Icons.Default.TrackChanges,
                            label = "Habits",
                            isSelected = activeTab == ActiveTab.HABITS,
                            badgeText = if (habitStreakCount > 0) "🔥$habitStreakCount" else if (totalHabitsCount > 0) "${todayHabitsDoneCount}/$totalHabitsCount" else null,
                            badgeIsFire = habitStreakCount > 0,
                            testTag = "dock_item_habits",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTabSelected(ActiveTab.HABITS)
                            }
                        )

                        // 3. Stats Dock App Icon (Full Page Tab)
                        AppleDockItem(
                            icon = Icons.Default.BarChart,
                            label = "Stats",
                            isSelected = activeTab == ActiveTab.STATS,
                            badgeText = if (completionPercentage > 0) "$completionPercentage%" else null,
                            testTag = "dock_item_stats",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTabSelected(ActiveTab.STATS)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleDockItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    badgeText: String?,
    badgeIsFire: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isDark = BentoTheme.colors.isDark

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.88f
            isSelected -> 1.05f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "dockItemScale"
    )

    val itemBgColor by animateColorAsState(
        targetValue = when {
            isPressed -> if (isDark) Color(0x20FFFFFF) else Color(0x18000000)
            else -> Color.Transparent
        },
        label = "dockItemBg"
    )

    val iconColor by animateColorAsState(
        targetValue = when {
            isSelected -> NothingRed
            isDark -> Color.White.copy(alpha = 0.88f)
            else -> Color(0xFF1D1D1F)
        },
        label = "dockIconColor"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = 64.dp, height = 48.dp)
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(itemBgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.TopEnd
        ) {
            // Icon container with NO background highlighting
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconColor,
                    modifier = Modifier.size(25.dp)
                )
            }

            // Notification / Streak badge
            if (badgeText != null) {
                Box(
                    modifier = Modifier
                        .offset(x = 6.dp, y = (-4).dp)
                        .clip(CircleShape)
                        .background(
                            if (badgeIsFire) Color(0xFFE55812) else NothingRed
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                        .padding(horizontal = 4.5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeText,
                        style = NothingMonoBadge.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.sp
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}


