## 2023-10-27 - [Fix] Mock Token in Production Vulnerability
**Vulnerability:** The mock login feature was accessible in production builds because the MOCK_TOKEN was hardcoded and not conditionalized.
**Learning:** Development backdoors (like mock login) must be conditionally excluded from production builds at both the UI and business logic levels.
**Prevention:** Use `BuildConfig.DEBUG` checks and manage mock tokens using `buildConfigField` in `app/build.gradle.kts` to ensure they are set to `null` in `defaultConfig` and only populated in `debug` builds.
