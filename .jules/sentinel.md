# Sentinel's Journal

## 2026-02-14 - Stale Backup Configuration
**Vulnerability:** The Android backup rules (`backup_rules.xml`, `data_extraction_rules.xml`) excluded `auth_prefs.xml` but the application was actually using `secure_auth_prefs` (via `TokenManager`). This meant the encrypted preferences file containing the authentication token was being included in backups.
**Learning:** Renaming SharedPreferences files or migrating storage mechanisms requires updating `AndroidManifest.xml` reference files (backup rules). These are easily forgotten during refactors.
**Prevention:** Added `SecurityConfigurationTest.kt` which parses `TokenManager.kt` to find the actual preference file name and asserts that it is present in the backup exclusion rules. This automated check prevents future regression.
