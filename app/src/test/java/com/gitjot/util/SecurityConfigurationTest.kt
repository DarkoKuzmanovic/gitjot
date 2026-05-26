package com.gitjot.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getProjectRootDir(): File {
        // Handle differences between CI and local execution
        var rootDir = File("app/src/main")
        if (!rootDir.exists()) {
            rootDir = File("src/main")
        }
        if (!rootDir.exists()) {
            rootDir = File(System.getProperty("user.dir") ?: "").resolve("app/src/main")
        }
        return rootDir
    }

    @Test
    fun `android allowBackup is false in AndroidManifest`() {
        val rootDir = getProjectRootDir()
        val manifestFile = File(rootDir, "AndroidManifest.xml")

        assertTrue("AndroidManifest.xml should exist at ${manifestFile.absolutePath}", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue("android:allowBackup must be explicitly set to false", manifestContent.contains("android:allowBackup=\"false\""))
        assertFalse("android:allowBackup must not be true", manifestContent.contains("android:allowBackup=\"true\""))
    }

    @Test
    fun `TokenManager PREFS_NAME is excluded in backup rules`() {
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val expectedFileName = "$prefsName.xml"

        val rootDir = getProjectRootDir()
        val backupRulesFile = File(rootDir, "res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File(rootDir, "res/xml/data_extraction_rules.xml")

        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        assertTrue("backup_rules.xml must exclude $expectedFileName", backupRulesContent.contains(expectedFileName))
        assertFalse("backup_rules.xml must not exclude legacy auth_prefs.xml", backupRulesContent.contains("\"auth_prefs.xml\""))

        assertTrue("data_extraction_rules.xml must exclude $expectedFileName", dataExtractionRulesContent.contains(expectedFileName))
        assertFalse("data_extraction_rules.xml must not exclude legacy auth_prefs.xml", dataExtractionRulesContent.contains("\"auth_prefs.xml\""))
    }
}