# NEXORA

**Tagline:** Take Control of Your Life.

NEXORA is an Android-first, offline-first personal life-management app for tasks, goals, habits, planning, notes, projects, personal finance, analytics, and a reusable AI assistant foundation.

## Current implementation
- Native Android application using Kotlin and Jetpack Compose.
- Dark violet visual foundation and a first dashboard composition.
- Task creation, completion, deletion, and reactive local persistence using Room/SQLite.
- Goal creation with category, measurable target, due date, priority, progress increments, completion state, archive, and delete.
- Habit creation with category and weekly target, daily check-ins, archive, and persistent local history.
- Room database version 2 migration that preserves existing task records while creating goal, habit, and check-in tables.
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
- Full feature screens and data flows for planner, projects, notes/journal, finance, and analytics.
- Complete Persian/English localization and RTL/LTR validation across the app.
- On-device language-model runtime, model selection/download, and performance adaptation for different devices.
- Expanded AI context adapters, richer local retrieval, validated action proposals, and confirmation/undo flows.
- Initial unit tests for offline assistant task summaries and empty states; database, migration, privacy-boundary, and UI test coverage remains to be expanded.
- Release signing and a verified release APK.

## Privacy and architecture principles
- Core personal data and the first assistant milestone remain on-device.
- The assistant only sees the data explicitly passed to it by the host app; it has no unrestricted database, network, or device access.
- Future model-generated actions must go through typed app operations, validation, and user confirmation.
- Any future online AI capability must be optional, clearly disclosed, and consent-based. Provider secrets must never be embedded in the Android app.

The repository is under active development. A successful CI run is required before describing a build as verified.
