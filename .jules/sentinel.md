## 2026-02-22 - EncryptedSharedPreferences Backup Crash
**Vulnerability:** `EncryptedSharedPreferences` files (e.g., `secure_auth_prefs.xml`) were being included in Android backups, leading to crashes on restore because the associated Keystore keys are not backed up.
**Learning:** `EncryptedSharedPreferences` uses device-bound keys. Restoring the encrypted file on a different device (or same device after reset) makes it unreadable and crashes the app.
**Prevention:** Explicitly exclude `EncryptedSharedPreferences` files in `backup_rules.xml` and `data_extraction_rules.xml`. Added `SecurityConfigurationTest` to automatically verify this exclusion.
