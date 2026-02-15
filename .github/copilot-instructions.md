# GitJot - Copilot Instructions

## Project Overview

GitJot is an Android application that allows users to quickly capture todo items and commit them directly to TODO.md files in their GitHub repositories.

## Current State

Core MVP is implemented with:
- Authentication (mock OAuth for development)
- Repository browsing and search
- Todo CRUD operations
- Sync to GitHub as Markdown
- Offline-first architecture with Room

Remaining: Real OAuth, conflict detection, background sync, templates, batch operations, comprehensive testing.

## Specification Document

The `github-todo-app-spec.md` file (54KB) contains the complete technical design including:
- Data models (Kotlin data classes)
- Architecture (MVVM with Repository pattern)
- UI/UX specifications
- API integration details
- Offline/sync strategy
- Security considerations

When implementing features, always reference this specification for:
- Expected data structures and their fields
- Navigation flows between screens
- Business logic requirements
- GitHub API integration patterns

## Technology Stack (Planned)

- **Language:** Kotlin
- **Architecture:** MVVM with Repository pattern
- **UI:** Jetpack Compose
- **Networking:** Retrofit + OkHttp
- **Database:** Room
- **Dependency Injection:** Hilt
- **Async:** Coroutines + Flow
- **Authentication:** OAuth 2.0 (GitHub)

## Key Architectural Decisions

1. **Offline-first design**: All todos stored locally in Room database, synced to GitHub when network available
2. **Repository pattern**: Abstracts data sources (Room + GitHub API) behind unified interface
3. **Markdown formatting**: Todos committed to GitHub in Markdown format with category headers and priority indicators
4. **Conflict resolution**: File changes detected via commit SHA comparison; conflicts surfaced to user

## Build, Test & Lint

**Build:**
```bash
./gradlew assembleDebug          # Debug build
./gradlew assembleRelease        # Release build
```

**Run Tests:**
```bash
./gradlew test                   # Run unit tests
./gradlew testDebugUnitTest      # Run debug unit tests only
./gradlew connectedAndroidTest   # Run instrumented tests (requires device/emulator)
```

**Clean:**
```bash
./gradlew clean
```

## Implementation Guidelines

When implementing features:
- Follow the exact data model structure defined in the spec (don't add/remove fields without reason)
- Respect the sync status workflow: PENDING → SYNCING → SYNCED/FAILED/CONFLICT
- Use the specified category and priority enums (TodoCategory, Priority)
- Implement error handling for all GitHub API calls (rate limits, network failures, auth errors)
- All UI is Compose - no XML layouts
- Use Hilt for dependency injection (@HiltViewModel, @Inject)
- Repository pattern abstracts data sources (Room + GitHub API)
- ViewModels expose StateFlows, UI collects as state
