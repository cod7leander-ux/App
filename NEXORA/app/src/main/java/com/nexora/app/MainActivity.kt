package com.nexora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Night = Color(0xFF090811)
private val Panel = Color(0xFF171426)
private val Violet = Color(0xFF9B70FF)
private val Lilac = Color(0xFFC6AEFF)
private val Muted = Color(0xFF9690A8)
private val White = Color(0xFFF7F4FF)
private const val PREFS_NAME = "nexora_local_data"
private const val TASKS_KEY = "tasks_v1"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 8, 17)
        window.navigationBarColor = android.graphics.Color.rgb(9, 8, 17)
        setContent { NexoraApp() }
    }
}

private data class DemoTask(val title: String, val time: String, val done: Boolean = false)

private fun loadTasks(raw: String?): List<DemoTask>? {
    if (raw.isNullOrBlank()) return null
    return try {
        val array = JSONArray(raw)
        buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                add(DemoTask(item.optString("title"), item.optString("time"), item.optBoolean("done")))
            }
        }
    } catch (_: Exception) { null }
}

private fun saveTasks(tasks: List<DemoTask>): String {
    val array = JSONArray()
    tasks.forEach { task ->
        array.put(JSONObject().put("title", task.title).put("time", task.time).put("done", task.done))
    }
    return array.toString()
}

@Composable
private fun NexoraApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE) }
    var selected by remember { mutableStateOf("Home") }
    var tasks by remember { mutableStateOf(emptyList<DemoTask>()) }
    var dataLoaded by remember { mutableStateOf(false) }
    var showAddTask by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val stored = withContext(Dispatchers.IO) { prefs.getString(TASKS_KEY, null) }
        tasks = loadTasks(stored) ?: listOf(
            DemoTask("Review today's priorities", "09:30"),
            DemoTask("Work on a personal project", "13:00"),
            DemoTask("Read for 20 minutes", "20:00")
        )
        dataLoaded = true
    }
    LaunchedEffect(tasks, dataLoaded) {
        if (dataLoaded) withContext(Dispatchers.IO) {
            prefs.edit().putString(TASKS_KEY, saveTasks(tasks)).apply()
        }
    }

    val completed = tasks.count { it.done }
    val progress = if (tasks.isEmpty()) 0f else completed.toFloat() / tasks.size
    MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = Violet, onBackground = White, onSurface = White)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF151027), Night, Color(0xFF090811))))) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp).padding(top = 22.dp, bottom = 112.dp)
            ) {
                Header()
                Spacer(Modifier.height(28.dp))
                if (selected == "Home") {
                    Text("YOUR DAY, IN FOCUS", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(12.dp))
                    FocusPanel(progress, completed, tasks.size)
                    Spacer(Modifier.height(26.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Today's priorities", color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = { showAddTask = true }) {
                            Icon(Icons.Rounded.Add, null, tint = Lilac, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add task", color = Lilac, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (tasks.isEmpty()) {
                        Text("Nothing planned yet. Add your first task.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 18.dp))
                    }
                    tasks.forEachIndexed { index, task ->
                        TaskRow(
                            task = task,
                            onToggle = { tasks = tasks.toMutableList().also { it[index] = task.copy(done = !task.done) } },
                            onDelete = { tasks = tasks.filterIndexed { i, _ -> i != index } }
                        )
                        Spacer(Modifier.height(9.dp))
                    }
                    Spacer(Modifier.height(22.dp))
                    SectionTitle("Your orbit", "This week")
                    Spacer(Modifier.height(12.dp))
                    OrbitStats()
                    Spacer(Modifier.height(22.dp))
                    AiBanner { selected = "AI" }
                } else {
                    DestinationScreen(selected) { selected = "Home" }
                }
            }
            BottomBar(selected, { selected = it }, Modifier.align(Alignment.BottomCenter))
        }
        if (showAddTask) {
            AddTaskDialog(
                onDismiss = { showAddTask = false },
                onAdd = { title, time ->
                    tasks = tasks + DemoTask(title.trim(), time.trim().ifBlank { "Anytime" })
                    showAddTask = false
                }
            )
        }
    }
}

