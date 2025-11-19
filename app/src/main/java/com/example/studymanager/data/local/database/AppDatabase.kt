// data/local/database/AppDatabase.kt
package com.example.studymanager.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.studymanager.data.local.Converters
import com.example.studymanager.data.local.dao.*
import com.example.studymanager.data.local.entity.*

@Database(
    entities = [Task::class, Course::class, StudySession::class, Quote::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun courseDao(): CourseDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun quoteDao(): QuoteDao
}