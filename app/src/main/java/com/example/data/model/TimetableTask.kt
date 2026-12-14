package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Locale

@Entity(tableName = "timetable_tasks")
data class TimetableTask(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val hour: Int, // 0 - 23
    val minute: Int, // 0 - 59
    val durationMinutes: Int = 30,
    val category: String = "Routine", // Work, Study, Health, Personal, Routine, Rest, Other
    val colorHex: Long = 0xFF6366F1, // ARGB Long
    val iconName: String = "alarm", // fitness, book, computer, restaurant, bed, alarm, coffee, checklist, music, water
    val isEnabled: Boolean = true, // Daily alarm active
    val repeatEveryDay: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val reminderLeadMinutes: Int = 0 // 0 = at task start time, 5, 10, 15, 30 min before
) {
    /**
     * Formats reminder lead offset, e.g. "At time", "5m before", "10m before"
     */
    fun reminderLeadText(): String {
        return when (reminderLeadMinutes) {
            0 -> "At start time"
            5 -> "5 mins before"
            10 -> "10 mins before"
            15 -> "15 mins before"
            30 -> "30 mins before"
            else -> "${reminderLeadMinutes}m before"
        }
    }
    /**
     * Formats 24h hour and minute to readable AM/PM string, e.g. "08:30 AM" or "07:00 PM"
     */
    fun formattedTime(is24Hour: Boolean = false): String {
        return if (is24Hour) {
            String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
        } else {
            val period = if (hour >= 12) "PM" else "AM"
            val displayHour = when (hour % 12) {
                0 -> 12
                else -> hour % 12
            }
            String.format(Locale.getDefault(), "%d:%02d %s", displayHour, minute, period)
        }
    }

    /**
     * Formats end time based on start time + duration
     */
    fun formattedEndTime(is24Hour: Boolean = false): String {
        val totalMinutes = hour * 60 + minute + durationMinutes
        val endHour = (totalMinutes / 60) % 24
        val endMinute = totalMinutes % 60
        return if (is24Hour) {
            String.format(Locale.getDefault(), "%02d:%02d", endHour, endMinute)
        } else {
            val period = if (endHour >= 12) "PM" else "AM"
            val displayHour = when (endHour % 12) {
                0 -> 12
                else -> endHour % 12
            }
            String.format(Locale.getDefault(), "%d:%02d %s", displayHour, endMinute, period)
        }
    }

    /**
     * Minutes from start of the day (0 to 1439) for precise sorting and active time checking
     */
    val minutesFromMidnight: Int
        get() = hour * 60 + minute
}
