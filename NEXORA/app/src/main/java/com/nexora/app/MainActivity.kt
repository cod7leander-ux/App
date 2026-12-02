package com.nexora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable private fun night() = LocalNexoraPalette.current.background
@Composable private fun panel() = LocalNexoraPalette.current.surface
@Composable private fun violet() = LocalNexoraPalette.current.accent
@Composable private fun lilac() = LocalNexoraPalette.current.accentSoft
@Composable private fun muted() = LocalNexoraPalette.current.muted
@Composable private fun white() = LocalNexoraPalette.current.text
private const val PREFS_NAME = "nexora_local_data"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 8, 17)
        window.navigationBarColor = android.graphics.Color.rgb(9, 8, 17)
        setContent { NexoraApp() }
    }
}

@Composable
private fun NexoraApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE) }
    val database = remember { NexoraDatabase.getInstance(context) }
    val repository = remember(database) { TaskRepository(database.taskDao()) }
    val tasks by repository.observeTasks().collectAsStateWithLifecycle(initialValue = emptyList())
    val goals by database.goalDao().observeAll().collectAsStateWithLifecycle(initialValue = emptyList())
    val habits by database.habitDao().observeActive().collectAsStateWithLifecycle(initialValue = emptyList())
    val projects by database.workspaceDao().observeProjects().collectAsStateWithLifecycle(initialValue = emptyList())
    val events by database.workspaceDao().observeEvents().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    val settingsPrefs = remember { context.getSharedPreferences("nexora_settings", android.content.Context.MODE_PRIVATE) }
    var themeMode by remember { mutableStateOf(settingsPrefs.getString("theme", "Dark") ?: "Dark") }
    var appLanguage by remember { mutableStateOf(settingsPrefs.getString("language", "English") ?: "English") }
    val useDark = themeMode == "Dark" || (themeMode == "System" && isSystemInDarkTheme())
    var selected by remember { mutableStateOf("Home") }
    var showAddTask by remember { mutableStateOf(false) }

    LaunchedEffect(repository) {
        repository.importLegacyTasksOnce(prefs)
    }

    val completed = tasks.count { it.done }
    val progress = if (tasks.isEmpty()) 0f else completed.toFloat() / tasks.size
    NexoraPaletteProvider(dark = useDark) {
        val palette = LocalNexoraPalette.current
        CompositionLocalProvider(LocalLayoutDirection provides if (appLanguage == "فارسی") LayoutDirection.Rtl else LayoutDirection.Ltr) {
        MaterialTheme(colorScheme = if (useDark) darkColorScheme(background = palette.background, surface = palette.surface, primary = palette.accent, onBackground = palette.text, onSurface = palette.text) else lightColorScheme(background = palette.background, surface = palette.surface, primary = palette.accent, onBackground = palette.text, onSurface = palette.text)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(if (useDark) listOf(Color(0xFF151027), palette.background, palette.background) else listOf(palette.background, palette.background)))) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp).padding(top = 22.dp, bottom = 112.dp)
            ) {
                Header()
                Spacer(Modifier.height(28.dp))
                if (selected == "Home") {
                    Text("YOUR DAY, IN FOCUS", color = muted(), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(12.dp))
                    FocusPanel(progress, completed, tasks.size)
                    Spacer(Modifier.height(26.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Today's priorities", color = white(), fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = { showAddTask = true }) {
                            Icon(Icons.Rounded.Add, null, tint = lilac(), modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add task", color = lilac(), fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (tasks.isEmpty()) {
                        Text("Nothing planned yet. Add your first task.", color = muted(), fontSize = 12.sp, modifier = Modifier.padding(vertical = 18.dp))
                    }
                    tasks.forEach { task ->
                        TaskRow(
                            task = task,
                            onToggle = { scope.launch { repository.setCompleted(task.id, !task.done) } },
                            onDelete = { scope.launch { repository.deleteTask(task.id) } }
                        )
                        Spacer(Modifier.height(9.dp))
                    }
                    Spacer(Modifier.height(18.dp))
                    HomeOverview(
                        activeGoals = goals.count { it.status == "Active" },
                        activeHabits = habits.size,
                        activeProjects = projects.count { it.status == "Active" },
                        upcomingEvents = events.count { it.date >= LocalDate.now().toString() }
                    )
                    Spacer(Modifier.height(22.dp))
                    AiBanner { selected = "AI" }
                } else if (selected == "AI") {
                    NexoraAiScreen(tasks.map { com.nexora.app.ai.AiTaskRecord(it.title, it.time, it.done) })
                } else if (selected == "Goals") {
                    NexoraGoalsHabitsScreen(database)
                } else if (selected == "Planner" || selected == "Projects" || selected == "Notes" || selected == "Finance") {
                    NexoraWorkspaceScreen(database, selected)
                } else if (selected == "Profile") {
                    NexoraSettingsScreen(onNavigate = { selected = it }, onSettingsChanged = { themeMode = settingsPrefs.getString("theme", "Dark") ?: "Dark"; appLanguage = settingsPrefs.getString("language", "English") ?: "English" })
                } else if (selected == "Analytics") {
                    NexoraAnalyticsScreen(database, tasks)
                } else if (selected == "Search") {
                    NexoraSearchScreen(database, tasks)
                } else {
                    DestinationScreen(selected) { selected = "Home" }
                }
            }
            BottomBar(if (selected in setOf("Planner", "Projects", "Notes", "Finance", "Analytics", "Search")) "Profile" else selected, { selected = it }, Modifier.align(Alignment.BottomCenter))
        }
        if (showAddTask) {
            AddTaskDialog(
                onDismiss = { showAddTask = false },
                onAdd = { title, time ->
                    scope.launch { repository.addTask(title.trim(), time.trim().ifBlank { "Anytime" }) }
                    showAddTask = false
                }
            )
        }
        }
        }
    }
}

