## 2024-03-15 - [EncryptedSharedPreferences Backup Crash]
**Vulnerability:** Android backups were attempting to backup `secure_auth_prefs.xml` which contains keys encrypted by the Android Keystore.
**Learning:** When a device is restored from a backup, the Keystore keys are not restored. If an app attempts to read `EncryptedSharedPreferences` backed by missing Keystore keys, the app will crash on startup. `EncryptedSharedPreferences` files must explicitly be excluded from backup rules.
**Prevention:** Always explicitly exclude `EncryptedSharedPreferences` files from Android backups via `backup_rules.xml` and `data_extraction_rules.xml`, and write unit tests to enforce this configuration constraint.
