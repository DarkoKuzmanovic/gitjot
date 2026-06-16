package com.gitjot.security

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getProjectFile(relativePath: String): File {
        val userDir = System.getProperty("user.dir") ?: ""
        // Handle running from the project root or the app module
        val basePath = if (userDir.endsWith("app")) "" else "app/"
        return File(userDir, "$basePath$relativePath")
    }

    @Test
    fun testAllowBackupIsDisabled() {
        val manifestFile = getProjectFile("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue(
            "AndroidManifest.xml must set android:allowBackup=\"false\" to prevent token extraction via ADB or cloud backups",
            manifestContent.contains("android:allowBackup=\"false\"")
        )
        assertFalse(
            "AndroidManifest.xml must NOT set android:allowBackup=\"true\"",
            manifestContent.contains("android:allowBackup=\"true\"")
        )
    }

    @Test
    fun testSecureAuthPrefsIsExcludedFromBackups() {
        // Read TokenManager.PREFS_NAME via reflection
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val targetXmlFile = "$prefsName.xml"

        // 1. Verify backup_rules.xml
        val backupRulesFile = getProjectFile("src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()
        assertTrue(
            "backup_rules.xml must exclude the encrypted preferences file ($targetXmlFile)",
            backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$targetXmlFile\" />")
        )
        assertFalse(
            "backup_rules.xml must NOT exclude the legacy auth_prefs.xml",
            backupRulesContent.contains("\"auth_prefs.xml\"")
        )

        // 2. Verify data_extraction_rules.xml
        val dataExtractionRulesFile = getProjectFile("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())

        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertTrue(
            "data_extraction_rules.xml must exclude the encrypted preferences file ($targetXmlFile)",
            dataExtractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$targetXmlFile\" />")
        )
        assertFalse(
            "data_extraction_rules.xml must NOT exclude the legacy auth_prefs.xml",
            dataExtractionRulesContent.contains("\"auth_prefs.xml\"")
        )
    }
}
