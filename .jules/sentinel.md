## 2025-02-15 - Android Backup Vulnerability Exposing EncryptedSharedPreferences

**Vulnerability:** The application was configured with `android:allowBackup="true"`, and the backup configuration incorrectly excluded the legacy unencrypted preferences file (`auth_prefs.xml`) instead of the active `EncryptedSharedPreferences` file (`secure_auth_prefs.xml`).

**Learning:** `EncryptedSharedPreferences` appends `.xml` to the provided filename when persisting to disk. While the file content is encrypted, restoring it on another device without access to the original Android Keystore (which is hardware-backed and not transferred during backup) results in an unrecoverable `SecurityException` crash during app startup when the system attempts to decrypt the preferences. Additionally, allowing backups of sensitive data increases the attack surface if the backup destination is compromised.

**Prevention:** Always set `android:allowBackup="false"` to prevent backup extraction vulnerabilities. When using `EncryptedSharedPreferences`, the underlying `.xml` file (e.g., `secure_auth_prefs.xml`) must be explicitly excluded in both `backup_rules.xml` and `data_extraction_rules.xml` to prevent fatal crashes upon app restore. Enforce these configurations programmatically via unit tests checking the `AndroidManifest.xml` and backup configuration files.
