// ui/screens/dashboard/DashboardScreen.kt
package com.example.studymanager.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.studymanager.ui.components.TaskCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    dashboardViewModel: DashboardViewModel = hiltViewModel(),
    taskViewModel: TaskViewModel = hiltViewModel(),
    courseViewModel: CourseViewModel = hiltViewModel(),
    studySessionViewModel: StudySessionViewModel = hiltViewModel()
) {
    val quote by dashboardViewModel.quote.collectAsState()
    val isLoadingQuote by dashboardViewModel.isLoadingQuote.collectAsState()
    val upcomingTasks by taskViewModel.upcomingTasks.collectAsState()
    val courses by courseViewModel.courses.collectAsState()
    val totalStudyTime by studySessionViewModel.totalStudyTime.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard") },
                actions = {
                    IconButton(
                        onClick = { dashboardViewModel.fetchNewQuote() },
                        enabled = !isLoadingQuote
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh Quote")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Quote Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        if (isLoadingQuote) {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        } else if (quote != null) {
                            Text(
                                text = "\"${quote?.text}\"",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "- ${quote?.author}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            Text("Tap refresh to load a motivational quote")
                        }
                    }
                }
            }

            // Stats Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Study Stats",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Total Study Time: ${totalStudyTime} minutes")
                        Text("Active Courses: ${courses.size}")
                        Text("Pending Tasks: ${upcomingTasks.size}")
                    }
                }
            }

            // Upcoming Tasks
            item {
                Text(
                    text = "Upcoming Tasks",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            items(upcomingTasks) { task ->
                val course = courses.find { it.id == task.courseId }
                if (course != null) {
                    TaskCard(
                        task = task,
                        courseName = course.name,
                        courseColor = androidx.compose.ui.graphics.Color(
                            android.graphics.Color.parseColor(course.color)
                        ),
                        onToggleComplete = { taskViewModel.toggleTaskCompletion(task) },
                        onDelete = { taskViewModel.deleteTask(task) }
                    )
                }
            }
        }
    }
}