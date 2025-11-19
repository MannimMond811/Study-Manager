// ui/screens/timer/TimerScreen.kt
package com.example.studymanager.ui.screens.timer

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    navController: NavController,
    studySessionViewModel: StudySessionViewModel = hiltViewModel(),
    courseViewModel: CourseViewModel = hiltViewModel()
) {
    val timerValue by studySessionViewModel.timerValue.collectAsState()
    val isRunning by studySessionViewModel.isTimerRunning.collectAsState()
    val courses by courseViewModel.courses.collectAsState()

    var selectedCourseId by remember { mutableStateOf<Int?>(null) }
    var expanded by remember { mutableStateOf(false) }
    val initialTime = 1500

    LaunchedEffect(isRunning) {
        while (isRunning && timerValue > 0) {
            delay(1000L)
            studySessionViewModel.updateTimerValue(timerValue - 1)
        }
        if (timerValue == 0 && isRunning) {
            studySessionViewModel.pauseTimer()
            selectedCourseId?.let { courseId ->
                studySessionViewModel.saveSession(courseId, initialTime / 60)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Study Timer") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Pomodoro Timer",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = formatTime(timerValue),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 60.sp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Course Selection
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = courses.find { it.id == selectedCourseId }?.name ?: "Select Course",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Course") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            courses.forEach { course ->
                                DropdownMenuItem(
                                    text = { Text(course.name) },
                                    onClick = {
                                        selectedCourseId = course.id
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        FloatingActionButton(
                            onClick = {
                                if (selectedCourseId != null) {
                                    if (isRunning) {
                                        studySessionViewModel.pauseTimer()
                                    } else {
                                        studySessionViewModel.startTimer()
                                    }
                                }
                            },
                            containerColor = MaterialTheme.colorScheme.primary
                        ) {
                            Icon(
                                imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isRunning) "Pause" else "Start"
                            )
                        }

                        FloatingActionButton(
                            onClick = { studySessionViewModel.resetTimer() },
                            containerColor = MaterialTheme.colorScheme.secondary
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset")
                        }
                    }

                    if (selectedCourseId == null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Please select a course to start",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

fun formatTime(seconds: Int): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", minutes, secs)
}