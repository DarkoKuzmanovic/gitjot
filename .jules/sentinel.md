## 2026-10-27 - [Migration from DataStore to EncryptedSharedPreferences]
**Vulnerability:** GitHub access token stored in plain text via `DataStore`.
**Learning:** Migrating storage backend (DataStore -> EncryptedSharedPreferences) for security causes data loss (logout) if no migration strategy is implemented.
**Prevention:** Plan for data migration when changing storage mechanisms, or accept data loss for critical security fixes in early-stage apps.
