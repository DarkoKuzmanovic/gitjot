## 2026-03-24 - SecureAuthPrefs Backup Crash
**Vulnerability:** DataExtractionRules and BackupRules were pointing to the legacy `auth_prefs.xml` instead of the current `secure_auth_prefs.xml`. If the actual `secure_auth_prefs.xml` file is included in cloud backups, it leads to a fatal SecurityException crash upon application restore since the associated Keystore keys are not backed up.
**Learning:** When migrating Android SharedPreferences to EncryptedSharedPreferences, the underlying file name must be explicitly updated in `backup_rules.xml` and `data_extraction_rules.xml`.
**Prevention:** Wrote `SecurityConfigurationTest.kt` to enforce that the value of `TokenManager.PREFS_NAME` is strictly excluded in both backup configuration files.
