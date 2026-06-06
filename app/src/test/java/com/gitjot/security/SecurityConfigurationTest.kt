package com.gitjot.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getFile(relativePath: String): File {
        // Try src/main (if running from app module)
        var file = File("src/main/$relativePath")
        if (file.exists()) return file

        // Try app/src/main (if running from project root)
        file = File("app/src/main/$relativePath")
        if (file.exists()) return file

        // Fallback to resolving against user.dir
        val userDir = System.getProperty("user.dir") ?: ""
        return File(userDir, "app/src/main/$relativePath")
    }

    @Test
    fun testAllowBackupIsFalse() {
        val manifestFile = getFile("AndroidManifest.xml")
        assertTrue("AndroidManifest.xml not found at ${manifestFile.absolutePath}", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue(
            "android:allowBackup must be false to prevent extraction of EncryptedSharedPreferences.",
            manifestContent.contains("android:allowBackup=\"false\"")
        )
    }

    @Test
    fun testSecureAuthPrefsExcludedFromBackupRules() {
        val backupRulesFile = getFile("res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml not found at ${backupRulesFile.absolutePath}", backupRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()
        assertTrue(
            "secure_auth_prefs.xml must be explicitly excluded in backup_rules.xml.",
            backupRulesContent.contains("\"secure_auth_prefs.xml\"")
        )
        assertFalse(
            "Legacy auth_prefs.xml should not be in backup_rules.xml.",
            backupRulesContent.contains("\"auth_prefs.xml\"")
        )
    }

    @Test
    fun testSecureAuthPrefsExcludedFromDataExtractionRules() {
        val extractionRulesFile = getFile("res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml not found at ${extractionRulesFile.absolutePath}", extractionRulesFile.exists())

        val extractionRulesContent = extractionRulesFile.readText()
        assertTrue(
            "secure_auth_prefs.xml must be explicitly excluded in data_extraction_rules.xml.",
            extractionRulesContent.contains("\"secure_auth_prefs.xml\"")
        )
        assertFalse(
            "Legacy auth_prefs.xml should not be in data_extraction_rules.xml.",
            extractionRulesContent.contains("\"auth_prefs.xml\"")
        )
    }
}
