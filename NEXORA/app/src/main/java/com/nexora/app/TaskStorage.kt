package com.nexora.app

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import java.util.UUID

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val time: String,
    val done: Boolean = false
)

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY rowid DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(tasks: List<TaskEntity>)

    @Query("UPDATE tasks SET done = :done WHERE id = :id")
    suspend fun setCompleted(id: String, done: Boolean)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun count(): Int
}

@Database(entities = [TaskEntity::class, GoalEntity::class, HabitEntity::class, HabitCheckInEntity::class, GoalMilestoneEntity::class, PlannerEventEntity::class, ProjectEntity::class, NoteEntity::class, FinanceEntryEntity::class], version = 4, exportSchema = false)
abstract class NexoraDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun goalDao(): GoalDao
    abstract fun habitDao(): HabitDao
    abstract fun workspaceDao(): WorkspaceDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS goals (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, category TEXT NOT NULL, targetValue INTEGER NOT NULL, currentValue INTEGER NOT NULL, dueDate TEXT NOT NULL, priority TEXT NOT NULL, status TEXT NOT NULL, createdAt TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS habits (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, category TEXT NOT NULL, targetPerWeek INTEGER NOT NULL, createdAt TEXT NOT NULL, archived INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS habit_check_ins (id TEXT NOT NULL PRIMARY KEY, habitId TEXT NOT NULL, date TEXT NOT NULL, completed INTEGER NOT NULL)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_habit_check_ins_habitId_date ON habit_check_ins(habitId, date)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS planner_events (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, date TEXT NOT NULL, startTime TEXT NOT NULL, endTime TEXT NOT NULL, category TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS projects (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, description TEXT NOT NULL, status TEXT NOT NULL, priority TEXT NOT NULL, dueDate TEXT NOT NULL, createdAt TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS notes (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, body TEXT NOT NULL, category TEXT NOT NULL, updatedAt TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS finance_entries (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, amountMinor INTEGER NOT NULL, currency TEXT NOT NULL, type TEXT NOT NULL, category TEXT NOT NULL, date TEXT NOT NULL)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS goal_milestones (id TEXT NOT NULL PRIMARY KEY, goalId TEXT NOT NULL, title TEXT NOT NULL, dueDate TEXT NOT NULL, completed INTEGER NOT NULL, createdAt TEXT NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_goal_milestones_goalId ON goal_milestones(goalId)")
            }
        }

        @Volatile private var INSTANCE: NexoraDatabase? = null

        fun getInstance(context: Context): NexoraDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NexoraDatabase::class.java,
                    "nexora.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { INSTANCE = it }
            }
    }
}

class TaskRepository(private val dao: TaskDao) {
    fun observeTasks(): Flow<List<TaskEntity>> = dao.observeAll()

    suspend fun addTask(title: String, time: String) {
        if (title.isBlank()) return
        dao.insert(TaskEntity(UUID.randomUUID().toString(), title.trim(), time.trim().ifBlank { "Anytime" }))
    }

    suspend fun setCompleted(id: String, completed: Boolean) = dao.setCompleted(id, completed)
    suspend fun deleteTask(id: String) = dao.deleteById(id)

    /** One-time, non-destructive import from the first prototype's SharedPreferences. */
    suspend fun importLegacyTasksOnce(preferences: SharedPreferences) {
        if (preferences.getBoolean("room_task_import_v1", false)) return
        val raw = preferences.getString("tasks_v1", null)
        if (!raw.isNullOrBlank() && dao.count() == 0) {
            val imported = runCatching {
                val array = JSONArray(raw)
                buildList {
                    for (index in 0 until array.length()) {
                        val item = array.getJSONObject(index)
                        val title = item.optString("title").trim()
                        if (title.isNotBlank()) add(
                            TaskEntity(
                                id = UUID.randomUUID().toString(),
                                title = title,
                                time = item.optString("time").ifBlank { "Anytime" },
                                done = item.optBoolean("done")
                            )
                        )
                    }
                }
            }.getOrElse { emptyList() }
            if (imported.isNotEmpty()) dao.insertAll(imported)
        }
        preferences.edit().putBoolean("room_task_import_v1", true).apply()
    }
}
