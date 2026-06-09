1. **Fix AndroidManifest.xml**: Set `android:allowBackup="false"` to prevent token extraction and EncryptedSharedPreferences restore crashes.
2. **Update Backup Rules**: Modify `backup_rules.xml` and `data_extraction_rules.xml` to exclude `secure_auth_prefs.xml` instead of `auth_prefs.xml`.
3. **Write SecurityConfigurationTest**: Create a unit test `SecurityConfigurationTest.kt` to enforce `allowBackup="false"` and proper backup exclusion of `TokenManager.PREFS_NAME + ".xml"`.
4. **Create Sentinel Journal**: Create `.jules/sentinel.md` and add the learning about `allowBackup` and EncryptedSharedPreferences.
5. **Run Tests**: Execute tests using `./gradlew testDebugUnitTest`.
6. **Complete pre-commit steps to ensure proper testing, verification, review, and reflection are done.**
7. **Submit Changes**: Submit the PR with Sentinel template.
