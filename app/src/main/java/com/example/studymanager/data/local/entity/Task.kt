// data/local/entity/Task.kt
package com.example.studymanager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val courseId: Int,
    val dueDate: Date,
    val priority: Priority = Priority.MEDIUM,
    val isCompleted: Boolean = false,
    val createdAt: Date = Date()
)

enum class Priority {
    LOW, MEDIUM, HIGH
}