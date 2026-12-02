package com.nexora.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

@Composable private fun wsPanel() = LocalNexoraPalette.current.surface
@Composable private fun wsAccent() = LocalNexoraPalette.current.accentSoft
@Composable private fun wsMuted() = LocalNexoraPalette.current.muted
@Composable private fun wsText() = LocalNexoraPalette.current.text

@Entity(tableName = "planner_events")
data class PlannerEventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val category: String
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val status: String,
    val priority: String,
    val dueDate: String,
    val createdAt: String
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val category: String,
    val updatedAt: String
)

@Entity(tableName = "finance_entries")
data class FinanceEntryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val amountMinor: Long,
    val currency: String,
    val type: String,
    val category: String,
    val date: String
)

@Dao
interface WorkspaceDao {
    @Query("SELECT * FROM planner_events ORDER BY date ASC, startTime ASC")
    fun observeEvents(): kotlinx.coroutines.flow.Flow<List<PlannerEventEntity>>
    @Insert suspend fun addEvent(item: PlannerEventEntity)
    @Query("DELETE FROM planner_events WHERE id = :id") suspend fun deleteEvent(id: String)

    @Query("SELECT * FROM projects ORDER BY createdAt DESC")
    fun observeProjects(): kotlinx.coroutines.flow.Flow<List<ProjectEntity>>
    @Insert suspend fun addProject(item: ProjectEntity)
    @Query("UPDATE projects SET status = :status WHERE id = :id") suspend fun setProjectStatus(id: String, status: String)
    @Query("DELETE FROM projects WHERE id = :id") suspend fun deleteProject(id: String)

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeNotes(): kotlinx.coroutines.flow.Flow<List<NoteEntity>>
    @Insert suspend fun addNote(item: NoteEntity)
    @Query("DELETE FROM notes WHERE id = :id") suspend fun deleteNote(id: String)

    @Query("SELECT * FROM finance_entries ORDER BY date DESC")
    fun observeFinance(): kotlinx.coroutines.flow.Flow<List<FinanceEntryEntity>>
    @Insert suspend fun addFinanceEntry(item: FinanceEntryEntity)
    @Query("DELETE FROM finance_entries WHERE id = :id") suspend fun deleteFinanceEntry(id: String)
}

