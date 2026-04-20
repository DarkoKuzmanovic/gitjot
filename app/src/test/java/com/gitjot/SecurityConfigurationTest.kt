package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testBackupRulesExcludesEncryptedSharedPreferences() {
        // Resolve project root taking into account execution context
        val baseDir = System.getProperty("user.dir") ?: ""
        val appDir = if (baseDir.endsWith("app")) baseDir else "$baseDir/app"

        val backupRulesFile = File("$appDir/src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File("$appDir/src/main/res/xml/data_extraction_rules.xml")

        assertTrue("backup_rules.xml does not exist", backupRulesFile.exists())
        assertTrue("data_extraction_rules.xml does not exist", dataExtractionRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        val expectedPrefsFile = "${TokenManager.PREFS_NAME}.xml"

        // Verify that the correct EncryptedSharedPreferences file is excluded from backups
        assertTrue(
            "backup_rules.xml must exclude $expectedPrefsFile",
            backupRulesContent.contains(expectedPrefsFile)
        )
        assertTrue(
            "data_extraction_rules.xml must exclude $expectedPrefsFile",
            dataExtractionRulesContent.contains(expectedPrefsFile)
        )

        // Verify that the legacy unencrypted file is no longer explicitly referenced
        // Using quotes around the filename to prevent false positives when checking strings
        assertFalse(
            "backup_rules.xml should not contain legacy \"auth_prefs.xml\"",
            backupRulesContent.contains("\"auth_prefs.xml\"")
        )
        assertFalse(
            "data_extraction_rules.xml should not contain legacy \"auth_prefs.xml\"",
            dataExtractionRulesContent.contains("\"auth_prefs.xml\"")
        )
    }
}
