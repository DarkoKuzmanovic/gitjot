# GitJot

Android app for capturing todos and syncing them to GitHub TODO.md files.

## Commands

- `./gradlew assembleDebug` — Build debug APK
- `./gradlew test` — Run unit tests
- `./gradlew connectedAndroidTest` — Run instrumented tests
- `./gradlew clean` — Clean build outputs

## Architecture

- Android app in `app/` using MVVM + Repository pattern
- UI built with Jetpack Compose
- Offline-first local persistence with Room
- Network sync with GitHub via Retrofit/OkHttp

## Conventions

- Kotlin + Compose only (no XML layouts)
- ViewModels expose `StateFlow`
- Dependency injection via Hilt
- Keep sync state workflow: `PENDING → SYNCING → SYNCED/FAILED/CONFLICT`

## Lessons Learned

### 2026-02-13: Gradle language server stuck in VS Code

**Problem:** Gradle language server reported no connection and initialization hung.
**Root cause:** Java runtime was 1.8 and `JAVA_HOME` pointed to an invalid directory; project requires Java 17.
**Solution:** Install/configure JDK 17+ and point VS Code/Gradle to that JDK.
**Prevention:** Verify `java -version`, `echo $JAVA_HOME`, and `./gradlew --version` before troubleshooting IDE language server issues.

### 2026-02-14: Gradle 9 unsafe lock error on kapt classpath

**Problem:** Gradle sync failed during configuration with `Resolution of ... _kaptClasspath was attempted without an exclusive lock`.
**Root cause:** `kapt` configuration for Android tests conflicted with Gradle 9's stricter unsafe-configuration resolution checks.
**Solution:** Removed `kapt` plugin usage and migrated Room annotation processing to `ksp`.
**Prevention:** Prefer `ksp` over `kapt` in this project, especially on newer Gradle versions.

### 2026-02-14: AGP built-in Kotlin conflicts during migration

**Problem:** After removing deprecated `android.builtInKotlin=false`, configuration failed with Kotlin extension/source-set conflicts.
**Root cause:** AGP 9 built-in Kotlin conflicted with explicit `org.jetbrains.kotlin.android` plugin usage, and KSP still contributed generated sources through Kotlin source sets.
**Solution:** Removed explicit Kotlin Android plugin application and set `android.disallowKotlinSourceSets=false` for KSP compatibility.
**Prevention:** On AGP 9+, avoid applying `org.jetbrains.kotlin.android` manually and validate KSP compatibility with built-in Kotlin defaults.

### 2026-02-14: Todo sync spinner never completes

**Problem:** Tapping the sync/upload button on the todo list showed a spinner that never stopped.
**Root cause:** `TodoRepository.syncTodos()` used `Flow.collect` to fetch pending todos, which never completes for Room flows.
**Solution:** Replaced continuous collection with a one-shot snapshot using `first()`.
**Prevention:** In suspend sync operations, never use unbounded `collect` for one-time reads from Room `Flow`; use `first()`/`firstOrNull()`.
