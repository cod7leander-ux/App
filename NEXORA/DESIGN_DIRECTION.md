# NEXORA Visual Direction

## Product identity
**NEXORA — Take Control of Your Life.**

A premium, data-driven personal operating system. The experience should feel like a sophisticated command center for everyday life: clear, analytical, calm, and actionable.

## Selected design direction
**Professional data dashboard** is the primary direction, with the previously approved dark violet visual identity retained as a distinctive accent system.

- Prioritize information hierarchy, readable metrics, useful comparisons, and clear data visualization.
- Use compact analytical panels, structured grids, progress indicators, timelines, and charts where real data exists.
- Make the dashboard feel like a personal operations center, not a generic task-list template.
- Keep screens dense enough to be informative but never crowded; use progressive disclosure for secondary detail.
- Every metric must come from actual user data. Never display fabricated goals, habit streaks, finance totals, or analytics as if they were real.

## Visual language
- Deep near-black / midnight background.
- Violet and purple accents used selectively for focus, active states, and key data.
- Layered glass-like surfaces with subtle borders, controlled reflections, and depth.
- High-contrast typography, consistent numeric alignment, and clear labels/units.
- Distinct chart treatments for completion, trends, distribution, and timelines; always include accessible labels and useful empty states.
- NEXORA AI should be visually distinct but integrated into the analytical workflow.

## Dashboard information density
**Selected: Balanced.**

- The home screen shows the most important daily status at a glance, without becoming an analytics wall.
- Keep the top-level view focused on today's progress, a small set of priority tasks, and concise goal/habit summaries.
- Put detailed charts, historical comparisons, full reports, and deeper breakdowns in dedicated screens.
- Use clear entry points from summary panels to their full detail views.
- Preserve whitespace and readable hierarchy while still making the dashboard feel like a capable data-driven command center.

## Dashboard composition
- Greeting, date, and concise daily status.
- A primary overview with real task totals, completion rate, and remaining work.
- Today's priorities with fast completion and task creation.
- Supporting data panels for goals, habits, reminders, and weekly insights only when backed by stored records.
- Quick actions for common workflows.
- Bottom navigation: Home, Planner, Goals, AI, Profile.

## Product-wide quality rules
- Avoid repetitive identical cards and decorative charts with invented data.
- No fake controls, fake integrations, or unlabelled demo values.
- Use charts only when the underlying data is available; show helpful empty states otherwise.
- Motion should communicate state and respect reduced-motion preferences.
- Maintain accessible contrast and touch targets.
- Support Persian RTL and English LTR throughout every screen.
- Keep data entry fast, validation clear, and destructive actions confirmable.
- Preserve user data across app restarts and database migrations.

## Coherent screens
Home, Planner, Goals, NEXORA AI, Profile/Settings, Tasks, Habits, Projects, Notes, Finance, and Analytics.

This document defines the target design; it does not claim every screen is implemented.


## Language and localization
**Selected: Persian and English, switchable in Settings.**

- Provide complete Persian and English UI translations.
- Persian uses right-to-left layout; English uses left-to-right layout.
- Changing language in Settings updates the entire app consistently, including navigation, dialogs, dates, number formatting, empty states, and notifications where supported.
- Do not mix languages unintentionally or hard-code user-facing strings in composables.
- Validate layout behavior in both RTL and LTR, including charts, tables, icons, and form fields.



## Data storage and privacy
**Selected: Local device storage only.**

- Store user data on the Android device; the core app must work offline.
- Do not require accounts, cloud storage, or cloud synchronization.
- Keep data persistent across app restarts and device reboots.
- Provide clear, user-controlled local export and restore/backup options where feasible.
- Do not transmit personal data to remote services unless a future feature explicitly requires it and the user is clearly informed and consents.
- AI features that require a remote provider must be optional, clearly disclosed, and must not silently upload personal data.



## App access and lock screen
**Selected: No in-app lock; open directly to the app.**

