# Contributing to GitJot

Thanks for contributing.

## Development Setup

1. Fork and clone the repository.
2. Open the project in Android Studio.
3. Ensure JDK 17 is configured.
4. Sync Gradle and run the app.

If you are not configuring a GitHub OAuth app locally, use **Mock Login (Development)**.

## Build and Test

- Build debug APK: `./gradlew assembleDebug`
- Run unit tests: `./gradlew test`
- Run instrumented tests: `./gradlew connectedAndroidTest`

## Code Guidelines

- Keep changes focused and minimal.
- Follow existing architecture: MVVM + Repository pattern.
- Use Compose for UI (no XML layouts).
- Keep sync status flow intact: `PENDING -> SYNCING -> SYNCED/FAILED/CONFLICT`.
- Add or update tests for behavior you change when practical.

## Pull Requests

- Describe what changed and why.
- Include testing notes (what you ran).
- Link related issues when applicable.
- Keep PRs small and reviewable.

## Reporting Issues

When filing bugs, include:

- Expected behavior
- Actual behavior
- Steps to reproduce
- Device/emulator info and Android version
- Relevant logs or screenshots
