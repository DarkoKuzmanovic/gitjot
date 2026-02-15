# GitJot

GitJot is an Android app for capturing todos and syncing them to a `TODO.md` file in your GitHub repositories.

## Status

GitJot is in active MVP development.

Implemented:

- GitHub login via Device Flow (with a development Mock Login fallback)
- Repository browse/search and favorites
- Todo create/edit/delete
- Category and priority support
- Offline-first local persistence (Room)
- Markdown sync to GitHub with sync status indicators

Planned next:

- Conflict detection and resolution UX
- Background sync improvements
- Expanded error handling and test coverage

## Features

- 🔐 GitHub Device Flow authentication (`github.client.id` based)
- 🧪 Mock Login for local development without GitHub credentials
- 📁 Repository browsing, search, and favorites
- ✅ Todo CRUD with categories and priorities
- 🔄 Sync todos to GitHub as formatted Markdown
- 💾 Offline-first architecture using Room

## Tech Stack

- Kotlin
- Jetpack Compose + Material 3
- MVVM + Repository pattern
- Hilt
- Room
- Retrofit + OkHttp
- Coroutines + Flow
- DataStore

## Requirements

- JDK 17
- Android SDK (API 34 compile/target, min API 26)
- Android Studio (recent stable version)

## Quick Start

1. Clone the repository.
2. Open the project in Android Studio.
3. Sync Gradle.
4. Run the app.

If you do not configure GitHub credentials, use **Mock Login (Development)** in the app.

## Optional: Enable Real GitHub Login

GitJot uses GitHub OAuth Device Flow.

1. Create a GitHub OAuth app and enable Device Flow.
2. Add your client ID to `local.properties`:

```properties
github.client.id=YOUR_CLIENT_ID
```

3. Sync and rebuild.

Detailed guide: [OAUTH_SETUP.md](OAUTH_SETUP.md)

## Build, Run, Test

Build debug APK:

```bash
./gradlew assembleDebug
```

Build + install on connected device/emulator:

```bash
./scripts/run-android.sh
```

Run tests:

```bash
./gradlew test
./gradlew connectedAndroidTest
```

## Project Structure

```text
app/src/main/java/com/gitjot/
├── data/         # local (Room), remote (GitHub API), repositories
├── di/           # Hilt modules
├── domain/       # domain models/use-cases
├── ui/           # Compose screens, ViewModels, navigation, theme
└── util/         # utility classes (token/session helpers, etc.)
```

## Todo Markdown Format

Example output committed to GitHub:

```markdown
# TODO

## FEATURE

- 🔴 High priority feature
- 🟡 Normal priority feature

## BUG

- 🔴 Critical bug fix needed

## DOCS

- 🟢 Low priority documentation update
```

## Additional Docs

- [github-todo-app-spec.md](github-todo-app-spec.md) — Full technical specification
- [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) — Build status and architecture summary
- [OAUTH_SETUP.md](OAUTH_SETUP.md) — Device Flow setup guide
- [OAUTH_IMPLEMENTATION.md](OAUTH_IMPLEMENTATION.md) — OAuth implementation details
- [AGENTS.md](AGENTS.md) — Project conventions and lessons learned

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE).
