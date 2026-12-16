package com.studytracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.studytracker.data.Priority
import com.studytracker.data.StudyTask
import com.studytracker.data.Subject
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.TemporalAdjusters
import java.time.DayOfWeek

private val Ink = Color(0xFF172B4D)
private val Teal = Color(0xFF176B61)
private val Canvas = Color(0xFFF5F7F6)
private val Muted = Color(0xFF687779)
private val BottomItems = listOf(
    PlannerDestination("home", "Today", Icons.Filled.Home),
    PlannerDestination("tasks", "Tasks", Icons.Filled.EventNote),
    PlannerDestination("subjects", "Subjects", Icons.Filled.MenuBook),
    PlannerDestination("week", "Week", Icons.Filled.CalendarMonth),
    PlannerDestination("settings", "Settings", Icons.Filled.Settings),
)

private data class PlannerDestination(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PlannerTheme {
                val plannerViewModel: PlannerViewModel = viewModel()
                StudyPlannerApp(plannerViewModel)
            }
        }
    }
}

@Composable
private fun PlannerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Teal,
            onPrimary = Color.White,
            secondary = Color(0xFFE5A94F),
            background = Canvas,
            surface = Color.White,
            onSurface = Ink,
            onBackground = Ink,
        ),
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudyPlannerApp(viewModel: PlannerViewModel) {
    val navController = rememberNavController()
    val tasks by viewModel.tasks.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "home"
    var editingTask by remember { mutableStateOf<StudyTask?>(null) }
    var taskDialogVisible by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Canvas,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = when (currentRoute) {
                                "home" -> "Study planner"
                                "tasks" -> "My tasks"
                                "subjects" -> "My subjects"
                                "week" -> "Your week"
                                else -> "Settings"
                            },
                            fontWeight = FontWeight.Bold,
                        )
                        if (currentRoute == "home") {
                            Text("A little progress adds up", style = MaterialTheme.typography.labelMedium, color = Muted)
                        }
                    }
                },
                actions = {
                    if (currentRoute == "home" || currentRoute == "tasks") {
                        IconButton(onClick = {
                            editingTask = null
                            taskDialogVisible = true
                        }) {
                            Icon(Icons.Filled.Add, contentDescription = "Add study task")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Canvas),
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                BottomItems.forEach { item ->
                    val selected = backStack?.destination?.hierarchy?.any { it.route == item.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                    )
                }
            }
        },
        floatingActionButton = {
            if (currentRoute == "tasks" && tasks.isEmpty()) {
                FloatingActionButton(onClick = {
                    editingTask = null
                    taskDialogVisible = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Add first study task")
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding),
        ) {
            composable("home") {
                DashboardScreen(
                    tasks = tasks,
                    subjects = subjects,
                    onToggle = viewModel::toggleTask,
                    onEdit = { editingTask = it; taskDialogVisible = true },
                    onSeeAll = { navController.navigate("tasks") },
                )
            }
            composable("tasks") {
                TaskListScreen(
                    tasks = tasks,
                    subjects = subjects,
                    onToggle = viewModel::toggleTask,
                    onEdit = { editingTask = it; taskDialogVisible = true },
                    onDelete = viewModel::deleteTask,
                    onAdd = { editingTask = null; taskDialogVisible = true },
                )
            }
            composable("subjects") {
                SubjectListScreen(
                    subjects = subjects,
                    onSave = viewModel::saveSubject,
                    onDelete = viewModel::deleteSubject,
                )
            }
            composable("week") {
                WeekScreen(
                    tasks = tasks,
                    subjects = subjects,
                    onToggle = viewModel::toggleTask,
                    onEdit = { editingTask = it; taskDialogVisible = true },
                )
            }
            composable("settings") {
                SettingsScreen(
                    viewModel = viewModel,
                )
            }
        }
    }

    if (taskDialogVisible) {
        TaskEditorDialog(
            task = editingTask,
            subjects = subjects,
            onDismiss = { taskDialogVisible = false },
            onSave = {
                viewModel.saveTask(it)
                taskDialogVisible = false
            },
            onDelete = editingTask?.let { taskToDelete ->
                {
                    viewModel.deleteTask(taskToDelete)
                    taskDialogVisible = false
                }
            },
        )
    }
}

