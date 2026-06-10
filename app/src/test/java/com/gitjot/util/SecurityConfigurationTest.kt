package com.gitjot.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class SecurityConfigurationTest {

    private fun getProjectRootDir(): File {
        var currentDir = Paths.get("").toAbsolutePath().toFile()

        if (File(currentDir, "app/src/main").exists()) {
            return currentDir
        }

        if (File(currentDir, "src/main").exists()) {
            return currentDir.parentFile ?: currentDir
        }

        return currentDir
    }

    @Test
    fun `android allowBackup must be strictly false`() {
        val rootDir = getProjectRootDir()
        val manifestFile = File(rootDir, "app/src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml not found", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue(
            "android:allowBackup must be false for security",
            manifestContent.contains("android:allowBackup=\"false\"")
        )
        assertFalse(
            "android:allowBackup must not be true",
            manifestContent.contains("android:allowBackup=\"true\"")
        )
    }

    @Test
    fun `encrypted shared preferences must be explicitly excluded from backups`() {
        // Use reflection to get the private PREFS_NAME from TokenManager
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val prefsFileName = "$prefsName.xml"

        val rootDir = getProjectRootDir()
        val backupRulesFile = File(rootDir, "app/src/main/res/xml/backup_rules.xml")
        val extractionRulesFile = File(rootDir, "app/src/main/res/xml/data_extraction_rules.xml")

        assertTrue("backup_rules.xml not found", backupRulesFile.exists())
        assertTrue("data_extraction_rules.xml not found", extractionRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()
        val extractionRulesContent = extractionRulesFile.readText()

        // Verify the secure preferences file is excluded
        assertTrue(
            "Encrypted prefs ($prefsFileName) must be excluded in backup_rules.xml",
            backupRulesContent.contains("path=\"$prefsFileName\"")
        )
        assertTrue(
            "Encrypted prefs ($prefsFileName) must be excluded in data_extraction_rules.xml",
            extractionRulesContent.contains("path=\"$prefsFileName\"")
        )

        // Verify the legacy string is strictly removed
        assertFalse(
            "Legacy auth_prefs.xml should be strictly removed from backup_rules.xml",
            backupRulesContent.contains("\"auth_prefs.xml\"")
        )
        assertFalse(
            "Legacy auth_prefs.xml should be strictly removed from data_extraction_rules.xml",
            extractionRulesContent.contains("\"auth_prefs.xml\"")
        )
    }
}