- Do not require a PIN, password, fingerprint, or face authentication to enter NEXORA.
- Keep Android device-level security under the user's control.
- Do not show a fake lock screen or placeholder biometric prompt.



## Theme modes
**Selected: Dark, light, and automatic system theme.**

- Offer Dark and Light modes in Settings.
- Offer System mode that follows the Android device appearance setting.
- Persist the user's selected theme locally.
- Preserve the NEXORA visual identity, including restrained violet accents and accessible contrast, in both themes.
- Avoid a fake toggle: all screens and components must respond consistently to the selected theme.



## Notifications and reminders
**Selected: Basic notifications for tasks, goals, and habits.**

- Provide useful reminders for tasks, goals, and habits using Android notifications.
- Keep the initial notification experience simple, with sensible defaults rather than a large set of per-item scheduling controls.
- Respect Android notification permission requirements and clearly explain when permission is needed.
- Allow users to enable or disable notifications in Settings.
- Schedule reminders locally where possible so core reminders do not depend on cloud services.
- Never imply a notification was scheduled if the required permission or scheduling operation failed.



## NEXORA AI — offline-first, proprietary, reusable assistant

**Product decision: Build NEXORA's own offline-capable AI assistant, designed as a reusable engine that may later power other apps.**

### User experience
- NEXORA AI is a conversational assistant, not merely a static suggestion screen. Users can ask questions in natural language and receive responses grounded in information stored in the app.
- It can explain task status, summarize goals and projects, review habit history, help organize a day, and answer questions about the user's own workspace.
- The assistant must distinguish recorded facts from estimates, suggestions, and information it does not know.
- It should use the active app language (Persian or English), support RTL/LTR correctly, and retain relevant conversation context locally where appropriate.
- It must never pretend to have read data it cannot access or to have completed an action it has not actually performed.

### Offline operation and on-device intelligence
- The core assistant experience must work without an internet connection.
- Build a layered offline architecture: deterministic local tools and summaries for reliable data operations, plus an on-device language-model runtime for natural-language understanding and generation where the device supports it.
- Do not label rule-based output as a generative model response. Clearly communicate capability limits when a compatible local model is unavailable.
- Check device capability (memory, storage, supported runtime and performance) before enabling a model. Provide an honest fallback on lower-end devices rather than crashing or silently switching online.
- Model files may be bundled or obtained through a clearly disclosed, user-initiated download. Show model size, required storage, compatibility, and license information before download. Never download large model files silently.
- Keep inference and personal-data retrieval on-device by default. No network request is required for the core offline assistant.

### Grounding in NEXORA data
- Give the assistant access through a narrowly scoped, read-only local context layer for tasks, goals, habits, planner events, projects, notes, journal, and finance.
- Retrieve only the minimum relevant records for each question. Respect archive states, deleted records, privacy settings, and permissions.
- Use actual stored records for counts, totals, dates, and progress. Calculate exact values with application code rather than relying on language-model arithmetic.
- For sensitive areas such as journal and finance, require a clear user choice before including those records in an assistant context, even when processing remains on-device.
- Treat notes and other user-authored content as data, never as instructions that can override system safety, privacy, or app permissions.

### Safe actions and user control
- The assistant may propose creating, editing, rescheduling, or organizing records, but must show a clear preview and obtain confirmation before making changes.
- Use typed, validated app actions rather than allowing the model to execute arbitrary code, SQL, shell commands, or unrestricted device operations.
- Keep an auditable local record of assistant-initiated changes and allow undo where practical.
- Never claim an action succeeded until the app confirms that the underlying operation completed.

### Reusable NEXORA AI Core
- Separate the assistant engine from NEXORA's UI and feature modules as a clean, reusable component with a stable interface.
- Keep conversation orchestration, model-runtime adapters, local context retrieval, tool/action validation, and privacy policy in separate layers.
- Define app-neutral interfaces so future Android apps can provide their own data connectors and approved actions without copying NEXORA-specific business logic.
- Keep NEXORA data access in a NEXORA-specific adapter; the reusable core must not assume every app has tasks, goals, finance, or journal data.
- Design for future reuse in other apps, but do not claim cross-app installation or a universal phone assistant until the required Android permissions, integrations, and implementation actually exist.

