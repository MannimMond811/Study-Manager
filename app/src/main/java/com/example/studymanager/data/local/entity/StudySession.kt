// data/local/entity/StudySession.kt
package com.example.studymanager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "study_sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val courseId: Int,
    val duration: Int, // in minutes
    val date: Date = Date()
)