## 2024-06-26 - EncryptedSharedPreferences Backup Crash
**Vulnerability:** The application was backing up an EncryptedSharedPreferences file without the associated Keystore keys, leading to a SecurityException and fatal crash upon app restore.
**Learning:** EncryptedSharedPreferences appends a '.xml' extension to the preference name (e.g., 'secure_auth_prefs' becomes 'secure_auth_prefs.xml'). If this combined name is not explicitly excluded in Android backup rules, restoring the backup on a new device or installation will crash the app because the Keystore keys are not backed up.
**Prevention:** Always use the full filename (with '.xml' extension) when excluding EncryptedSharedPreferences in `backup_rules.xml` and `data_extraction_rules.xml` to prevent fatal crashes upon restore.
