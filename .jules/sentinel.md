## 2023-10-27 - EncryptedSharedPreferences Backup Extraction Vulnerability
**Vulnerability:** Application allows backup of `EncryptedSharedPreferences`, which when restored on a different device crashes due to missing Keystore keys and leaks token data.
**Learning:** `EncryptedSharedPreferences` appends `.xml` to the file name and crashes on restore if keys are missing.
**Prevention:** Explicitly disable backup in `AndroidManifest.xml` via `android:allowBackup="false"` and ensure the appended `.xml` file is excluded in both `backup_rules.xml` and `data_extraction_rules.xml`.
