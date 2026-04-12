## 2024-05-20 - Exclude EncryptedSharedPreferences from Android Backup
**Vulnerability:** The Android `allowBackup=true` setting backs up `secure_auth_prefs.xml` containing `EncryptedSharedPreferences`. However, upon restoration to a new device, the keystore keys used to encrypt this file are not restored. This leads to a `SecurityException` and fatal app crash.
**Learning:** `EncryptedSharedPreferences` creates an XML file by appending `.xml` to the provided filename. This filename must be explicitly excluded in both `backup_rules.xml` and `data_extraction_rules.xml`.
**Prevention:** Wrote a test `SecurityConfigurationTest` to assert that the `PREFS_NAME` from `TokenManager` is excluded in both XML rule files and that no legacy names are retained.