@Composable
fun NexoraWorkspaceScreen(database: NexoraDatabase, section: String) {
    val dao = remember(database) { database.workspaceDao() }
    val events by dao.observeEvents().collectAsState(initial = emptyList())
    val projects by dao.observeProjects().collectAsState(initial = emptyList())
    val notes by dao.observeNotes().collectAsState(initial = emptyList())
    val finance by dao.observeFinance().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showCreate by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf("Income") }
    val today = remember { LocalDate.now().toString() }

    Column(Modifier.fillMaxWidth()) {
        Text(section.uppercase(), color = wsAccent(), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(9.dp))
        Text(
            when (section) {
                "Planner" -> "Make space for what matters."
                "Projects" -> "Move meaningful work forward."
                "Notes" -> "Keep your thoughts in one place."
                else -> "Understand where your money goes."
            },
            color = wsText(), fontSize = 24.sp, fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(7.dp))
        Text(
            when (section) {
                "Planner" -> "Your upcoming events, in chronological order."
                "Projects" -> "${projects.count { it.status == "Active" }} active projects"
                "Notes" -> "${notes.size} saved notes"
                else -> "${finance.size} recorded transactions · original currencies preserved"
            }, color = wsMuted(), fontSize = 11.sp
        )
        Spacer(Modifier.height(17.dp))
        if (section == "Finance") {
            val income = finance.filter { it.type == "Income" }.groupBy { it.currency }
            val expense = finance.filter { it.type == "Expense" }.groupBy { it.currency }
            Card(colors = CardDefaults.cardColors(containerColor = wsPanel()), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Text("Recorded totals by currency", color = wsText(), fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(7.dp))
                    (income.keys + expense.keys).distinct().sorted().forEach { currency ->
                        val inc = income[currency].orEmpty().sumOf { it.amountMinor }
                        val out = expense[currency].orEmpty().sumOf { it.amountMinor }
                        Text("$currency  ·  Income ${inc / 100.0}  ·  Expenses ${out / 100.0}  ·  Net ${(inc - out) / 100.0}", color = wsAccent(), fontSize = 11.sp)
                    }
                    if (finance.isEmpty()) Text("Add transactions to see real totals. No sample balances are shown.", color = wsMuted(), fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Your records", color = wsText(), fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            FilledTonalButton(onClick = { showCreate = true }, colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF392858))) {
                Icon(Icons.Rounded.Add, null, tint = wsAccent())
                Spacer(Modifier.width(4.dp))
                Text(if (section == "Finance") "Add entry" else "Create", color = wsAccent())
            }
        }
        Spacer(Modifier.height(10.dp))
        when (section) {
            "Planner" -> {
                if (events.isEmpty()) WorkspaceEmpty("Your calendar is clear", "Create an event or time block to start planning.")
                else LazyColumn(Modifier.heightIn(max = 540.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    items(events, key = { it.id }) { event ->
                        WorkspaceRecord(event.title, "${event.date}  ·  ${event.startTime}–${event.endTime}  ·  ${event.category}", "Delete") { scope.launch { dao.deleteEvent(event.id) } }
                    }
                }
            }
            "Projects" -> {
                if (projects.isEmpty()) WorkspaceEmpty("No projects yet", "Create a project to organize related work and tasks.")
                else LazyColumn(Modifier.heightIn(max = 540.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    items(projects, key = { it.id }) { project ->
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(wsPanel()).padding(14.dp)) {
                            Text(project.title, color = wsText(), fontWeight = FontWeight.SemiBold)
                            Text(project.description.ifBlank { "No description" }, color = wsMuted(), fontSize = 11.sp)
                            Text("${project.status} · ${project.priority} priority · due ${project.dueDate.ifBlank { "not set" }}", color = wsAccent(), fontSize = 10.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                TextButton(onClick = { scope.launch { dao.setProjectStatus(project.id, if (project.status == "Active") "Paused" else "Active") } }) { Text(if (project.status == "Active") "Pause" else "Resume", color = wsAccent()) }
                                TextButton(onClick = { scope.launch { dao.setProjectStatus(project.id, "Completed") } }) { Text("Complete", color = wsAccent()) }
                                TextButton(onClick = { scope.launch { dao.deleteProject(project.id) } }) { Text("Delete", color = wsMuted()) }
                            }
                        }
                    }
                }
            }
            "Notes" -> {
                if (notes.isEmpty()) WorkspaceEmpty("A clear page", "Create a note or journal entry. Your writing stays on this device.")
                else LazyColumn(Modifier.heightIn(max = 540.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    items(notes, key = { it.id }) { note ->
                        WorkspaceRecord(note.title, "${note.category} · ${note.updatedAt}\n${note.body}", "Delete") { scope.launch { dao.deleteNote(note.id) } }
                    }
                }
            }
            else -> {
                if (finance.isEmpty()) WorkspaceEmpty("No transactions recorded", "Add income or expenses to build reports from your real records.")
                else LazyColumn(Modifier.heightIn(max = 540.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    items(finance, key = { it.id }) { entry ->
                        WorkspaceRecord(entry.title, "${entry.type} · ${entry.amountMinor / 100.0} ${entry.currency} · ${entry.category} · ${entry.date}", "Delete") { scope.launch { dao.deleteFinanceEntry(entry.id) } }
                    }
                }
            }
        }
    }

    if (showCreate) {
        when (section) {
            "Planner" -> WorkspaceCreateDialog("New event", listOf("Title", "Date (YYYY-MM-DD)", "Start time", "End time", "Category"), onDismiss = { showCreate = false }) { values ->
                if (values[0].isNotBlank() && runCatching { LocalDate.parse(values[1]) }.isSuccess) {
                    scope.launch { dao.addEvent(PlannerEventEntity(UUID.randomUUID().toString(), values[0].trim(), values[1], values[2], values[3], values[4].ifBlank { "Personal" })) }
                    showCreate = false
                }
            }
            "Projects" -> WorkspaceCreateDialog("New project", listOf("Title", "Description", "Due date (YYYY-MM-DD)", "Priority (High/Medium/Low)"), onDismiss = { showCreate = false }) { values ->
                if (values[0].isNotBlank()) {
                    scope.launch { dao.addProject(ProjectEntity(UUID.randomUUID().toString(), values[0].trim(), values[1], "Active", values[3].ifBlank { "Medium" }, values[2], today)) }
                    showCreate = false
                }
            }
            "Notes" -> WorkspaceCreateDialog("New note", listOf("Title", "Write your note", "Category"), onDismiss = { showCreate = false }, multiline = true) { values ->
                if (values[0].isNotBlank() || values[1].isNotBlank()) {
                    scope.launch { dao.addNote(NoteEntity(UUID.randomUUID().toString(), values[0].ifBlank { "Untitled" }, values[1], values[2].ifBlank { "General" }, today)) }
                    showCreate = false
                }
            }
            else -> WorkspaceCreateDialog("New transaction", listOf("Title", "Amount (e.g. 12.50)", "Currency (e.g. EUR)", "Category", "Date (YYYY-MM-DD)"), onDismiss = { showCreate = false }, typeChoices = listOf("Income", "Expense"), onType = { selectedType = it }) { values ->
                val amount = values[1].replace(",", ".").toDoubleOrNull()
                if (values[0].isNotBlank() && amount != null && amount > 0 && values[2].isNotBlank()) {
                    scope.launch { dao.addFinanceEntry(FinanceEntryEntity(UUID.randomUUID().toString(), values[0].trim(), (amount * 100).toLong(), values[2].uppercase().take(3), selectedType, values[3].ifBlank { "General" }, values[4].ifBlank { today })) }
                    showCreate = false
                }
            }
        }
    }
}

@Composable
private fun WorkspaceEmpty(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Rounded.AutoAwesome, null, tint = wsAccent(), modifier = Modifier.size(30.dp))
        Spacer(Modifier.height(9.dp))
        Text(title, color = wsText(), fontWeight = FontWeight.Bold)
        Text(subtitle, color = wsMuted(), fontSize = 11.sp)
    }
}

@Composable
private fun WorkspaceRecord(title: String, detail: String, action: String, onAction: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(wsPanel()).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = wsText(), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(detail, color = wsMuted(), fontSize = 10.sp, lineHeight = 16.sp)
        }
        TextButton(onClick = onAction) { Text(action, color = wsMuted(), fontSize = 10.sp) }
    }
}

