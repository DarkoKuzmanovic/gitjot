package com.gitjot.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class SecurityConfigurationTest {

    @Test
    fun testAllowBackupIsFalse() {
        val manifestFile = getProjectFile("app/src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue(
            "android:allowBackup must be explicitly set to false to prevent data extraction vulnerabilities",
            manifestContent.contains("android:allowBackup=\"false\"")
        )
        assertFalse(
            "android:allowBackup must NOT be set to true",
            manifestContent.contains("android:allowBackup=\"true\"")
        )
    }

    @Test
    fun testSecureAuthPrefsIsExcludedInBackupRules() {
        val backupRulesFile = getProjectFile("app/src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()

        // We use exact string matching to avoid false positives with substrings
        assertTrue(
            "secure_auth_prefs.xml must be excluded in backup_rules.xml to prevent crashes on restore",
            backupRulesContent.contains("\"secure_auth_prefs.xml\"")
        )
        assertFalse(
            "legacy auth_prefs.xml should not be the only excluded file",
            backupRulesContent.contains("\"auth_prefs.xml\"")
        )
    }

    @Test
    fun testSecureAuthPrefsIsExcludedInDataExtractionRules() {
        val dataExtractionRulesFile = getProjectFile("app/src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())

        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        // We use exact string matching to avoid false positives with substrings
        assertTrue(
            "secure_auth_prefs.xml must be excluded in data_extraction_rules.xml to prevent extraction",
            dataExtractionRulesContent.contains("\"secure_auth_prefs.xml\"")
        )
        assertFalse(
            "legacy auth_prefs.xml should not be the only excluded file",
            dataExtractionRulesContent.contains("\"auth_prefs.xml\"")
        )
    }

    private fun getProjectFile(relativePath: String): File {
        val userDir = System.getProperty("user.dir") ?: ""
        var file = Paths.get(userDir, relativePath).toFile()
        if (!file.exists()) {
            // CI might run the test from the app/ directory directly
            file = Paths.get(userDir, relativePath.removePrefix("app/")).toFile()
        }
        return file
    }
}