@Composable
private fun AddTaskDialog(onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = { Text("Create a task", color = White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task title") }, singleLine = true)
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time (optional)") }, singleLine = true, placeholder = { Text("e.g. 18:30") })
            }
        },
        confirmButton = {
            TextButton(onClick = { if (title.isNotBlank()) onAdd(title, time) }, enabled = title.isNotBlank()) {
                Text("Add task", color = Lilac)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )
}

@Composable
private fun Header() {
    val date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH))
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(27.dp).clip(RoundedCornerShape(9.dp)).background(Brush.linearGradient(listOf(Violet, Color(0xFF5433A5)))), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = White, modifier = Modifier.size(17.dp))
                }
                Spacer(Modifier.width(9.dp))
                Text("NEXORA", color = White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
            }
            Spacer(Modifier.height(17.dp))
            Text("Make today count.", color = White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(date.uppercase(), color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
        }
        Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF211A35)).border(1.dp, Color(0xFF51416F), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.PersonOutline, null, tint = Lilac)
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
                    Text("DAILY MOMENTUM", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
                    Spacer(Modifier.height(7.dp))
                    Text("$completed of $total tasks done", color = White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Text("Small steps create big change.", color = Muted, fontSize = 12.sp)
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(76.dp)) {
                    CircularProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxSize(), color = Lilac, trackColor = Color.White.copy(alpha = .10f), strokeWidth = 6.dp)
                    Text("${(progress * 100).toInt()}%", color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(18.dp))
            Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(Color.White.copy(alpha = .10f))) {
                Box(Modifier.fillMaxWidth(progress).fillMaxHeight().clip(CircleShape).background(Brush.horizontalGradient(listOf(Violet, Lilac))))
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, action: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text(action, color = Lilac, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun TaskRow(task: DemoTask, onToggle: () -> Unit, onDelete: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Color(0xCC191626))
            .border(1.dp, Color.White.copy(alpha = .055f), RoundedCornerShape(17.dp))
            .clickable(onClick = onToggle).padding(start = 14.dp, end = 7.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(if (task.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, "Toggle task", tint = if (task.done) Lilac else Muted, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(task.title, color = if (task.done) Muted else White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(task.time, color = Muted, fontSize = 10.sp)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Rounded.DeleteOutline, "Delete task", tint = Muted, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun OrbitStats() {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatPanel("GOALS", "03", "in progress", Icons.Rounded.Flag, Modifier.weight(1f))
        StatPanel("HABITS", "05", "this week", Icons.Rounded.AutoAwesome, Modifier.weight(1f))
        StatPanel("STREAK", "4", "day run", Icons.Rounded.LocalFireDepartment, Modifier.weight(1f))
    }
}

@Composable
private fun StatPanel(label: String, value: String, caption: String, icon: ImageVector, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(Panel.copy(alpha = .92f))
        .border(1.dp, Color.White.copy(alpha = .06f), RoundedCornerShape(18.dp)).padding(12.dp)) {
        Icon(icon, null, tint = Lilac, modifier = Modifier.size(17.dp))
        Spacer(Modifier.height(13.dp))
        Text(value, color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(4.dp))
        Text(caption, color = Lilac, fontSize = 9.sp)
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
            Icon(Icons.Rounded.AutoAwesome, null, tint = White)
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text("NEXORA AI", color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("Your intelligent planning companion", color = Muted, fontSize = 10.sp)
        }
        Icon(Icons.Rounded.ArrowForward, null, tint = Lilac)
    }
}

@Composable
private fun DestinationScreen(destination: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
        Text(destination.uppercase(), color = Lilac, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(when (destination) {
            "Planner" -> "Plan with intention."
            "Goals" -> "Build your bigger picture."
            "AI" -> "Think beyond the to-do list."
            else -> "Your personal space."
        }, color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("This area is part of the NEXORA foundation. Its full feature set will be implemented in the next development steps.", color = Muted, fontSize = 13.sp, lineHeight = 20.sp)
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onBack, border = androidx.compose.foundation.BorderStroke(1.dp, Violet)) { Text("Back to dashboard", color = Lilac) }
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
                Icon(icon, label, tint = if (active) Lilac else Muted, modifier = Modifier.size(21.dp))
                Spacer(Modifier.height(4.dp))
                Text(label, color = if (active) Lilac else Muted, fontSize = 9.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}
