## 2026-02-14 - EncryptedSharedPreferences Backup Exclusion
**Vulnerability:** `EncryptedSharedPreferences` file `secure_auth_prefs.xml` was included in Android auto-backups. This causes crashes on restore because the encryption key is device-bound and not backed up.
**Learning:** Developers often forget that encrypted storage files require explicit exclusion from backups, unlike standard SharedPreferences where backup is usually desired.
**Prevention:** Always exclude `EncryptedSharedPreferences` files from `backup_rules.xml` and `data_extraction_rules.xml`. Use a unit test to enforce this configuration consistency between the code and backup rules.