@Composable
private fun DashboardScreen(
    tasks: List<StudyTask>,
    subjects: List<Subject>,
    onToggle: (StudyTask) -> Unit,
    onEdit: (StudyTask) -> Unit,
    onSeeAll: () -> Unit,
) {
    val today = LocalDate.now().toEpochDay()
    val todaysTasks = tasks.filter { it.dateEpochDay == today }
    val upcomingTasks = tasks.filter { it.dateEpochDay > today && !it.isCompleted }.take(3)
    val completedCount = todaysTasks.count { it.isCompleted }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Teal),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(LocalDate.now().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)), color = Color.White.copy(alpha = 0.8f))
                    Text("Make today count.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        text = if (todaysTasks.isEmpty()) "Add a study task to get started."
                        else "$completedCount of ${todaysTasks.size} tasks completed today",
                        color = Color.White,
                    )
                }
            }
        }
        item {
            SectionHeading("Today's focus", if (todaysTasks.isNotEmpty()) "$completedCount/${todaysTasks.size}" else null)
        }
        if (todaysTasks.isEmpty()) {
            item { EmptyCard("Nothing planned for today", "Enjoy the breathing room or add a new task.") }
        } else {
            items(todaysTasks, key = { it.id }) { task ->
                TaskCard(task, subjects, onToggle, onEdit)
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                SectionHeading("Coming up", null)
                TextButton(onClick = onSeeAll) { Text("All tasks") }
            }
        }
        if (upcomingTasks.isEmpty()) {
            item { EmptyCard("You're all caught up", "Your next study session will show up here.") }
        } else {
            items(upcomingTasks, key = { "upcoming-${it.id}" }) { task ->
                TaskCard(task, subjects, onToggle, onEdit, showDate = true)
            }
        }
    }
}

@Composable
private fun TaskListScreen(
    tasks: List<StudyTask>,
    subjects: List<Subject>,
    onToggle: (StudyTask) -> Unit,
    onEdit: (StudyTask) -> Unit,
    onDelete: (StudyTask) -> Unit,
    onAdd: () -> Unit,
) {
    if (tasks.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            EmptyCard("Your study list is clear", "Create a task to plan your next focused session.")
            Spacer(Modifier.height(12.dp))
            Button(onClick = onAdd) { Icon(Icons.Filled.Add, contentDescription = null); Text("  Add a task") }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(tasks, key = { it.id }) { task ->
                TaskCard(task, subjects, onToggle, onEdit, onDelete, showDate = true)
            }
        }
    }
}

