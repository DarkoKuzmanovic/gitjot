# Sentinel's Security Journal

## 2026-02-14 - EncryptedSharedPreferences Backup Crash Risk
**Vulnerability:** The `EncryptedSharedPreferences` file `secure_auth_prefs.xml` was included in Android auto-backup, but the Keystore keys required to decrypt it are device-bound and not backed up.
**Learning:** Restoring an encrypted shared preferences file on a new device (or after factory reset) without the matching Keystore keys causes `EncryptedSharedPreferences.create` to fail, leading to app crashes or data inaccessibility.
**Prevention:** Explicitly exclude the underlying XML file of any `EncryptedSharedPreferences` instance in `backup_rules.xml` and `data_extraction_rules.xml`. Use a unit test to verify that the preference filename is present in the exclusion list.
