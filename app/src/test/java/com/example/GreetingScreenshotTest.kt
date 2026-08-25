package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.model.TimetableTask
import com.example.ui.components.TimetableItemCard
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun timetable_card_screenshot() {
    val sampleTask = TimetableTask(
      id = 1,
      title = "Deep Focus / Priority Task",
      description = "Tackle the most important high-value task",
      hour = 9,
      minute = 0,
      durationMinutes = 90,
      category = "Work",
      colorHex = 0xFF6366F1,
      iconName = "computer",
      isEnabled = true
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        TimetableItemCard(
          task = sampleTask,
          isCompletedToday = false,
          isCurrentlyActive = true,
          is24Hour = false,
          onToggleCompletion = {},
          onToggleAlarm = {},
          onEditClick = {},
          onDeleteClick = {},
          onTestAlarmClick = {},
          isFirst = true,
          isLast = false
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}