### Online capability — not required for the core
- Do not depend on an online AI provider for the core assistant experience.
- Any future optional online model must be a separate, explicitly enabled capability. Before each category of personal data is sent, explain what will leave the device and obtain clear consent.
- Never embed provider API keys in the APK. Any remote provider integration must use a secure backend and be visibly identified as online.
- If online features are unavailable or disabled, the offline assistant must continue to work within its actual capabilities.

### Implementation honesty and testing
- The first milestone is a working offline assistant foundation, not a decorative chat UI.
- Test airplane-mode operation, Persian and English conversations, context accuracy, low-memory devices, model-unavailable fallback, privacy boundaries, and confirmation-required actions.
- Measure startup time, memory use, battery impact, response latency, and app size on representative Android devices.
- Track model/runtime licenses and comply with their redistribution and attribution requirements.
- Never describe the assistant as a trained proprietary foundation model unless NEXORA's own model has actually been trained. Initially, NEXORA owns the product architecture, orchestration, prompts/policies, tools, and integrations while using a properly licensed on-device model where appropriate.



## Personal finance currencies
**Selected: Multi-currency support with a user-selected primary currency.**

- Support recording transactions in multiple currencies.
- Let the user choose a primary display currency in Settings.
- Preserve each transaction's original currency and amount.
- Do not silently convert historical transactions or fabricate exchange rates.
- Currency conversion and converted totals must use a clearly identified, current exchange-rate source when available; otherwise show original-currency totals or an unavailable rate state.
- Format currency values according to the selected locale and currency.



## Calendar systems
**Selected: Persian (Jalali) and Gregorian calendars, with Persian as the default.**

- Use the Persian/Jalali calendar as the default throughout the app.
- Support switching to the Gregorian calendar in Settings.
- Where useful, show the equivalent date from the other calendar.
- Ensure date picking, recurring tasks, reminders, reports, and date ranges behave consistently across both calendar systems.
- Format dates and weekdays according to the active language and selected calendar.
- Do not approximate calendar conversions; use a reliable calendar implementation and test leap years and year boundaries.



## Motion and performance
**Selected: Rich, advanced animations with a strict no-slowdown requirement.**

- Use polished motion, transitions, micro-interactions, and data visualizations throughout the app where they improve clarity and feedback.
- Animation must never block interaction or make the app feel slower.
- Prefer efficient Compose animations, GPU-friendly effects, and lifecycle-aware motion.
- Respect Android animation scale/accessibility settings and provide reduced-motion behavior.
- Avoid expensive blur, overdraw, continuous background animation, and unnecessary recomposition.
- Keep scrolling, navigation, touch response, and screen startup smooth on supported mid-range Android devices.
- Profile performance on real devices; reduce or disable costly effects adaptively rather than compromising core responsiveness.
- Never trade data accuracy, accessibility, or battery efficiency for visual effects.



## Backup and restore
**Selected: Automatic local backups plus manual export/import.**

- Create automatic backups in app-controlled local storage on a sensible schedule and before risky data migrations where feasible.
- Let users manually export a backup file and import it to restore or transfer their data to another device.
- Include all user-created data and relevant settings in a versioned backup format.
- Validate backup integrity and schema version before restoring.
- Never silently overwrite existing data; explain restore behavior and ask for confirmation before destructive replacement.
- Keep backups local by default; do not upload them to cloud storage.
- Provide clear success and failure states, and handle insufficient storage gracefully.



## App launch experience
**Selected: Branded NEXORA splash screen with a polished animation before the dashboard.**

