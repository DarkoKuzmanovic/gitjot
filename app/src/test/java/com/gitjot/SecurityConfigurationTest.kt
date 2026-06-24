package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths

class SecurityConfigurationTest {

    private fun getProjectRoot(): String {
        val userDir = System.getProperty("user.dir") ?: ""
        return if (userDir.endsWith("app")) {
            userDir.substringBeforeLast("app")
        } else {
            userDir
        }
    }

    private fun getAppSrcMainPath(): String {
        val root = getProjectRoot()
        return "$root/app/src/main"
    }

    @Test
    fun testAllowBackupIsFalse() {
        val manifestPath = "${getAppSrcMainPath()}/AndroidManifest.xml"
        val manifestFile = File(manifestPath)
        assertTrue("AndroidManifest.xml not found at $manifestPath", manifestFile.exists())

        val manifestContent = String(Files.readAllBytes(Paths.get(manifestPath)))
        assertTrue(
            "android:allowBackup must be false to prevent extraction of sensitive data",
            manifestContent.contains("android:allowBackup=\"false\"")
        )
        assertFalse(
            "android:allowBackup must not be true",
            manifestContent.contains("android:allowBackup=\"true\"")
        )
    }

    @Test
    fun testBackupRulesExcludeSecureAuthPrefs() {
        val backupRulesPath = "${getAppSrcMainPath()}/res/xml/backup_rules.xml"
        val backupRulesFile = File(backupRulesPath)
        assertTrue("backup_rules.xml not found at $backupRulesPath", backupRulesFile.exists())

        val backupRulesContent = String(Files.readAllBytes(Paths.get(backupRulesPath)))

        // Use reflection to get the private PREFS_NAME from TokenManager
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val expectedExcludePath = "$prefsName.xml"

        assertTrue(
            "backup_rules.xml must exclude $expectedExcludePath",
            backupRulesContent.contains("path=\"$expectedExcludePath\"")
        )
        assertFalse(
            "backup_rules.xml must not exclude legacy auth_prefs.xml",
            backupRulesContent.contains("path=\"auth_prefs.xml\"")
        )
    }

    @Test
    fun testDataExtractionRulesExcludeSecureAuthPrefs() {
        val dataExtractionRulesPath = "${getAppSrcMainPath()}/res/xml/data_extraction_rules.xml"
        val dataExtractionRulesFile = File(dataExtractionRulesPath)
        assertTrue("data_extraction_rules.xml not found at $dataExtractionRulesPath", dataExtractionRulesFile.exists())

        val dataExtractionRulesContent = String(Files.readAllBytes(Paths.get(dataExtractionRulesPath)))

        // Use reflection to get the private PREFS_NAME from TokenManager
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val expectedExcludePath = "$prefsName.xml"

        assertTrue(
            "data_extraction_rules.xml must exclude $expectedExcludePath",
            dataExtractionRulesContent.contains("path=\"$expectedExcludePath\"")
        )
        assertFalse(
            "data_extraction_rules.xml must not exclude legacy auth_prefs.xml",
            dataExtractionRulesContent.contains("path=\"auth_prefs.xml\"")
        )
    }
}
