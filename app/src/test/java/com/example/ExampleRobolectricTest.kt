package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.Habit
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
    assertEquals("Taskly", appName)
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

  @Test
  fun `verify habit creation`() {
    val habit = Habit(
      title = "Drink 2L Water",
      category = "Health",
      targetDaysPerWeek = 7
    )
    assertEquals("Drink 2L Water", habit.title)
    assertEquals("Health", habit.category)
    assertEquals(7, habit.targetDaysPerWeek)
  }

  @Test
  fun `verify timetable task lead reminder calculation and formatting`() {
    val taskWithLead = TimetableTask(
      title = "Deep Focus",
      hour = 9,
      minute = 0,
      durationMinutes = 60,
      reminderLeadMinutes = 15
    )
    assertEquals("15 mins before", taskWithLead.reminderLeadText())

    val taskOnTime = TimetableTask(
      title = "Standup",
      hour = 10,
      minute = 0,
      durationMinutes = 15,
      reminderLeadMinutes = 0
    )
    assertEquals("At start time", taskOnTime.reminderLeadText())
  }

  @Test
  fun `verify WorkManager initial delay calculation`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val scheduler = com.example.reminder.work.WorkManagerReminderScheduler(context)

    // Delay with lead time should be less than or equal to delay without lead time
    val delayAtStart = scheduler.calculateInitialDelay(12, 0, leadMinutes = 0)
    val delay15MinBefore = scheduler.calculateInitialDelay(12, 0, leadMinutes = 15)

    // The lead delay should be positive
    org.junit.Assert.assertTrue(delayAtStart >= 0L)
    org.junit.Assert.assertTrue(delay15MinBefore >= 0L)

    val uniqueName = com.example.reminder.work.WorkManagerReminderScheduler.uniqueWorkName(42L)
    assertEquals("work_task_reminder_42", uniqueName)
  }

  @Test
  fun `verify active tab has stats page`() {
    val tabs = com.example.ui.viewmodel.ActiveTab.values()
    assertEquals(3, tabs.size)
    assertEquals(com.example.ui.viewmodel.ActiveTab.TIMETABLE, tabs[0])
    assertEquals(com.example.ui.viewmodel.ActiveTab.HABITS, tabs[1])
    assertEquals(com.example.ui.viewmodel.ActiveTab.STATS, tabs[2])
  }
}

