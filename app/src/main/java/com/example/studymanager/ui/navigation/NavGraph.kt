// ui/navigation/NavGraph.kt
package com.example.studymanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.studymanager.ui.screens.courses.CoursesScreen
import com.example.studymanager.ui.screens.dashboard.DashboardScreen
import com.example.studymanager.ui.screens.tasks.TasksScreen
import com.example.studymanager.ui.screens.timer.TimerScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController = navController)
        }
        composable(Screen.Tasks.route) {
            TasksScreen(navController = navController)
        }
        composable(Screen.Courses.route) {
            CoursesScreen(navController = navController)
        }
        composable(Screen.Timer.route) {
            TimerScreen(navController = navController)
        }
    }
}