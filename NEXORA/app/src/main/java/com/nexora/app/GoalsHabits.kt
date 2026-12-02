package com.nexora.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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

@Composable private fun ghPanel() = LocalNexoraPalette.current.surface
@Composable private fun ghViolet() = LocalNexoraPalette.current.accent
@Composable private fun ghLilac() = LocalNexoraPalette.current.accentSoft
@Composable private fun ghMuted() = LocalNexoraPalette.current.muted
@Composable private fun ghWhite() = LocalNexoraPalette.current.text

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val targetValue: Int,
    val currentValue: Int,
    val dueDate: String,
    val priority: String,
    val status: String,
    val createdAt: String
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val targetPerWeek: Int,
    val createdAt: String,
    val archived: Boolean = false
)

@Entity(
    tableName = "habit_check_ins",
    indices = [Index(value = ["habitId", "date"], unique = true)]
)
data class HabitCheckInEntity(
    @PrimaryKey val id: String,
    val habitId: String,
    val date: String,
    val completed: Boolean
)

@Entity(tableName = "goal_milestones", indices = [Index(value = ["goalId"])])
data class GoalMilestoneEntity(
    @PrimaryKey val id: String,
    val goalId: String,
    val title: String,
    val dueDate: String,
    val completed: Boolean,
    val createdAt: String
)

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY CASE priority WHEN 'High' THEN 0 WHEN 'Medium' THEN 1 ELSE 2 END, createdAt DESC")
    fun observeAll(): kotlinx.coroutines.flow.Flow<List<GoalEntity>>

    @Insert
    suspend fun insert(goal: GoalEntity)

    @Query("SELECT * FROM goal_milestones WHERE goalId = :goalId ORDER BY createdAt ASC")
    fun observeMilestones(goalId: String): kotlinx.coroutines.flow.Flow<List<GoalMilestoneEntity>>

    @Insert
    suspend fun addMilestone(milestone: GoalMilestoneEntity)

    @Query("UPDATE goal_milestones SET completed = :completed WHERE id = :id")
    suspend fun setMilestoneCompleted(id: String, completed: Boolean)

    @Query("DELETE FROM goal_milestones WHERE id = :id")
    suspend fun deleteMilestone(id: String)

    @Query("DELETE FROM goal_milestones WHERE goalId = :goalId")
    suspend fun deleteMilestonesForGoal(goalId: String)

    @Query("UPDATE goals SET currentValue = MIN(targetValue, currentValue + 1), status = CASE WHEN currentValue + 1 >= targetValue THEN 'Completed' ELSE status END WHERE id = :id")
    suspend fun advance(id: String)

    @Query("UPDATE goals SET status = :status WHERE id = :id")
    suspend fun setStatus(id: String, status: String)

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE archived = 0 ORDER BY createdAt DESC")
    fun observeActive(): kotlinx.coroutines.flow.Flow<List<HabitEntity>>

    @Query("SELECT * FROM habit_check_ins WHERE date = :date AND completed = 1")
    fun observeCompletedForDate(date: String): kotlinx.coroutines.flow.Flow<List<HabitCheckInEntity>>

    @Query("SELECT * FROM habit_check_ins WHERE habitId = :habitId AND completed = 1 ORDER BY date DESC")
    fun observeForHabit(habitId: String): kotlinx.coroutines.flow.Flow<List<HabitCheckInEntity>>

    @Query("SELECT COUNT(*) FROM habit_check_ins WHERE habitId = :habitId AND completed = 1")
    suspend fun countCompletions(habitId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCheckIn(checkIn: HabitCheckInEntity)

    @Query("DELETE FROM habit_check_ins WHERE habitId = :habitId AND date = :date")
    suspend fun clearCheckIn(habitId: String, date: String)

    @Insert
    suspend fun insert(habit: HabitEntity)

    @Query("UPDATE habits SET archived = 1 WHERE id = :id")
    suspend fun archive(id: String)
}

