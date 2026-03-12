# GitJot — GitHub Todo Android App

Android app for capturing todos and syncing them to `TODO.md` files in GitHub repositories.

## Quick Reference

| What | Command |
|------|---------|
| Build debug APK | `./gradlew assembleDebug` |
| Run unit tests | `./gradlew testDebugUnitTest` |
| Instrumented tests | `./gradlew connectedAndroidTest` |
| Full build | `./gradlew build` |
| Build + install + launch | `./scripts/run-android.sh` |
| Clean | `./gradlew clean` |

## Architecture

```
app/src/main/java/com/gitjot/
  ├── data/
  │   ├── local/       Room database, DAOs, entities
  │   ├── remote/      Retrofit services (GitHub, OAuth), DTOs
  │   └── repository/  Repository implementations
  ├── di/              Hilt dependency modules
  ├── ui/
  │   ├── auth/        Login screen + ViewModel
  │   ├── repos/       Repository list screen
  │   ├── todos/       Todo CRUD screens + ViewModels
  │   ├── theme/       Material 3 colors & typography
  │   └── navigation/  Compose navigation (Screen sealed class)
  └── util/            TokenManager, session helpers
```

- **Kotlin**, Jetpack Compose (Material 3), MVVM + Repository pattern
- **DI**: Hilt. **DB**: Room. **Network**: Retrofit + OkHttp. **Async**: Coroutines + Flow
- **Auth**: GitHub Device Flow OAuth, EncryptedSharedPreferences for tokens
- **Build**: Gradle with KSP, AGP 9.0, JDK 17, minSdk 26, targetSdk 34

## Conventions

- 100% Compose UI — no XML layouts
- ViewModels expose `StateFlow`, UI collects via `.collectAsState()`
- `Result<T>` for suspend functions returning success/failure
- Private state: `_field` with public `field` via `.asStateFlow()`
- Entity fields: camelCase. DB tables: snake_case
- Never store tokens in DataStore — use EncryptedSharedPreferences only
