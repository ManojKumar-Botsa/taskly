package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.Habit
import com.example.data.model.HabitDailyCompletion
import com.example.data.model.TaskDailyCompletion
import com.example.data.model.TimetableTask

@Database(
    entities = [TimetableTask::class, TaskDailyCompletion::class, Habit::class, HabitDailyCompletion::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun timetableTaskDao(): TimetableTaskDao
    abstract fun taskCompletionDao(): TaskCompletionDao
    abstract fun habitDao(): HabitDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "timetable_routine_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
