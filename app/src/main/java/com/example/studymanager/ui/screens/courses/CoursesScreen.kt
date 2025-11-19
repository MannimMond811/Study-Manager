// ui/screens/courses/CoursesScreen.kt
package com.example.studymanager.ui.screens.courses

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.studymanager.data.local.entity.Course
import com.example.studymanager.ui.components.CourseCard
import com.example.studymanager.ui.theme.courseColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoursesScreen(
    navController: NavController,
    courseViewModel: CourseViewModel = hiltViewModel()
) {
    val courses by courseViewModel.courses.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Courses") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Course")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(courses) { course ->
                CourseCard(
                    course = course,
                    onDelete = { courseViewModel.deleteCourse(course) }
                )
            }
        }

        if (showAddDialog) {
            AddCourseDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { course ->
                    courseViewModel.addCourse(course)
                    showAddDialog = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCourseDialog(
    onDismiss: () -> Unit,
    onConfirm: (Course) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var professor by remember { mutableStateOf("") }
    var credits by remember { mutableStateOf("3") }
    var selectedColorIndex by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Course") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Course Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Course Code") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = professor,
                    onValueChange = { professor = it },
                    label = { Text("Professor (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = credits,
                    onValueChange = { credits = it.filter { char -> char.isDigit() } },
                    label = { Text("Credits") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Select Color:", style = MaterialTheme.typography.labelMedium)

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    courseColors.forEachIndexed { index, color ->
                        FilterChip(
                            selected = selectedColorIndex == index,
                            onClick = { selectedColorIndex = index },
                            label = { Text("") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = color
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank() && code.isNotBlank()) {
                        onConfirm(
                            Course(
                                name = name,
                                code = code,
                                professor = professor,
                                credits = credits.toIntOrNull() ?: 3,
                                color = String.format("#%06X", 0xFFFFFF and courseColors[selectedColorIndex].hashCode())
                            )
                        )
                    }
                },
                enabled = name.isNotBlank() && code.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}