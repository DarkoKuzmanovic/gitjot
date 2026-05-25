## 2026-02-14 - Backup Vulnerability Fix
**Vulnerability:** `android:allowBackup="true"` was enabled and EncryptedSharedPreferences was incorrectly excluded as `auth_prefs.xml` instead of `secure_auth_prefs.xml` in Android backup rules.
**Learning:** EncryptedSharedPreferences append `.xml` to the `PREFS_NAME`. Enabling `allowBackup` allows extraction of tokens via ADB or cloud backups. Furthermore, restoring a backup with `EncryptedSharedPreferences` on a new device will crash the app with a `SecurityException` because the Keystore keys are not backed up.
**Prevention:** `android:allowBackup="false"` should be explicitly set, and exclusion rules should match the actual filename with `.xml` appended to prevent crashes and ensure tokens are not backed up.
