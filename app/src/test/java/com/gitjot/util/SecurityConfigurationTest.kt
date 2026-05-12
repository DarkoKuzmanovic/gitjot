package com.gitjot.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths

class SecurityConfigurationTest {

    private fun getFileContent(relativePath: String): String {
        val userDir = System.getProperty("user.dir") ?: ""
        val path = if (userDir.endsWith("app")) {
            Paths.get(userDir, relativePath.removePrefix("app/"))
        } else {
            Paths.get(userDir, relativePath)
        }
        return String(Files.readAllBytes(path))
    }

    @Test
    fun testManifestBackupDisabled() {
        val manifestContent = getFileContent("app/src/main/AndroidManifest.xml")
        assertTrue("android:allowBackup must be disabled to prevent ADB token extraction", manifestContent.contains("android:allowBackup=\"false\""))
    }

    @Test
    fun testBackupRulesExcludeEncryptedPrefs() {
        val backupRulesContent = getFileContent("app/src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesContent = getFileContent("app/src/main/res/xml/data_extraction_rules.xml")

        // Retrieve private PREFS_NAME from TokenManager via reflection
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String

        val expectedPrefFile = "$prefsName.xml"

        assertTrue("backup_rules.xml must exclude the correct EncryptedSharedPreferences file", backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedPrefFile\" />"))
        assertTrue("data_extraction_rules.xml must exclude the correct EncryptedSharedPreferences file", dataExtractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedPrefFile\" />"))

        // Ensure legacy strings are removed
        assertFalse("Legacy backup rules still refer to auth_prefs.xml", backupRulesContent.contains("\"auth_prefs.xml\""))
        assertFalse("Legacy data extraction rules still refer to auth_prefs.xml", dataExtractionRulesContent.contains("\"auth_prefs.xml\""))
    }
}
