# Sentinel's Journal

## 2026-02-15 - EncryptedSharedPreferences Backup Exclusion
**Vulnerability:** `EncryptedSharedPreferences` creates a file (e.g., `secure_auth_prefs.xml`) that uses Keystore keys. By default, Android backs up shared preferences. Restoring this file on a new device (where Keystore keys are missing) causes crashes or data corruption.
**Learning:** Simply using `EncryptedSharedPreferences` is not enough; the underlying storage file must be explicitly excluded from `backup_rules.xml` and `data_extraction_rules.xml`.
**Prevention:** Added `SecurityConfigurationTest` to enforce that the file defined in `TokenManager.PREFS_NAME` is always excluded in backup rules.
