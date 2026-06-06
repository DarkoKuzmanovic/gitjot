## 2024-05-24 - Android Backup Vulnerability with EncryptedSharedPreferences
**Vulnerability:** The app had `android:allowBackup="true"` and excluded the wrong preference file (`auth_prefs.xml` instead of `secure_auth_prefs.xml`) from Android backups.
**Learning:** `EncryptedSharedPreferences` appends `.xml` to its filename. If backed up without its Keystore keys and restored on a new device, it causes a fatal `SecurityException` upon app startup because the encrypted data cannot be decrypted.
**Prevention:** Explicitly set `android:allowBackup="false"` in `AndroidManifest.xml` when using `EncryptedSharedPreferences` for critical authentication tokens, and enforce this via automated JUnit tests.
