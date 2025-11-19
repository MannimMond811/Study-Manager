// MainActivity.kt
package com.example.studymanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studymanager.ui.theme.StudyManagerTheme
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.text.input.PasswordVisualTransformation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudyManagerTheme {
                StudyManagerApp()
            }
        }
    }
}

// Data classes
data class User(val name: String, val email: String, val password: String)
data class Task(val id: Int, val title: String, val priority: String, val dueDate: String)
data class Course(val id: Int, val name: String, val professor: String, val color: Color)

@Composable
fun StudyManagerApp() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var currentScreen by remember { mutableStateOf("login") }
    var currentUser by remember { mutableStateOf<User?>(null) }

    // User storage
    var users by remember { mutableStateOf(listOf<User>()) }

    // Task and Course storage
    var tasks by remember { mutableStateOf(listOf<Task>()) }
    var courses by remember { mutableStateOf(listOf<Course>()) }

    var selectedTab by remember { mutableStateOf(0) }
    var showDialog by remember { mutableStateOf(false) }
    var dialogMessage by remember { mutableStateOf("") }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Notification") },
            text = { Text(dialogMessage) },
            confirmButton = {
                Button(onClick = { showDialog = false }) {
                    Text("OK")
                }
            }
        )
    }

    if (!isLoggedIn) {
        if (currentScreen == "login") {
            LoginScreen(
                users = users,
                onLoginSuccess = { user ->
                    currentUser = user
                    isLoggedIn = true
                },
                onNavigateToRegister = { currentScreen = "register" },
                onShowMessage = { message ->
                    dialogMessage = message
                    showDialog = true
                }
            )
        } else {
            RegisterScreen(
                onRegisterSuccess = { user ->
                    users = users + user
                    dialogMessage = "Registration successful! Please login."
                    showDialog = true
                    currentScreen = "login"
                },
                onNavigateToLogin = { currentScreen = "login" },
                onShowMessage = { message ->
                    dialogMessage = message
                    showDialog = true
                }
            )
        }
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, "Dashboard") },
                        label = { Text("Dashboard") },
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.DateRange, "Tasks") },
                        label = { Text("Tasks") },
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.School, "Courses") },
                        label = { Text("Courses") },
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Timer, "Timer") },
                        label = { Text("Timer") },
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, "Profile") },
                        label = { Text("Profile") },
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 }
                    )
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when (selectedTab) {
                    0 -> DashboardScreen(
                        userName = currentUser?.name ?: "User",
                        tasks = tasks,
                        courses = courses,
                        onShowMessage = { message ->
                            dialogMessage = message
                            showDialog = true
                        }
                    )
                    1 -> TasksScreen(
                        tasks = tasks,
                        onAddTask = { task -> tasks = tasks + task },
                        onDeleteTask = { taskId -> tasks = tasks.filter { it.id != taskId } },
                        onShowMessage = { message ->
                            dialogMessage = message
                            showDialog = true
                        }
                    )
                    2 -> CoursesScreen(
                        courses = courses,
                        onAddCourse = { course -> courses = courses + course },
                        onDeleteCourse = { courseId -> courses = courses.filter { it.id != courseId } },
                        onShowMessage = { message ->
                            dialogMessage = message
                            showDialog = true
                        }
                    )
                    3 -> TimerScreen { message ->
                        dialogMessage = message
                        showDialog = true
                    }
                    4 -> ProfileScreen(
                        user = currentUser,
                        tasks = tasks,
                        onLogout = {
                            isLoggedIn = false
                            currentUser = null
                            selectedTab = 0
                        },
                        onShowMessage = { message ->
                            dialogMessage = message
                            showDialog = true
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LoginScreen(
    users: List<User>,
    onLoginSuccess: (User) -> Unit,
    onNavigateToRegister: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("📚 Study Manager", fontSize = 32.sp, modifier = Modifier.padding(bottom = 48.dp))

        Text("Login", fontSize = 24.sp, modifier = Modifier.padding(bottom = 24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
        )

        Button(
            onClick = {
                val user = users.find { it.email == email && it.password == password }
                if (user != null) {
                    onLoginSuccess(user)
                } else {
                    onShowMessage("Invalid email or password")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login")
        }

        TextButton(onClick = onNavigateToRegister) {
            Text("Don't have an account? Register")
        }
    }
}

@Composable
fun RegisterScreen(
    onRegisterSuccess: (User) -> Unit,
    onNavigateToLogin: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("📚 Study Manager", fontSize = 32.sp, modifier = Modifier.padding(bottom = 48.dp))

        Text("Register", fontSize = 24.sp, modifier = Modifier.padding(bottom = 24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
        )

        Button(
            onClick = {
                when {
                    name.isBlank() || email.isBlank() || password.isBlank() -> {
                        onShowMessage("Please fill all fields")
                    }
                    password != confirmPassword -> {
                        onShowMessage("Passwords do not match")
                    }
                    else -> {
                        onRegisterSuccess(User(name, email, password))
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Register")
        }

        TextButton(onClick = onNavigateToLogin) {
            Text("Already have an account? Login")
        }
    }
}

@Composable
fun DashboardScreen(
    userName: String,
    tasks: List<Task>,
    courses: List<Course>,
    onShowMessage: (String) -> Unit
) {
    val motivationalQuotes = listOf(
        "Success is the sum of small efforts repeated day in and day out. - Robert Collier",
        "The expert in anything was once a beginner. - Helen Hayes",
        "Education is not preparation for life; education is life itself. - John Dewey",
        "The beautiful thing about learning is that no one can take it away from you. - B.B. King",
        "Don't watch the clock; do what it does. Keep going. - Sam Levenson",
        "You don't have to be great to start, but you have to start to be great. - Zig Ziglar",
        "Success is not final, failure is not fatal: it is the courage to continue that counts. - Winston Churchill",
        "Believe you can and you're halfway there. - Theodore Roosevelt"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "Welcome back, $userName! 👋",
            fontSize = 24.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("📊 Today's Overview", fontSize = 16.sp)
                Text("Tasks: ${tasks.count()}", modifier = Modifier.padding(top = 8.dp))
                Text("Study Time: 2.5 hours", modifier = Modifier.padding(top = 4.dp))
                Text("Courses: ${courses.size} active", modifier = Modifier.padding(top = 4.dp))
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("🎯 Upcoming Deadlines", fontSize = 16.sp)
                if (tasks.isEmpty()) {
                    Text("No upcoming tasks", modifier = Modifier.padding(top = 8.dp))
                } else {
                    tasks.take(3).forEach { task ->
                        Text("• ${task.title} - Due ${task.dueDate}", modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }

        Button(
            onClick = {
                onShowMessage(motivationalQuotes.random())
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Get Motivated ✨")
        }
    }
}

@Composable
fun TasksScreen(
    tasks: List<Task>,
    onAddTask: (Task) -> Unit,
    onDeleteTask: (Int) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onAddTask = { title, priority, dueDate ->
                val newTask = Task(
                    id = (tasks.maxOfOrNull { it.id } ?: 0) + 1,
                    title = title,
                    priority = priority,
                    dueDate = dueDate
                )
                onAddTask(newTask)
                showAddDialog = false
                onShowMessage("Task added successfully!")
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("📋 My Tasks", fontSize = 24.sp, modifier = Modifier.padding(bottom = 16.dp))

        if (tasks.isEmpty()) {
            Text("No tasks yet. Add your first task!", modifier = Modifier.padding(bottom = 16.dp))
        } else {
            tasks.forEach { task ->
                TaskCard(
                    task = task,
                    onComplete = { onShowMessage("Task '${task.title}' completed!") },
                    onDelete = { onDeleteTask(task.id) }
                )
            }
        }

        Button(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Text("+ Add New Task")
        }
    }
}

@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onAddTask: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    var dueDate by remember { mutableStateOf("") }
    var showPriorityMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Task") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )

                // Priority Dropdown using Button and DropdownMenu
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    OutlinedButton(
                        onClick = { showPriorityMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Priority: $priority")
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, "dropdown")
                    }
                    DropdownMenu(
                        expanded = showPriorityMenu,
                        onDismissRequest = { showPriorityMenu = false }
                    ) {
                        listOf("High", "Medium", "Low").forEach { priorityOption ->
                            DropdownMenuItem(
                                text = { Text(priorityOption) },
                                onClick = {
                                    priority = priorityOption
                                    showPriorityMenu = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Due Date (e.g., Tomorrow)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAddTask(title, priority, dueDate.ifBlank { "No date" })
                    }
                }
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

@Composable
fun TaskCard(task: Task, onComplete: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(task.title, fontSize = 14.sp)
                Row(modifier = Modifier.padding(top = 4.dp)) {
                    Text(
                        "Priority: ${task.priority}",
                        fontSize = 12.sp,
                        modifier = Modifier
                            .background(
                                if (task.priority == "High") Color(0xFFFFCDD2) else Color(0xFFFFF9C4),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                            )
                            .padding(4.dp)
                    )
                    Text(
                        "Due: ${task.dueDate}",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
            IconButton(onClick = onComplete) {
                Icon(Icons.Default.Check, "Complete", tint = Color(0xFF4CAF50))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFF44336))
            }
        }
    }
}

@Composable
fun CoursesScreen(
    courses: List<Course>,
    onAddCourse: (Course) -> Unit,
    onDeleteCourse: (Int) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AddCourseDialog(
            onDismiss = { showAddDialog = false },
            onAddCourse = { name, professor ->
                val colors = listOf(
                    Color(0xFF64B5F6), Color(0xFF81C784),
                    Color(0xFFFFB74D), Color(0xFFE57373),
                    Color(0xFFBA68C8), Color(0xFF4DB6AC)
                )
                val newCourse = Course(
                    id = (courses.maxOfOrNull { it.id } ?: 0) + 1,
                    name = name,
                    professor = professor,
                    color = colors.random()
                )
                onAddCourse(newCourse)
                showAddDialog = false
                onShowMessage("Course added successfully!")
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("📚 My Courses", fontSize = 24.sp, modifier = Modifier.padding(bottom = 16.dp))

        if (courses.isEmpty()) {
            Text("No courses yet. Add your first course!", modifier = Modifier.padding(bottom = 16.dp))
        } else {
            courses.forEach { course ->
                CourseCard(
                    course = course,
                    onDelete = { onDeleteCourse(course.id) }
                )
            }
        }

        Button(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Text("+ Add New Course")
        }
    }
}

@Composable
fun AddCourseDialog(
    onDismiss: () -> Unit,
    onAddCourse: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var professor by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Course") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Course Name") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = professor,
                    onValueChange = { professor = it },
                    label = { Text("Professor Name") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && professor.isNotBlank()) {
                        onAddCourse(name, professor)
                    }
                }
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

@Composable
fun CourseCard(course: Course, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .background(course.color.copy(alpha = 0.2f)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(course.color, shape = androidx.compose.foundation.shape.CircleShape)
            )
            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(course.name, fontSize = 14.sp)
                Text(course.professor, fontSize = 12.sp, color = Color.Gray)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFF44336))
            }
        }
    }
}

@Composable
fun TimerScreen(onShowMessage: (String) -> Unit) {
    var timeLeft by remember { mutableStateOf(25 * 60) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        while (isRunning && timeLeft > 0) {
            kotlinx.coroutines.delay(1000)
            timeLeft--
            if (timeLeft == 0) {
                isRunning = false
                onShowMessage("🎉 Study session completed! Great work!")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("⏱️ Pomodoro Timer", fontSize = 24.sp, modifier = Modifier.padding(bottom = 24.dp))

        Text(
            String.format("%02d:%02d", timeLeft / 60, timeLeft % 60),
            fontSize = 64.sp,
            modifier = Modifier.padding(32.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(onClick = { isRunning = !isRunning }) {
                Text(if (isRunning) "Pause" else "Start")
            }
            Button(
                onClick = {
                    timeLeft = 25 * 60
                    isRunning = false
                    onShowMessage("Timer reset to 25 minutes")
                },
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text("Reset")
            }
        }

        Text("Focus mode active", fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun ProfileScreen(
    user: User?,
    tasks: List<Task>,
    onLogout: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("👤 Profile", fontSize = 24.sp, modifier = Modifier.padding(bottom = 16.dp))

        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(user?.name ?: "User", fontSize = 18.sp)
                Text("College Student", fontSize = 12.sp, color = Color.Gray)
                Text(user?.email ?: "", fontSize = 12.sp, color = Color.Gray)
            }
        }

        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("📈 Statistics", fontSize = 16.sp)
                Text("Total Tasks: ${tasks.size}", modifier = Modifier.padding(top = 8.dp))
                Text("Courses Enrolled: 0", modifier = Modifier.padding(top = 4.dp))
                Text("Study Hours This Week: 15.5", modifier = Modifier.padding(top = 4.dp))
            }
        }

        Button(
            onClick = { onShowMessage("Settings dialog opened") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("⚙️ Settings")
        }

        Button(
            onClick = {
                onLogout()
                onShowMessage("Logged out successfully")
            },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
        ) {
            Text("Logout")
        }
    }
}