@Composable
private fun WorkspaceCreateDialog(
    title: String,
    fields: List<String>,
    onDismiss: () -> Unit,
    multiline: Boolean = false,
    typeChoices: List<String> = emptyList(),
    onType: (String) -> Unit = {},
    onSave: (List<String>) -> Unit
) {
    val values = remember(fields) { fields.map { mutableStateOf("") } }
    var type by remember { mutableStateOf(typeChoices.firstOrNull() ?: "Income") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = wsPanel(),
        title = { Text(title, color = wsText(), fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.heightIn(max = 440.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                if (typeChoices.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        typeChoices.forEach { option ->
                            FilterChip(selected = type == option, onClick = { type = option; onType(option) }, label = { Text(option) })
                        }
                    }
                }
                fields.forEachIndexed { index, field ->
                    OutlinedTextField(
                        value = values[index].value,
                        onValueChange = { values[index].value = it },
                        label = { Text(field) },
                        singleLine = !(multiline && index == 1),
                        minLines = if (multiline && index == 1) 3 else 1,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(values.map { it.value.trim() }) }) { Text("Save", color = wsAccent()) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = wsMuted()) } }
    )
}

@Composable
fun NexoraSettingsScreen(onNavigate: (String) -> Unit = {}, onSettingsChanged: () -> Unit = {}) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("nexora_settings", android.content.Context.MODE_PRIVATE) }
    var language by remember { mutableStateOf(prefs.getString("language", "English") ?: "English") }
    var calendar by remember { mutableStateOf(prefs.getString("calendar", "Jalali") ?: "Jalali") }
    var currency by remember { mutableStateOf(prefs.getString("currency", "EUR") ?: "EUR") }
    var theme by remember { mutableStateOf(prefs.getString("theme", "Dark") ?: "Dark") }
    var reminders by remember { mutableStateOf(prefs.getBoolean("reminders", true)) }
    Column(Modifier.fillMaxWidth()) {
        Text("PERSONALIZATION", color = wsAccent(), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(9.dp))
        Text("Make NEXORA yours.", color = wsText(), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        SettingsChoice("Language", language, listOf("English", "فارسی")) { language = it; prefs.edit().putString("language", it).apply(); onSettingsChanged() }
        SettingsChoice("Calendar", calendar, listOf("Jalali", "Gregorian")) { calendar = it; prefs.edit().putString("calendar", it).apply(); onSettingsChanged() }
        SettingsChoice("Primary currency", currency, listOf("EUR", "USD", "GBP", "IRR", "AED")) { currency = it; prefs.edit().putString("currency", it).apply(); onSettingsChanged() }
        SettingsChoice("Theme", theme, listOf("Dark", "Light", "System")) { theme = it; prefs.edit().putString("theme", it).apply(); onSettingsChanged() }
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Local reminders", color = wsText(), fontWeight = FontWeight.SemiBold)
                Text("Reminder preference saved on this device", color = wsMuted(), fontSize = 10.sp)
            }
            Switch(checked = reminders, onCheckedChange = { reminders = it; prefs.edit().putBoolean("reminders", it).apply(); onSettingsChanged() })
        }
        Text("WORKSPACE", color = wsAccent(), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, modifier = Modifier.padding(top = 22.dp, bottom = 9.dp))
        listOf("Search", "Planner", "Projects", "Notes", "Finance", "Analytics").forEach { destination ->
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(13.dp)).background(wsPanel()).clickable { onNavigate(destination) }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(destination, color = wsText(), modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                Icon(Icons.Rounded.ChevronRight, null, tint = wsAccent())
            }
        }
        Text("DATA & PRIVACY", color = wsAccent(), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, modifier = Modifier.padding(top = 22.dp, bottom = 9.dp))
        Text("Your workspace is stored locally in the app database. Cloud sync and bank connections are not enabled.", color = wsMuted(), fontSize = 12.sp, lineHeight = 18.sp)
        Spacer(Modifier.height(16.dp))
        Text("NEXORA · Take Control of Your Life.", color = wsMuted(), fontSize = 10.sp)
    }
}