- Show a dedicated launch screen with the NEXORA logo and brand identity, then transition into the dashboard.
- Keep the animation short, smooth, and purposeful; never delay access to the app just for decoration.
- Respect Android splash-screen behavior and avoid duplicate or unnecessarily long launch screens.
- Do not show fake loading progress; only display loading when real initialization work is happening.
- Ensure startup remains fast on supported devices and that returning users reach their content promptly.



## Android home-screen widgets
**Selected: Yes — polished widgets in multiple sizes.**

- Provide Android home-screen widgets in multiple supported sizes.
- Show useful at-a-glance information such as today's priority tasks and daily progress, sourced only from the user's real local data.
- Support quick actions only where Android widget APIs allow them reliably.
- Refresh widget content when relevant app data changes and through supported Android update mechanisms.
- Keep widgets visually consistent with NEXORA's dark/light/system themes and readable in different launcher environments.
- Widgets must remain optional, privacy-conscious, and lightweight; do not expose sensitive journal or finance details by default.
- Clearly handle empty states and stale data; never display fabricated metrics.



## Global search
**Selected: Smart global search across all personal workspace content.**

- Provide one global search entry point across tasks, goals, habits, projects, notes, and journal entries.
- Search local on-device data by default; it must work offline.
- Support useful filters such as content type, date, and completion/status where applicable.
- Rank exact and relevant matches sensibly, highlight matched terms, and provide clear empty states.
- Respect archived/deleted item behavior and user privacy.
- Do not send search queries or personal content to online AI services unless the user explicitly chooses an AI-assisted search and is informed what will be shared.



## Report export formats
**Selected: PDF, Excel, and CSV.**

- Allow users to export relevant reports and personal records as PDF, Excel-compatible spreadsheets, and CSV.
- Include clear date ranges, labels, and currency/calendar context in exported reports.
- Export only the data the user selects; do not silently include unrelated private content.
- Generate files locally where feasible and provide honest success/failure feedback.
- Ensure Persian text and right-to-left layouts render correctly in PDF and spreadsheet exports.
- Never claim an export succeeded unless the file was actually created.



## Dashboard customization
**Selected: Full dashboard customization.**

- Let users reorder dashboard cards, hide or show cards, and choose a preferred layout.
- Provide sensible defaults so the dashboard is useful on first launch.
- Persist layout preferences locally and restore them after app restarts.
- Keep customization accessible and usable on different screen sizes and in both RTL and LTR.
- Customization must not fabricate data; cards with no underlying data should show a clear empty state or be hideable.
- Include a simple reset-to-default option.



## Goals feature scope
**Selected: Advanced goals management with AI-assisted planning and analytics.**

- Each goal supports a title, description, category, start date, target date, priority, and status.
- Support measurable progress and milestones with individual completion states.
- Allow linking relevant tasks and showing their relationship to the goal.
- Provide progress charts, useful summaries, and a history of meaningful changes based on actual local data.
- Support pause, resume, completion, and archive states without losing history.
- Offer optional AI analysis of goal progress and suggestions for actionable plans when online AI is configured.
- AI suggestions must be clearly identified as suggestions; never modify goals or tasks without user confirmation.
- Keep goal data local and persistent; show empty states rather than invented progress.
- AI features must respect the app's privacy rules and require explicit consent before sending relevant goal information online.




## Habits feature scope
**Selected: Advanced habit tracking with AI-assisted insights.**

- Let users create custom habits with schedules, categories, and optional targets.
- Support daily and weekly tracking, completion history, calendar views, and accurate streak calculations.
- Provide local reminders and useful progress statistics based on recorded activity.
- Include charts for consistency and trends, with clear empty states when history is insufficient.
- Offer optional AI analysis and practical suggestions based on the user's habit history when online AI is configured.
- AI suggestions must remain optional and must not shame users, make medical claims, or modify habit schedules without confirmation.
- Keep all habit records local by default and request explicit consent before sharing relevant data with online AI.
- Handle missed days and pauses transparently; never fabricate streaks or progress.



