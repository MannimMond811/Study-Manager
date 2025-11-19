// data/models/Models.kt

package com.example.studymanager.data.models

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State

// Data Models
data class Task(
    val id: Int = 0,
    val title: String = "",
    val priority: String = "Medium",
    val dueDate: String = "",
    val courseId: Int = 0,
    val isCompleted: Boolean = false
)

data class Course(
    val id: Int = 0,
    val name: String = "",
    val professor: String = "",
    val credits: Int = 0,
    val color: String = ""
)

data class StudySession(
    val id: Int = 0,
    val courseId: Int = 0,
    val duration: Int = 0,
    val date: String = ""
)

data class User(
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val enrollmentYear: String = ""
)

// ViewModel for State Management
class StudyManagerViewModel : ViewModel() {

    private val _tasks = mutableStateOf<List<Task>>(
        listOf(
            Task(1, "Complete Math Chapter 5", "High", "Tomorrow", 1, false),
            Task(2, "Biology Research", "Medium", "In 3 days", 2, false),
            Task(3, "Review Notes for Quiz", "High", "Tomorrow", 1, false)
        )
    )
    val tasks: State<List<Task>> = _tasks

    private val _courses = mutableStateOf<List<Course>>(
        listOf(
            Course(1, "Mathematics 101", "Prof. Smith", 3, "#64B5F6"),
            Course(2, "Biology 201", "Prof. Johnson", 4, "#81C784"),
            Course(3, "History 150", "Prof. Brown", 3, "#FFB74D"),
            Course(4, "Chemistry 301", "Prof. Davis", 4, "#E57373")
        )
    )
    val courses: State<List<Course>> = _courses

    private val _studySessions = mutableStateOf<List<StudySession>>(emptyList())
    val studySessions: State<List<StudySession>> = _studySessions

    private val _currentUser = mutableStateOf(
        User(1, "Lisa Anderson", "lisa@university.edu", "2024")
    )
    val currentUser: State<User> = _currentUser

    // Task operations
    fun addTask(task: Task) {
        _tasks.value = _tasks.value + task
    }

    fun completeTask(taskId: Int) {
        _tasks.value = _tasks.value.map {
            if (it.id == taskId) it.copy(isCompleted = true) else it
        }
    }

    fun deleteTask(taskId: Int) {
        _tasks.value = _tasks.value.filter { it.id != taskId }
    }

    // Course operations
    fun addCourse(course: Course) {
        _courses.value = _courses.value + course
    }

    // Study session operations
    fun addStudySession(session: StudySession) {
        _studySessions.value = _studySessions.value + session
    }

    fun getTotalStudyHours(): Float {
        return _studySessions.value.sumOf { it.duration } / 60f
    }

    fun getCompletionRate(): Float {
        val completed = _tasks.value.count { it.isCompleted }
        return if (_tasks.value.isEmpty()) 0f else (completed.toFloat() / _tasks.value.size) * 100f
    }
}