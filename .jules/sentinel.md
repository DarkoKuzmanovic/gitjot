
## 2025-05-18 - [CRITICAL] Fix production authentication bypass
**Vulnerability:** Development mock login backdoor was exposed and accessible in production builds.
**Learning:** Development backdoors or mock authentication mechanisms (e.g., mock login) must be conditionally excluded from production builds using `BuildConfig.DEBUG` checks at both the UI and business logic levels.
**Prevention:** Ensure mock tokens are managed using `buildConfigField` in `app/build.gradle.kts` (defined in the `debug` build type and set to `null` in `defaultConfig`), and check `BuildConfig.DEBUG` in UI/ViewModel.
