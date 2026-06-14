package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun verifyAndroidManifestAllowBackupIsFalse() {
        // Find AndroidManifest.xml
        val manifestFile = resolveFile("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml not found", manifestFile.exists())

        val content = manifestFile.readText()
        assertTrue(
            "AndroidManifest.xml should explicitly disable allowBackup for security reasons",
            content.contains("android:allowBackup=\"false\"")
        )
        assertFalse(
            "AndroidManifest.xml should not have allowBackup=\"true\"",
            content.contains("android:allowBackup=\"true\"")
        )
    }

    @Test
    fun verifyBackupRulesExcludeSecureAuthPrefs() {
        // Use reflection to get the private PREFS_NAME from TokenManager
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val expectedFileName = "$prefsName.xml"

        val backupRulesFile = resolveFile("src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml not found", backupRulesFile.exists())

        val content = backupRulesFile.readText()
        assertTrue(
            "backup_rules.xml must exclude the correct EncryptedSharedPreferences file ($expectedFileName)",
            content.contains("<exclude domain=\"sharedpref\" path=\"$expectedFileName\" />")
        )
        assertFalse(
            "backup_rules.xml should not exclude legacy auth_prefs.xml as substring",
            content.contains("\"auth_prefs.xml\"")
        )
    }

    @Test
    fun verifyDataExtractionRulesExcludeSecureAuthPrefs() {
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val expectedFileName = "$prefsName.xml"

        val extractionRulesFile = resolveFile("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml not found", extractionRulesFile.exists())

        val content = extractionRulesFile.readText()
        assertTrue(
            "data_extraction_rules.xml must exclude the correct EncryptedSharedPreferences file ($expectedFileName)",
            content.contains("<exclude domain=\"sharedpref\" path=\"$expectedFileName\" />")
        )
        assertFalse(
            "data_extraction_rules.xml should not exclude legacy auth_prefs.xml as substring",
            content.contains("\"auth_prefs.xml\"")
        )
    }

    private fun resolveFile(path: String): File {
        // Handle path differences when running from command line (project root) vs IDE (module root)
        val fileInApp = File("app/$path")
        if (fileInApp.exists()) return fileInApp

        val fileInModule = File(path)
        if (fileInModule.exists()) return fileInModule

        // Fallback to user.dir
        val userDir = System.getProperty("user.dir") ?: ""
        val userDirFile = File(userDir, path)
        if (userDirFile.exists()) return userDirFile

        val userDirAppFile = File(userDir, "app/$path")
        return userDirAppFile
    }
}
