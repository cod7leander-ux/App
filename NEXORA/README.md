# NEXORA

**Tagline:** Take Control of Your Life.

NEXORA is an Android-first, offline-first personal life-management app for tasks, goals, habits, planning, notes, projects, personal finance, analytics, and a reusable AI assistant foundation.

## Current implementation
- Native Android application using Kotlin and Jetpack Compose.
- Dark violet visual foundation and a first dashboard composition.
- Task creation, completion, deletion, and reactive local persistence using Room/SQLite.
- Goal creation with category, measurable target, due date, priority, progress increments, completion state, archive, delete, and persisted milestones.
- Habit history with recorded check-ins, current streaks, and current-week completion counts.
- Planner event creation and chronological event listing with date/time fields.
- Project creation, active/paused/completed states, due dates, priorities, and deletion.
- Local notes and journal-style text entries with categories and deletion.
- Finance income/expense entries with original amount and currency preserved; recorded totals grouped by currency without invented exchange rates.
- A first analytics screen that calculates task completion, active-goal progress, habits, projects, and finance totals from persisted records.
- Offline global search across saved tasks, goals, habits, projects, notes, and finance entries.
- Shared dark/light color palettes with a live System/Dark/Light theme selection and saved RTL layout direction when Persian is selected.
- Branded NEXORA launcher mark and native launch-window splash background.
- A settings screen with locally persisted language, calendar, currency, theme, and reminder preferences, plus shortcuts to workspace sections.
- Habit creation with category and weekly target, daily check-ins, archive, and persistent local history.
- Room database version 4 migrations that preserve existing task, goal, and habit records while adding planner, project, note, and finance tables.
- A one-time, non-destructive import path for tasks saved by the earlier SharedPreferences prototype.
- Dashboard progress calculated from the user's saved tasks; new installs start with an honest empty state.
- First NEXORA AI chat screen connected to saved task data.
- Reusable, app-neutral `NexoraAssistant` interface and deterministic offline assistant foundation in `app/src/main/java/com/nexora/app/ai`.
- Initial assistant can answer basic Persian/English questions about task counts and completion using only the local workspace snapshot passed by the app. It performs no network calls and is clearly identified as rule-based, not a large language model.
- GitHub Actions workflow configured to attempt a debug APK build.

## Important implementation status
The offline assistant is an early functional foundation, not yet an on-device generative language model. A compatible local model runtime, model download/packaging flow, and model-backed conversational generation are future milestones. The assistant currently understands only a limited set of intents about tasks.

## Not implemented yet
- Room-backed task persistence is now present; schema versioning/migrations for future database changes still need to be added and tested.
- Expanded advanced goal and habit features such as milestones, full history views, schedule-specific reminders, streak analytics, and AI insights.
- Advanced planner features such as week/month calendar views, recurring events, time blocking, conflict detection, and reminder scheduling.
- Advanced projects with milestones, task linking, and activity history; rich notes with formatting, attachments, tags, and links.
- Budgets, savings goals, debts, recurring transactions, exportable finance reports, and verified exchange-rate conversions.
- Full Persian translation of all UI copy and comprehensive RTL/LTR validation; the language preference currently switches layout direction, while most visible strings remain English.
- On-device language-model runtime, model selection/download, and performance adaptation for different devices.
- Expanded AI context adapters, richer local retrieval, validated action proposals, and confirmation/undo flows.
- Initial unit tests for offline assistant task summaries and empty states; database, migration, privacy-boundary, and UI test coverage remains to be expanded.
- PDF/Excel/CSV export, local backup/restore, Android home-screen widgets, and global search.
- Release signing and a verified release APK.

## Privacy and architecture principles
- Core personal data and the first assistant milestone remain on-device.
- The assistant only sees the data explicitly passed to it by the host app; it has no unrestricted database, network, or device access.
- Future model-generated actions must go through typed app operations, validation, and user confirmation.
- Any future online AI capability must be optional, clearly disclosed, and consent-based. Provider secrets must never be embedded in the Android app.

The repository is under active development. A successful CI run is required before describing a build as verified.
