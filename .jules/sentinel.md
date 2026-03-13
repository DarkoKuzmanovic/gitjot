# Sentinel's Journal

## 2025-05-22 - EncryptedSharedPreferences Backup Inclusion
**Vulnerability:** The `EncryptedSharedPreferences` file `secure_auth_prefs.xml` was implicitly included in Android backups because exclusion rules in `backup_rules.xml` and `data_extraction_rules.xml` still targeted the legacy filename `auth_prefs.xml`.
**Learning:** When migrating storage (e.g., from DataStore or standard SharedPreferences to EncryptedSharedPreferences) or renaming preference files, backup rules must be manually updated. Restoring encrypted preferences without the Keystore key (which is not backed up) leads to crashes or data loss.
**Prevention:** Added a unit test `SecurityConfigurationTest.kt` that dynamically verifies that the active preference filename defined in `TokenManager` is explicitly excluded in the backup configuration XML files.
