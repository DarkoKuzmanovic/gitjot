# GitJot Debug Findings

Date: 2026-02-13

## Review Scope

- Authentication and navigation flow
- Todo sync workflow and sync status transitions
- Repository sync and pagination
- Network logging and credential exposure

## Findings and Status

| ID | Severity | Finding | Status | Notes |
| --- | --- | --- | --- | --- |
| GJ-001 | Critical | Logout navigated to login but did not clear auth state | Fixed | `AppNavigation` now calls `loginViewModel.logout()` before navigation. |
| GJ-002 | Critical | HTTP BODY logs could expose auth context | Fixed | Logging interceptor now redacts `Authorization`; level is `BASIC` in debug and `NONE` in release. |
| GJ-003 | Critical | OAuth client secret was present in all builds via `BuildConfig` | Fixed | Migrated to GitHub Device Flow. App now uses `github.client.id` only and no longer embeds or uses a client secret. |
| GJ-004 | Important | Sync exceptions could leave todos stuck in `SYNCING` | Fixed | Exception path now marks attempted sync todos as `FAILED`. |
| GJ-005 | Important | Failed todos were not included in retry flow | Fixed | Sync now includes `FAILED` todos and pending badge count includes `PENDING` + `FAILED`. |
| GJ-006 | Important | Repository sync fetched only first page | Fixed | Repo sync now paginates through all pages (`per_page=100`) until exhausted. |
| GJ-007 | Important | No unit/instrumented tests in source tree | Fixed | Added JVM tests for logout, sync recovery/retry, and multi-page repository sync. |

## Remaining Work

1. Optional: add UI countdown and copy-to-clipboard helper for device-flow user codes.

## New Test Coverage

- `app/src/test/java/com/gitjot/ui/auth/LoginViewModelTest.kt`
- `app/src/test/java/com/gitjot/data/repository/TodoRepositoryTest.kt`
- `app/src/test/java/com/gitjot/data/repository/RepositoryRepositoryImplTest.kt`

## UX/UI Improvements Implemented (2026-02-13)

- Sync Status Center: added modal status dashboard with per-state counts and retry/sync actions.
- First-Run Guided Setup: added 3-step onboarding screen and onboarding-complete persistence.
- Powerful List Controls: added todo filters (category/priority/sync), sort menu, and clear filters action.
- Gesture-Driven Todo Actions: added swipe right to queue sync and swipe left to delete with undo snackbar.
- Improved Empty/Loading States: added richer empty states and skeleton loaders for repositories and todos.
