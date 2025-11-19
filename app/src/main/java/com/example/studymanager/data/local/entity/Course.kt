// data/local/entity/Course.kt
package com.example.studymanager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val code: String,
    val professor: String = "",
    val credits: Int = 3,
    val color: String = "#6200EE"
)