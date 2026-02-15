# GitJot Ideas

## Implementation Status (2026-02-13)

- [x] Sync Status Center
- [x] First-Run Guided Setup
- [x] Powerful List Controls
- [x] Gesture-Driven Todo Actions
- [x] Improved Empty/Loading States

## Feature Ideas (5)

1. **Background Auto-Sync Queue**
   Use WorkManager to sync pending todos automatically when network is available, with exponential backoff for failures.

2. **Two-Way Sync + Conflict Resolution**
   Import remote `TODO.md` changes (not only push local), then surface `CONFLICT` items with an in-app merge flow.

3. **Cross-Repository Inbox**
   Add an "All Todos" view that aggregates todos across selected repositories with filters for repo, category, and priority.

4. **Due Dates and Reminders**
   Extend todo metadata with due date and optional reminder notifications so GitJot supports time-based planning, not only categorization.

5. **Convert Todo to GitHub Issue**
   Add a quick action to create a GitHub issue from a todo (title/body/labels), then store the issue URL in local metadata.

## UX/UI Improvements (5)

1. **Sync Status Center**
   Add a bottom sheet or screen showing counts by `PENDING/SYNCING/SYNCED/FAILED/CONFLICT`, plus "Retry Failed" actions.

2. **First-Run Guided Setup**
   Replace the plain login-first experience with a 3-step onboarding: OAuth, repo selection, first todo.

3. **Powerful List Controls**
   Add sticky filter chips (category, priority, sync state) and sort options (newest, priority, pending first).

4. **Gesture-Driven Todo Actions**
   Support swipe-to-complete/sync and swipe-to-delete with undo snackbars for faster list management.

5. **Improved Empty/Loading States**
   Use richer states (illustration + CTA + explanation) and skeleton loaders to make repo/todo screens feel more responsive and polished.