@Composable
private fun TaskCard(
    task: StudyTask,
    subjects: List<Subject>,
    onToggle: (StudyTask) -> Unit,
    onEdit: (StudyTask) -> Unit,
    onDelete: ((StudyTask) -> Unit)? = null,
    showDate: Boolean = false,
) {
    val subject = subjects.firstOrNull { it.id == task.subjectId }
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onEdit(task) },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onToggle(task) }) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = if (task.isCompleted) "Mark incomplete" else "Mark complete",
                    tint = if (task.isCompleted) Teal else Muted,
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    task.title,
                    fontWeight = FontWeight.SemiBold,
                    color = if (task.isCompleted) Muted else Ink,
                    style = MaterialTheme.typography.titleMedium,
                )
                val details = buildList {
                    add("${task.durationMinutes} min")
                    if (subject != null) add(subject.name)
                    if (showDate) add(LocalDate.ofEpochDay(task.dateEpochDay).format(DateTimeFormatter.ofPattern("EEE, MMM d")))
                }
                Text(details.joinToString("  •  "), style = MaterialTheme.typography.bodySmall, color = Muted)
                Text(
                    task.priority.name.lowercase().replaceFirstChar { it.uppercase() } + " priority",
                    style = MaterialTheme.typography.labelSmall,
                    color = when (task.priority) {
                        Priority.HIGH -> Color(0xFFC6534B)
                        Priority.MEDIUM -> Color(0xFFB87924)
                        Priority.LOW -> Teal
                    },
                )
            }
            if (onDelete != null) {
                IconButton(onClick = { onDelete(task) }) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete ${task.title}", tint = Muted)
                }
            } else {
                IconButton(onClick = { onEdit(task) }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit ${task.title}", tint = Muted)
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, trailing: String?) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (trailing != null) Text(trailing, color = Teal, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun EmptyCard(title: String, message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(message, color = Muted, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun SubjectListScreen(
    subjects: List<Subject>,
    onSave: (Subject) -> Unit,
    onDelete: (Subject) -> Unit,
) {
    var editedSubject by remember { mutableStateOf<Subject?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Button(
            onClick = { editedSubject = null; showDialog = true },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text("  Add subject")
        }
        if (subjects.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                EmptyCard("No subjects yet", "Add subjects like Biology or History to organize your sessions.")
            }
        } else {
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(subjects, key = { it.id }) { subject ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(12.dp).clip(CircleShape),
                            ) {
                                androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                                    drawCircle(Color(subject.color.toInt()))
                                }
                            }
                            Text(subject.name, modifier = Modifier.weight(1f).padding(start = 12.dp), fontWeight = FontWeight.SemiBold)
                            IconButton(onClick = { editedSubject = subject; showDialog = true }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit ${subject.name}", tint = Muted)
                            }
                            IconButton(onClick = { onDelete(subject) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete ${subject.name}", tint = Muted)
                            }
                        }
                    }
                }
            }
        }
    }
    if (showDialog) {
        SubjectEditorDialog(
            subject = editedSubject,
            onDismiss = { showDialog = false },
            onSave = { onSave(it); showDialog = false },
        )
    }
}