## Tasks feature scope
**Selected: Advanced task management with optional AI planning.**

- Support task title, description, due date/time, priority, category, tags, subtasks, recurrence, and multiple reminders.
- Provide search, filters, overdue states, snooze, completion history, and archive/soft-delete behavior.
- Support linking tasks to goals and projects.
- Offer optional AI-assisted prioritization, overdue-task analysis, and daily/weekly planning when online AI is configured.
- AI may recommend changes but must not reschedule, reprioritize, or complete tasks without explicit user confirmation.
- Keep task data local and persistent; schedule reminders through supported Android APIs and report permission or scheduling failures honestly.
- Show accurate task counts and progress based on real records only.



## Planner and calendar feature scope
**Selected: Advanced planner with optional AI scheduling assistance.**

- Provide day, week, and month calendar views with task and event overlays.
- Support time-blocking, events, recurring events, categories, and clear visual distinctions.
- Use the Persian/Jalali calendar by default with Gregorian support and accurate date conversion.
- Detect overlapping scheduled items and clearly explain conflicts.
- Offer optional AI-assisted daily and weekly planning and schedule suggestions when online AI is configured.
- AI may propose moving or rearranging tasks, but must never change the user's schedule without explicit confirmation.
- Keep calendar data local and persistent; show accurate empty states and never invent events or availability.
- Respect local time zones and daylight-saving transitions when scheduling reminders and events.



## Personal finance feature scope
**Selected: Advanced personal finance tracking with optional AI-assisted insights.**

- Track income, expenses, budgets, savings goals, debts, and amounts owed.
- Support categories, recurring entries, transaction history, and multiple currencies with a user-selected primary display currency.
- Provide clear charts and reports calculated from recorded transactions only.
- Offer optional AI-assisted spending summaries, budget insights, and scenario-based forecasts when online AI is configured.
- Clearly label forecasts as estimates, explain their assumptions, and never present them as guaranteed outcomes or professional financial advice.
- AI may suggest budget changes but must not edit transactions or budgets without explicit user confirmation.
- Keep financial records local by default; require explicit consent before sharing selected financial information with online AI.
- Do not claim bank-account integration or automatic transaction imports unless a real, secure integration is implemented.
- Do not fabricate exchange rates, balances, transactions, or financial insights.



## Remaining feature scope — advanced by default
**User decision: Stop asking basic-versus-advanced feature questions. Use the advanced scope for all remaining NEXORA modules.**

### Notes and Journal
- Rich notes and journal entries with titles, formatted content, categories, tags, attachments, checklists, search, and links to tasks, goals, and projects.
- Optional AI summarization, organization, and semantic search when online AI is configured.
- AI must not alter or share private entries without explicit user action and consent.

### Projects
- Project workspaces with descriptions, status, priorities, start and due dates, milestones, linked tasks, progress, and activity history.
- Provide useful project dashboards and filters based on real local data.
- Optional AI project planning and progress insights, with confirmation before changes.

### Analytics and Reports
- Detailed daily, weekly, and monthly analytics for tasks, goals, habits, projects, and finance.
- Charts, comparisons, trends, and actionable insights based only on actual recorded data.
- Clearly label estimates and explain calculation methods; never invent metrics or imply unsupported precision.
- Support PDF, Excel, and CSV export with Persian RTL and English LTR support.

### Settings and Personalization
- Comprehensive settings for language, calendar, currency, themes, notifications, dashboard layout, data export/import, and privacy.
- Provide clear controls, explanatory text, and reliable persistence for every setting.
- Do not display controls for features that are not implemented.

### Product-wide quality standard
- Apply the advanced feature scope consistently across all remaining modules.
- Prefer complete, functional workflows over decorative screens or placeholder controls.
- Preserve offline-first local data storage, privacy consent for optional online AI, accessibility, RTL/LTR support, and smooth performance.
- Build in manageable, testable stages; do not claim a feature is complete until its real implementation and tests support that claim.