@Composable
fun NexoraGoalsHabitsScreen(database: NexoraDatabase) {
    val goalDao = remember(database) { database.goalDao() }
    val habitDao = remember(database) { database.habitDao() }
    val goals by goalDao.observeAll().collectAsState(initial = emptyList())
    val habits by habitDao.observeActive().collectAsState(initial = emptyList())
    val today = remember { LocalDate.now().toString() }
    val checkedIn by habitDao.observeCompletedForDate(today).collectAsState(initial = emptyList())
    val checkedIds = remember(checkedIn) { checkedIn.map { it.habitId }.toSet() }
    val scope = rememberCoroutineScope()
    var section by remember { mutableStateOf("Goals") }
    var showCreate by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxWidth()) {
        Text("YOUR GROWTH", color = ghMuted(), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(8.dp))
        Text("Build your bigger picture.", color = ghWhite(), fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(ghPanel()).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("Goals", "Habits").forEach { label ->
                val active = section == label
                TextButton(
                    onClick = { section = label },
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (active) Color(0xFF392858) else Color.Transparent)
                ) { Text(label, color = if (active) ghLilac() else ghMuted(), fontWeight = FontWeight.SemiBold) }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(if (section == "Goals") "${goals.count { it.status == "Active" }} active goals" else "${habits.size} active habits", color = ghWhite(), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(if (section == "Goals") "Track measurable progress and milestones" else "A daily record, built one check-in at a time", color = ghMuted(), fontSize = 11.sp)
            }
            FilledTonalButton(onClick = { showCreate = true }, colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF392858))) {
                Icon(Icons.Rounded.Add, null, tint = ghLilac())
                Spacer(Modifier.width(4.dp))
                Text("Create", color = ghLilac())
            }
        }
        Spacer(Modifier.height(12.dp))
        if (section == "Goals") {
            if (goals.isEmpty()) EmptyGrowthState("No goals yet", "Create a measurable goal to start tracking your progress.")
            else LazyColumn(contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.heightIn(max = 560.dp)) {
                items(goals, key = { it.id }) { goal ->
                    val milestones by goalDao.observeMilestones(goal.id).collectAsState(initial = emptyList())
                    GoalCard(goal, milestones,
                        onAdvance = { scope.launch { goalDao.advance(goal.id) } },
                        onArchive = { scope.launch { goalDao.setStatus(goal.id, "Archived") } },
                        onDelete = { scope.launch { goalDao.deleteMilestonesForGoal(goal.id); goalDao.delete(goal.id) } },
                        onMilestoneToggle = { id, checked -> scope.launch { goalDao.setMilestoneCompleted(id, checked) } },
                        onMilestoneDelete = { id -> scope.launch { goalDao.deleteMilestone(id) } },
                        onAddMilestone = { title, due -> scope.launch { goalDao.addMilestone(GoalMilestoneEntity(UUID.randomUUID().toString(), goal.id, title, due, false, LocalDate.now().toString())) } })
                }
            }
        } else {
            if (habits.isEmpty()) EmptyGrowthState("No habits yet", "Add a habit and record each day you complete it.")
            else LazyColumn(contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.heightIn(max = 560.dp)) {
                items(habits, key = { it.id }) { habit ->
                    val history by habitDao.observeForHabit(habit.id).collectAsState(initial = emptyList())
                    HabitCard(habit, checked = habit.id in checkedIds, history = history,
                        onToggle = {
                            scope.launch {
                                if (habit.id in checkedIds) habitDao.clearCheckIn(habit.id, today)
                                else habitDao.saveCheckIn(HabitCheckInEntity(UUID.randomUUID().toString(), habit.id, today, true))
                            }
                        },
                        onArchive = { scope.launch { habitDao.archive(habit.id) } })
                }
            }
        }
    }

    if (showCreate && section == "Goals") {
        CreateGoalDialog(onDismiss = { showCreate = false }) { title, category, target, due, priority ->
            scope.launch { goalDao.insert(GoalEntity(UUID.randomUUID().toString(), title, category, target, 0, due, priority, "Active", today)) }
            showCreate = false
        }
    } else if (showCreate) {
        CreateHabitDialog(onDismiss = { showCreate = false }) { title, category, weeklyTarget ->
            scope.launch { habitDao.insert(HabitEntity(UUID.randomUUID().toString(), title, category, weeklyTarget, today)) }
            showCreate = false
        }
    }
}

