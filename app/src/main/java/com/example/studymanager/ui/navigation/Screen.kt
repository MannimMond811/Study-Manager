// ui/navigation/Screen.kt
package com.example.studymanager.ui.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Tasks : Screen("tasks")
    object Courses : Screen("courses")
    object Timer : Screen("timer")
    object AddTask : Screen("add_task")
    object AddCourse : Screen("add_course")
}