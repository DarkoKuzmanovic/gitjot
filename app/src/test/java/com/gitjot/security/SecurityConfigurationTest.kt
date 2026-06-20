package com.gitjot.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import com.gitjot.util.TokenManager

class SecurityConfigurationTest {

    @Test
    fun testAllowBackupIsFalse() {
        val manifestPath = getProjectFilePath("app/src/main/AndroidManifest.xml")
        val manifestFile = File(manifestPath)
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue("android:allowBackup should be false to prevent extraction of tokens",
            manifestContent.contains("android:allowBackup=\"false\""))
        assertFalse("android:allowBackup should not be true",
            manifestContent.contains("android:allowBackup=\"true\""))
    }

    @Test
    fun testSecureAuthPrefsExcludedFromBackup() {
        // Reflectively get the PREFS_NAME from TokenManager
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val expectedExcludedFile = "$prefsName.xml"

        // Check backup_rules.xml
        val backupRulesPath = getProjectFilePath("app/src/main/res/xml/backup_rules.xml")
        val backupRulesFile = File(backupRulesPath)
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())
        val backupRulesContent = backupRulesFile.readText()
        assertTrue("backup_rules.xml must exclude $expectedExcludedFile",
            backupRulesContent.contains("path=\"$expectedExcludedFile\""))
        assertFalse("backup_rules.xml must not exclude the legacy auth_prefs.xml",
            backupRulesContent.contains("path=\"auth_prefs.xml\""))

        // Check data_extraction_rules.xml
        val dataExtractionRulesPath = getProjectFilePath("app/src/main/res/xml/data_extraction_rules.xml")
        val dataExtractionRulesFile = File(dataExtractionRulesPath)
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertTrue("data_extraction_rules.xml must exclude $expectedExcludedFile",
            dataExtractionRulesContent.contains("path=\"$expectedExcludedFile\""))
        assertFalse("data_extraction_rules.xml must not exclude the legacy auth_prefs.xml",
            dataExtractionRulesContent.contains("path=\"auth_prefs.xml\""))
    }

    private fun getProjectFilePath(relativePath: String): String {
        // Handle differences in working directory (e.g., CI vs local execution)
        val userDir = System.getProperty("user.dir") ?: ""

        // If we're already running from inside the app module
        if (userDir.endsWith("/app")) {
            return relativePath.removePrefix("app/")
        }

        // If we're running from the project root
        return "$userDir/$relativePath"
    }
}