@Composable
private fun EmptyGrowthState(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 34.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(54.dp).clip(CircleShape).background(Color(0xFF2B2141)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.AutoAwesome, null, tint = ghLilac(), modifier = Modifier.size(25.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(title, color = ghWhite(), fontWeight = FontWeight.Bold)
        Text(subtitle, color = ghMuted(), fontSize = 11.sp)
    }
}

@Composable
private fun GoalCard(
    goal: GoalEntity,
    milestones: List<GoalMilestoneEntity>,
    onAdvance: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
    onMilestoneToggle: (String, Boolean) -> Unit,
    onMilestoneDelete: (String) -> Unit,
    onAddMilestone: (String, String) -> Unit
) {
    val ratio = (goal.currentValue.toFloat() / goal.targetValue.coerceAtLeast(1)).coerceIn(0f, 1f)
    var showMilestoneDialog by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(ghPanel()).border(1.dp, Color.White.copy(alpha = .06f), RoundedCornerShape(18.dp)).padding(15.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(goal.title, color = ghWhite(), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("${goal.category} • ${goal.priority} priority", color = ghMuted(), fontSize = 10.sp)
            }
            Text(goal.status, color = if (goal.status == "Completed") Color(0xFF8ED6B0) else ghLilac(), fontSize = 10.sp)
        }
        Spacer(Modifier.height(13.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${goal.currentValue} / ${goal.targetValue}", color = ghWhite(), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("${(ratio * 100).toInt()}%", color = ghLilac(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(7.dp))
        LinearProgressIndicator(progress = { ratio }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = ghViolet(), trackColor = Color.White.copy(alpha = .08f))
        Spacer(Modifier.height(8.dp))
        Text(if (goal.dueDate.isBlank()) "No target date" else "Target date: ${goal.dueDate}", color = ghMuted(), fontSize = 10.sp)
        Spacer(Modifier.height(9.dp))
        Text("Milestones " + milestones.count { it.completed } + " / " + milestones.size, color = ghMuted(), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        milestones.forEach { milestone ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = milestone.completed, onCheckedChange = { onMilestoneToggle(milestone.id, it) })
                Column(Modifier.weight(1f)) {
                    Text(milestone.title, color = ghWhite(), fontSize = 11.sp)
                    if (milestone.dueDate.isNotBlank()) Text(milestone.dueDate, color = ghMuted(), fontSize = 9.sp)
                }
                IconButton(onClick = { onMilestoneDelete(milestone.id) }) { Icon(Icons.Rounded.DeleteOutline, "Delete milestone", tint = ghMuted()) }
            }
        }
        TextButton(onClick = { showMilestoneDialog = true }) { Text("Add milestone", color = ghLilac()) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onAdvance, enabled = goal.status == "Active" && goal.currentValue < goal.targetValue) { Text("+1 progress", color = ghLilac()) }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onArchive) { Icon(Icons.Rounded.Archive, "Archive goal", tint = ghMuted()) }
            IconButton(onClick = onDelete) { Icon(Icons.Rounded.DeleteOutline, "Delete goal", tint = ghMuted()) }
        }
    }
    if (showMilestoneDialog) {
        var title by remember { mutableStateOf("") }
        var dueDate by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showMilestoneDialog = false },
            containerColor = ghPanel(),
            title = { Text("Add milestone", color = ghWhite()) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Milestone title") }, singleLine = true)
                    OutlinedTextField(dueDate, { dueDate = it.take(10) }, label = { Text("Due date (YYYY-MM-DD)") }, singleLine = true)
                }
            },
            confirmButton = { TextButton(onClick = { if (title.isNotBlank()) { onAddMilestone(title.trim(), dueDate); showMilestoneDialog = false } }, enabled = title.isNotBlank()) { Text("Add", color = ghLilac()) } },
            dismissButton = { TextButton(onClick = { showMilestoneDialog = false }) { Text("Cancel", color = ghMuted()) } }
        )
    }
}

