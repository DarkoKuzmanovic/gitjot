1. Update `app/src/main/AndroidManifest.xml` to set `android:allowBackup="false"`.
2. Update `app/src/main/res/xml/backup_rules.xml` to replace `auth_prefs.xml` with `secure_auth_prefs.xml`.
3. Update `app/src/main/res/xml/data_extraction_rules.xml` to replace `auth_prefs.xml` with `secure_auth_prefs.xml`.
4. Create `app/src/test/java/com/gitjot/util/SecurityConfigurationTest.kt` to enforce `android:allowBackup="false"` and the exclusion of `secure_auth_prefs.xml`.
5. Create `.jules/sentinel.md` journal entry to document the backup configuration vulnerability and prevention.
6. Complete pre-commit steps to ensure proper testing, verification, review, and reflection are done.
7. Submit the PR using the Sentinel format for a HIGH severity issue.