@Composable
private fun SubjectEditorDialog(
    subject: Subject?,
    onDismiss: () -> Unit,
    onSave: (Subject) -> Unit,
) {
    var name by remember(subject) { mutableStateOf(subject?.name.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (subject == null) "New subject" else "Edit subject") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Subject name") },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onSave((subject ?: Subject(name = name.trim())).copy(name = name.trim())) },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun WeekScreen(
    tasks: List<StudyTask>,
    subjects: List<Subject>,
    onToggle: (StudyTask) -> Unit,
    onEdit: (StudyTask) -> Unit,
) {
    val today = LocalDate.now()
    var weekOffset by remember { mutableLongStateOf(0L) }
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusWeeks(weekOffset)
    var selectedDay by remember(monday) { mutableStateOf(today.coerceIn(monday, monday.plusDays(6))) }
    val weekDates = (0L..6L).map(monday::plusDays)
    val dayTasks = tasks.filter { it.dateEpochDay == selectedDay.toEpochDay() }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { weekOffset -= 1 }) { Text("‹", style = MaterialTheme.typography.headlineMedium) }
            Text(
                "${monday.format(DateTimeFormatter.ofPattern("MMM d"))} – ${monday.plusDays(6).format(DateTimeFormatter.ofPattern("MMM d"))}",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.SemiBold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            IconButton(onClick = { weekOffset += 1 }) { Text("›", style = MaterialTheme.typography.headlineMedium) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            weekDates.forEach { date ->
                val selected = date == selectedDay
                val count = tasks.count { it.dateEpochDay == date.toEpochDay() }
                Column(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                        .clickable { selectedDay = date }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        date.format(DateTimeFormatter.ofPattern("EEE")),
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = CircleShape,
                        color = if (selected) Teal else Color.Transparent,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                date.dayOfMonth.toString(),
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else Ink,
                            )
                        }
                    }
                    if (selected) {
                        androidx.compose.foundation.Canvas(Modifier.size(5.dp)) { drawCircle(Color.White) }
                    } else if (count > 0) {
                        androidx.compose.foundation.Canvas(Modifier.size(5.dp)) { drawCircle(Muted) }
                    } else {
                        Spacer(Modifier.size(5.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(selectedDay.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        if (dayTasks.isEmpty()) {
            EmptyCard("A clear day", "No sessions planned for this date.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(dayTasks, key = { "week-${it.id}" }) { task ->
                    TaskCard(task, subjects, onToggle, onEdit)
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(viewModel: PlannerViewModel) {
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Preferences", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Study reminders", fontWeight = FontWeight.SemiBold)
                    Text(
                        if (notificationsEnabled) "Reminder preference is on; notifications aren't scheduled in this MVP."
                        else "Reminder preference is saved on this device.",
                        color = Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = viewModel::setNotificationsEnabled,
                )
            }
        }
        Text("Your subjects and study tasks stay on this device.", color = Muted, style = MaterialTheme.typography.bodyMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskEditorDialog(
    task: StudyTask?,
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onSave: (StudyTask) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var title by remember(task) { mutableStateOf(task?.title.orEmpty()) }
    var subjectId by remember(task) { mutableStateOf(task?.subjectId) }
    var date by remember(task) { mutableStateOf(LocalDate.ofEpochDay(task?.dateEpochDay ?: LocalDate.now().toEpochDay())) }
    var duration by remember(task) { mutableStateOf((task?.durationMinutes ?: 45).toString()) }
    var priority by remember(task) { mutableStateOf(task?.priority ?: Priority.MEDIUM) }
    var isCompleted by remember(task) { mutableStateOf(task?.isCompleted ?: false) }
    var subjectMenuExpanded by remember { mutableStateOf(false) }
    var priorityMenuExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var validationMessage by remember { mutableStateOf<String?>(null) }
    val datePickerState = androidx.compose.material3.rememberDatePickerState(
        initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (task == null) "Plan a study session" else "Edit study session") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; validationMessage = null },
                    label = { Text("Task title") },
                    placeholder = { Text("e.g. Review chapter 4") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Box {
                    OutlinedButton(onClick = { subjectMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(subjects.firstOrNull { it.id == subjectId }?.name ?: "Choose a subject")
                    }
                    DropdownMenu(expanded = subjectMenuExpanded, onDismissRequest = { subjectMenuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("No subject") },
                            onClick = { subjectId = null; subjectMenuExpanded = false },
                        )
                        subjects.forEach { subject ->
                            DropdownMenuItem(
                                text = { Text(subject.name) },
                                onClick = { subjectId = subject.id; subjectMenuExpanded = false },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = date.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")),
                    onValueChange = {},
                    label = { Text("Study date") },
                    readOnly = true,
                    trailingIcon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true },
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter(Char::isDigit) },
                    label = { Text("Duration (minutes)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Box {
                    OutlinedButton(onClick = { priorityMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Priority · ${priority.name.lowercase().replaceFirstChar { it.uppercase() }}")
                    }
                    DropdownMenu(expanded = priorityMenuExpanded, onDismissRequest = { priorityMenuExpanded = false }) {
                        Priority.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.name.lowercase().replaceFirstChar { it.uppercase() }) },
                                onClick = { priority = option; priorityMenuExpanded = false },
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isCompleted, onCheckedChange = { isCompleted = it })
                    Text("Already completed")
                }
                if (validationMessage != null) {
                    Text(validationMessage.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val minutes = duration.toIntOrNull()
                if (title.isBlank()) {
                    validationMessage = "Add a title for this study task."
                } else if (minutes == null || minutes !in 1..1440) {
                    validationMessage = "Duration must be between 1 and 1440 minutes."
                } else {
                    onSave(
                        StudyTask(
                            id = task?.id ?: 0,
                            title = title.trim(),
                            subjectId = subjectId,
                            dateEpochDay = date.toEpochDay(),
                            durationMinutes = minutes,
                            priority = priority,
                            isCompleted = isCompleted,
                        ),
                    )
                }
            }) { Text("Save task") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = onDelete) { Text("Delete") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("Select") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
