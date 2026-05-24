package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getProjectDir(): String {
        val userDir = System.getProperty("user.dir") ?: ""
        return if (userDir.endsWith("/app")) {
            "src/main"
        } else {
            "app/src/main"
        }
    }

    @Test
    fun testAllowBackupIsFalse() {
        val manifestFile = File("${getProjectDir()}/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue("android:allowBackup must be false for security", manifestContent.contains("android:allowBackup=\"false\""))
    }

    @Test
    fun testBackupRulesExcludeSecureAuthPrefs() {
        val backupRulesFile = File("${getProjectDir()}/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())

        val content = backupRulesFile.readText()

        // Use Java reflection to access the private PREFS_NAME
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val expectedExclusion = "$prefsName.xml"

        assertTrue("backup_rules.xml must exclude $expectedExclusion", content.contains("path=\"$expectedExclusion\""))
        assertFalse("Legacy auth_prefs.xml should not be excluded", content.contains("\"auth_prefs.xml\""))
    }

    @Test
    fun testDataExtractionRulesExcludeSecureAuthPrefs() {
        val dataExtractionRulesFile = File("${getProjectDir()}/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())

        val content = dataExtractionRulesFile.readText()

        // Use Java reflection to access the private PREFS_NAME
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val expectedExclusion = "$prefsName.xml"

        assertTrue("data_extraction_rules.xml must exclude $expectedExclusion", content.contains("path=\"$expectedExclusion\""))
        assertFalse("Legacy auth_prefs.xml should not be excluded", content.contains("\"auth_prefs.xml\""))
    }
}
