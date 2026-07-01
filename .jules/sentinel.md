## 2026-07-01 - EncryptedSharedPreferences and Android Backup Restore Crash
**Vulnerability:** Android app data backup could back up EncryptedSharedPreferences files, causing fatal SecurityExceptions when restored on a new device due to missing Keystore keys.
**Learning:** EncryptedSharedPreferences appends a `.xml` extension to the preference name when creating the underlying storage file. This combined name (e.g., `secure_auth_prefs.xml`) must be used in Android backup exclusion rules. The previous rule `auth_prefs.xml` did not match the new `secure_auth_prefs.xml` file.
**Prevention:** Always verify that the exact filename (with `.xml` extension) used for EncryptedSharedPreferences is explicitly excluded in both `backup_rules.xml` and `data_extraction_rules.xml`.