@Composable
private fun AddTaskDialog(onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = panel(),
        title = { Text("Create a task", color = white(), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task title") }, singleLine = true)
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time (optional)") }, singleLine = true, placeholder = { Text("e.g. 18:30") })
            }
        },
        confirmButton = {
            TextButton(onClick = { if (title.isNotBlank()) onAdd(title, time) }, enabled = title.isNotBlank()) {
                Text("Add task", color = lilac())
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = muted()) } }
    )
}

@Composable
private fun Header() {
    val date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH))
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(27.dp).clip(RoundedCornerShape(9.dp)).background(Brush.linearGradient(listOf(violet(), Color(0xFF5433A5)))), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = white(), modifier = Modifier.size(17.dp))
                }
                Spacer(Modifier.width(9.dp))
                Text("NEXORA", color = white(), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
            }
            Spacer(Modifier.height(17.dp))
            Text("Make today count.", color = white(), fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(date.uppercase(), color = muted(), fontSize = 10.sp, letterSpacing = 2.sp)
        }
        Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF211A35)).border(1.dp, Color(0xFF51416F), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.PersonOutline, null, tint = lilac())
        }
    }
}

@Composable
private fun FocusPanel(progress: Float, completed: Int, total: Int) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF35235C), Color(0xFF1B1730), Color(0xFF171426))))
            .border(1.dp, Color(0xFF66508E).copy(alpha = .55f), RoundedCornerShape(26.dp)).padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("DAILY MOMENTUM", color = lilac(), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
                    Spacer(Modifier.height(7.dp))
                    Text("$completed of $total tasks done", color = white(), fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Text("Small steps create big change.", color = muted(), fontSize = 12.sp)
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(76.dp)) {
                    CircularProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxSize(), color = lilac(), trackColor = Color.White.copy(alpha = .10f), strokeWidth = 6.dp)
                    Text("${(progress * 100).toInt()}%", color = white(), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(18.dp))
            Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(Color.White.copy(alpha = .10f))) {
                Box(Modifier.fillMaxWidth(progress).fillMaxHeight().clip(CircleShape).background(Brush.horizontalGradient(listOf(violet(), lilac()))))
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, action: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = white(), fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text(action, color = lilac(), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun TaskRow(task: TaskEntity, onToggle: () -> Unit, onDelete: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Color(0xCC191626))
            .border(1.dp, Color.White.copy(alpha = .055f), RoundedCornerShape(17.dp))
            .clickable(onClick = onToggle).padding(start = 14.dp, end = 7.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(if (task.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, "Toggle task", tint = if (task.done) lilac() else muted(), modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(task.title, color = if (task.done) muted() else white(), fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(task.time, color = muted(), fontSize = 10.sp)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Rounded.DeleteOutline, "Delete task", tint = muted(), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun HomeOverview(activeGoals: Int, activeHabits: Int, activeProjects: Int, upcomingEvents: Int) {
    Column(Modifier.fillMaxWidth()) {
        Text("WORKSPACE OVERVIEW", color = muted(), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HomeMetric("Goals", activeGoals.toString(), Icons.Rounded.Flag, Modifier.weight(1f))
            HomeMetric("Habits", activeHabits.toString(), Icons.Rounded.AutoAwesome, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HomeMetric("Projects", activeProjects.toString(), Icons.Rounded.FolderOpen, Modifier.weight(1f))
            HomeMetric("Upcoming", upcomingEvents.toString(), Icons.Rounded.CalendarMonth, Modifier.weight(1f))
        }
    }
}

@Composable
private fun HomeMetric(label: String, value: String, icon: ImageVector, modifier: Modifier) {
    Row(modifier.clip(RoundedCornerShape(15.dp)).background(panel()).border(1.dp, Color.White.copy(alpha = .06f), RoundedCornerShape(15.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = lilac(), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(9.dp))
        Column {
            Text(value, color = white(), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(label, color = muted(), fontSize = 10.sp)
        }
    }
}

@Composable
private fun AiBanner(onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF292044), Color(0xFF171426))))
            .border(1.dp, Color(0xFF58427C), RoundedCornerShape(22.dp)).clickable(onClick = onClick).padding(17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF5A3D91)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.AutoAwesome, null, tint = white())
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text("NEXORA AI", color = white(), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("Your intelligent planning companion", color = muted(), fontSize = 10.sp)
        }
        Icon(Icons.Rounded.ArrowForward, null, tint = lilac())
    }
}

@Composable
private fun DestinationScreen(destination: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
        Text(destination.uppercase(), color = lilac(), fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(when (destination) {
            "Planner" -> "Plan with intention."
            "Goals" -> "Build your bigger picture."
            "AI" -> "Think beyond the to-do list."
            else -> "Your personal space."
        }, color = white(), fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("This area is part of the NEXORA foundation. Its full feature set will be implemented in the next development steps.", color = muted(), fontSize = 13.sp, lineHeight = 20.sp)
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onBack, border = androidx.compose.foundation.BorderStroke(1.dp, violet())) { Text("Back to dashboard", color = lilac()) }
    }
}

@Composable
private fun BottomBar(selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val items = listOf(
        "Home" to Icons.Rounded.Home,
        "Planner" to Icons.Rounded.CalendarMonth,
        "Goals" to Icons.Rounded.Flag,
        "AI" to Icons.Rounded.AutoAwesome,
        "Profile" to Icons.Rounded.PersonOutline
    )
    Row(
        modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).clip(RoundedCornerShape(24.dp))
            .background(Color(0xF21B1728)).border(1.dp, Color(0xFF51416F).copy(alpha = .7f), RoundedCornerShape(24.dp))
            .padding(vertical = 10.dp, horizontal = 5.dp),
        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (label, icon) ->
            val active = selected == label
            Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { onSelect(label) }.padding(vertical = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, label, tint = if (active) lilac() else muted(), modifier = Modifier.size(21.dp))
                Spacer(Modifier.height(4.dp))
                Text(label, color = if (active) lilac() else muted(), fontSize = 9.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}