@Composable
private fun SettingsChoice(title: String, value: String, options: List<String>, onChoose: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(title, color = wsText(), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Box {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(wsPanel()).clickable { expanded = true }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(value, color = wsAccent(), modifier = Modifier.weight(1f))
                Icon(Icons.Rounded.ExpandMore, null, tint = wsMuted())
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = { onChoose(option); expanded = false })
                }
            }
        }
    }
}


@Composable
fun NexoraAnalyticsScreen(database: NexoraDatabase, tasks: List<TaskEntity>) {
    val dao = remember(database) { database.workspaceDao() }
    val goalDao = remember(database) { database.goalDao() }
    val projects by dao.observeProjects().collectAsState(initial = emptyList())
    val finance by dao.observeFinance().collectAsState(initial = emptyList())
    val goals by goalDao.observeAll().collectAsState(initial = emptyList())
    val habits by remember(database) { database.habitDao().observeActive() }.collectAsState(initial = emptyList())
    val completedTasks = tasks.count { it.done }
    val activeGoals = goals.filter { it.status == "Active" }
    val averageGoalProgress = if (activeGoals.isEmpty()) 0 else activeGoals.map { (it.currentValue.toFloat() / it.targetValue.coerceAtLeast(1)).coerceIn(0f, 1f) }.average().times(100).toInt()
    Column(Modifier.fillMaxWidth()) {
        Text("INSIGHTS & REPORTS", color = wsAccent(), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(9.dp))
        Text("Your progress, clearly.", color = wsText(), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Calculated from records saved on this device.", color = wsMuted(), fontSize = 11.sp)
        Spacer(Modifier.height(18.dp))
        AnalyticsMetric("Tasks completed", completedTasks.toString() + " / " + tasks.size, if (tasks.isEmpty()) 0f else completedTasks.toFloat() / tasks.size)
        AnalyticsMetric("Active goal progress", if (activeGoals.isEmpty()) "No active goals" else averageGoalProgress.toString() + "% average", averageGoalProgress / 100f)
        AnalyticsMetric("Active habits", habits.size.toString(), null)
        AnalyticsMetric("Projects", projects.count { it.status == "Active" }.toString() + " active · " + projects.size + " total", null)
        Spacer(Modifier.height(14.dp))
        Text("Finance by original currency", color = wsText(), fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        val currencies = finance.map { it.currency }.distinct().sorted()
        if (currencies.isEmpty()) Text("No transactions recorded yet.", color = wsMuted(), fontSize = 11.sp)
        currencies.forEach { currency ->
            val rows = finance.filter { it.currency == currency }
            val income = rows.filter { it.type == "Income" }.sumOf { it.amountMinor }
            val expenses = rows.filter { it.type == "Expense" }.sumOf { it.amountMinor }
            WorkspaceRecord(currency, "Income " + income / 100.0 + " · Expenses " + expenses / 100.0 + " · Net " + (income - expenses) / 100.0, "View") { }
        }
        Spacer(Modifier.height(10.dp))
        Text("No forecasts or exchange-rate conversions are shown until a verified source and calculation are available.", color = wsMuted(), fontSize = 10.sp)
    }
}

@Composable
private fun AnalyticsMetric(label: String, value: String, progress: Float?) {
    Column(Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(15.dp)).background(wsPanel()).padding(14.dp)) {
        Text(label, color = wsMuted(), fontSize = 11.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = wsText(), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        if (progress != null) {
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(5.dp), color = wsAccent(), trackColor = Color.White.copy(alpha = .08f))
        }
    }
}


private data class WorkspaceSearchHit(val type: String, val title: String, val detail: String)

@Composable
fun NexoraSearchScreen(database: NexoraDatabase, tasks: List<TaskEntity>) {
    val dao = remember(database) { database.workspaceDao() }
    val goals by remember(database) { database.goalDao().observeAll() }.collectAsState(initial = emptyList())
    val habits by remember(database) { database.habitDao().observeActive() }.collectAsState(initial = emptyList())
    val projects by dao.observeProjects().collectAsState(initial = emptyList())
    val notes by dao.observeNotes().collectAsState(initial = emptyList())
    val finance by dao.observeFinance().collectAsState(initial = emptyList())
    var query by remember { mutableStateOf("") }
    val hits = buildList {
        tasks.forEach { add(WorkspaceSearchHit("Task", it.title, if (it.done) "Completed" else "Open")) }
        goals.forEach { add(WorkspaceSearchHit("Goal", it.title, it.category + " · " + it.status)) }
        habits.forEach { add(WorkspaceSearchHit("Habit", it.title, it.category)) }
        projects.forEach { add(WorkspaceSearchHit("Project", it.title, it.status + " · " + it.priority)) }
        notes.forEach { add(WorkspaceSearchHit("Note", it.title, it.category + " · " + it.body.take(90))) }
        finance.forEach { add(WorkspaceSearchHit("Finance", it.title, it.type + " · " + it.amountMinor / 100.0 + " " + it.currency)) }
    }.filter {
        query.isNotBlank() && (it.title.contains(query, ignoreCase = true) || it.detail.contains(query, ignoreCase = true) || it.type.contains(query, ignoreCase = true))
    }
    Column(Modifier.fillMaxWidth()) {
        Text("GLOBAL SEARCH", color = wsAccent(), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(9.dp))
        Text("Find anything.", color = wsText(), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = wsAccent()) },
            placeholder = { Text("Search your local workspace") }
        )
        Spacer(Modifier.height(10.dp))
        Text(if (query.isBlank()) "Search stays on this device." else hits.size.toString() + " matching records", color = wsMuted(), fontSize = 11.sp)
        Spacer(Modifier.height(8.dp))
        if (query.isNotBlank() && hits.isEmpty()) WorkspaceEmpty("No matches found", "Try another title, category, or keyword.")
        else LazyColumn(Modifier.heightIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(hits) { hit -> WorkspaceRecord(hit.title, hit.type + " · " + hit.detail, "", {}) }
        }
    }
}