@Composable
private fun HabitCard(habit: HabitEntity, checked: Boolean, history: List<HabitCheckInEntity>, onToggle: () -> Unit, onArchive: () -> Unit) {
    val completedDates = history.map { it.date }.toSet()
    val today = LocalDate.now()
    val weekStart = today.with(java.time.DayOfWeek.MONDAY)
    val completedThisWeek = completedDates.count { it >= weekStart.toString() && it <= today.toString() }
    var cursor = if (today.toString() in completedDates) today else today.minusDays(1)
    var currentStreak = 0
    while (cursor.toString() in completedDates) {
        currentStreak += 1
        cursor = cursor.minusDays(1)
    }
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(ghPanel()).border(1.dp, Color.White.copy(alpha = .06f), RoundedCornerShape(18.dp)).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onToggle) {
            Icon(if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, "Toggle today's habit", tint = if (checked) Color(0xFF8ED6B0) else ghLilac(), modifier = Modifier.size(25.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(habit.title, color = ghWhite(), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("${habit.category} • target ${habit.targetPerWeek} days/week", color = ghMuted(), fontSize = 10.sp)
            Text(if (checked) "Completed today" else "Not checked in today", color = if (checked) Color(0xFF8ED6B0) else ghMuted(), fontSize = 10.sp)
            Text("This week: " + completedThisWeek + " / " + habit.targetPerWeek + " · Streak: " + currentStreak + " days", color = ghLilac(), fontSize = 10.sp)
        }
        IconButton(onClick = onArchive) { Icon(Icons.Rounded.Archive, "Archive habit", tint = ghMuted()) }
    }
}

@Composable
private fun CreateGoalDialog(onDismiss: () -> Unit, onCreate: (String, String, Int, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Personal") }
    var target by remember { mutableStateOf("10") }
    var due by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = ghPanel(),
        title = { Text("Create a goal", color = ghWhite()) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Goal title") }, singleLine = true)
                OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
                OutlinedTextField(target, { target = it.filter(Char::isDigit).take(6) }, label = { Text("Target value") }, singleLine = true)
                OutlinedTextField(due, { due = it.take(10) }, label = { Text("Target date (YYYY-MM-DD)") }, singleLine = true)
                Text("Priority", color = ghMuted(), fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Low", "Medium", "High").forEach { value ->
                        FilterChip(selected = priority == value, onClick = { priority = value }, label = { Text(value) })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { val n = target.toIntOrNull() ?: 0; if (title.isNotBlank() && n > 0) onCreate(title.trim(), category.trim().ifBlank { "Personal" }, n, due, priority) }, enabled = title.isNotBlank() && (target.toIntOrNull() ?: 0) > 0) { Text("Create", color = ghLilac()) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = ghMuted()) } }
    )
}

@Composable
private fun CreateHabitDialog(onDismiss: () -> Unit, onCreate: (String, String, Int) -> Unit) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Wellbeing") }
    var target by remember { mutableStateOf("5") }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = ghPanel(),
        title = { Text("Create a habit", color = ghWhite()) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Habit name") }, singleLine = true)
                OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
                OutlinedTextField(target, { target = it.filter(Char::isDigit).take(1) }, label = { Text("Weekly target (1–7 days)") }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = { val n = target.toIntOrNull() ?: 0; if (title.isNotBlank() && n in 1..7) onCreate(title.trim(), category.trim().ifBlank { "Wellbeing" }, n) }, enabled = title.isNotBlank() && (target.toIntOrNull() ?: 0) in 1..7) { Text("Create", color = ghLilac()) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = ghMuted()) } }
    )
}
