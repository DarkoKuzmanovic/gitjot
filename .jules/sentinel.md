## 2026-02-14 - EncryptedSharedPreferences Backup Inclusion
**Vulnerability:** The `EncryptedSharedPreferences` file (`secure_auth_prefs.xml`) was included in Android backups by default. Restoring this file on a new device (or after factory reset) causes a crash because the Keystore keys required to decrypt it are not restored.
**Learning:** Developers often forget to exclude new preference files from `backup_rules.xml` and `data_extraction_rules.xml`.
**Prevention:** Added a unit test (`SecurityConfigurationTest.kt`) that scans the backup configuration XMLs to ensure the current auth preference file is explicitly excluded.
