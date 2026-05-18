package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getFile(relativePath: String): File {
        val projectRootPath = System.getProperty("user.dir") ?: ""

        // When running in IDE vs CLI, user.dir might point to the project root or the app module
        val pathsToTry = listOf(
            File(projectRootPath, relativePath),
            File(projectRootPath, "app/$relativePath")
        )

        return pathsToTry.firstOrNull { it.exists() }
            ?: throw IllegalStateException("Could not find file at $relativePath. Project root: $projectRootPath")
    }

    @Test
    fun testManifestDisallowsBackup() {
        val manifestFile = getFile("src/main/AndroidManifest.xml")
        val manifestContent = manifestFile.readText()

        assertTrue(
            "AndroidManifest.xml must set android:allowBackup to false to prevent data extraction",
            manifestContent.contains("android:allowBackup=\"false\"")
        )
        assertFalse(
            "AndroidManifest.xml must not set android:allowBackup to true",
            manifestContent.contains("android:allowBackup=\"true\"")
        )
    }

    @Test
    fun testBackupRulesExcludeSecureAuthPrefs() {
        val tokenManagerClass = TokenManager::class.java
        val prefsNameField = tokenManagerClass.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String

        val expectedFileName = "$prefsName.xml"

        val backupRulesFile = getFile("src/main/res/xml/backup_rules.xml")
        val backupRulesContent = backupRulesFile.readText()

        assertTrue(
            "backup_rules.xml must exclude the EncryptedSharedPreferences file ($expectedFileName)",
            backupRulesContent.contains("path=\"$expectedFileName\"")
        )
        assertFalse(
            "backup_rules.xml should not contain the legacy auth_prefs.xml",
            backupRulesContent.contains("\"auth_prefs.xml\"")
        )
    }

    @Test
    fun testDataExtractionRulesExcludeSecureAuthPrefs() {
        val tokenManagerClass = TokenManager::class.java
        val prefsNameField = tokenManagerClass.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String

        val expectedFileName = "$prefsName.xml"

        val dataExtractionRulesFile = getFile("src/main/res/xml/data_extraction_rules.xml")
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        assertTrue(
            "data_extraction_rules.xml must exclude the EncryptedSharedPreferences file ($expectedFileName)",
            dataExtractionRulesContent.contains("path=\"$expectedFileName\"")
        )
        assertFalse(
            "data_extraction_rules.xml should not contain the legacy auth_prefs.xml",
            dataExtractionRulesContent.contains("\"auth_prefs.xml\"")
        )
    }
}
