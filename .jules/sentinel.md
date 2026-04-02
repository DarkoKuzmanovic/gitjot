## 2023-10-27 - EncryptedSharedPreferences Backup Exclusion Crash

**Vulnerability:** EncryptedSharedPreferences creates its storage file by appending '.xml' to the provided PREFS_NAME. If the file is backed up and restored to a new device (or after uninstall/reinstall), the application crashes with a `SecurityException` because the required Android Keystore keys used to decrypt the file are not backed up.
**Learning:** We migrated to EncryptedSharedPreferences (from `auth_prefs` to `secure_auth_prefs`) but the Android backup exclusion rules were not updated to reflect the new filename.
**Prevention:** Always explicitly exclude the exact filename (including the `.xml` extension) used by `EncryptedSharedPreferences` in both `backup_rules.xml` and `data_extraction_rules.xml`. Write unit tests to parse the XML configuration and verify the current `PREFS_NAME` is properly excluded.
