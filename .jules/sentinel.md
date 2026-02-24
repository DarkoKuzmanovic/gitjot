# Sentinel Journal

## 2026-02-24 - EncryptedSharedPreferences Backup Crash
**Vulnerability:** `EncryptedSharedPreferences` creates a file (e.g., `secure_auth_prefs.xml`) that relies on Keystore keys. If this file is included in Android Auto Backup, restoring it on a new device crashes the app because the Keystore keys are not backed up. The previous configuration excluded `auth_prefs.xml` (legacy) but missed the new secure file.
**Learning:** Renaming preference files (e.g., during migration to `EncryptedSharedPreferences`) requires updating `backup_rules.xml` and `data_extraction_rules.xml`.
**Prevention:** Added `SecurityConfigurationTest.kt` to enforce that the `TokenManager.PREFS_NAME` is explicitly excluded in backup rules.
