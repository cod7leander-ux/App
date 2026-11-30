# NEXORA

**Tagline:** Take Control of Your Life.

NEXORA is an Android-first personal life-management app for planning, goals, tasks, habits, notes, projects, personal finance, analytics, and an AI planning companion.

## Current implementation
- Native Android application using Kotlin and Jetpack Compose.
- Dark violet visual foundation and a first dashboard composition.
- Interactive sample task completion state.
- Bottom navigation shell for Home, Planner, Goals, AI, and Profile.
- GitHub Actions workflow configured to attempt a debug APK build.

## Not implemented yet
- Room-backed persistence and migrations.
- Full feature screens and data flows.
- Persian/English localization and complete RTL/LTR validation.
- Real AI backend integration, authentication, cloud sync, and secure provider configuration.
- Release signing and a verified APK.

Dashboard task data is currently sample in-memory state and resets when the process restarts. The CI workflow must pass before this scaffold is considered build-verified.
