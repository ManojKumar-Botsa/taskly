package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.TimetableTask
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Daily Timetable", appName)
  }

  @Test
  fun `verify task time formatting`() {
    val task = TimetableTask(
      title = "Morning Workout",
      hour = 8,
      minute = 30,
      durationMinutes = 45
    )
    assertEquals("8:30 AM", task.formattedTime(false))
    assertEquals("08:30", task.formattedTime(true))
    assertEquals("9:15 AM", task.formattedEndTime(false))
  }
}

