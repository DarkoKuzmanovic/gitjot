package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class SecurityConfigurationTest {

    @Test
    fun testAllowBackupIsFalse() {
        val manifestFile = getProjectFile("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml not found at ${manifestFile.absolutePath}", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue(
            "android:allowBackup must be false to prevent token extraction",
            manifestContent.contains("android:allowBackup=\"false\"")
        )
        assertFalse(
            "android:allowBackup must not be true",
            manifestContent.contains("android:allowBackup=\"true\"")
        )
    }

    @Test
    fun testBackupRulesExcludeSecurePrefs() {
        val prefsName = getPrefsNameFromTokenManager()
        val expectedFileName = "$prefsName.xml"

        val backupRulesFile = getProjectFile("src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml not found at ${backupRulesFile.absolutePath}", backupRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()
        assertTrue(
            "backup_rules.xml must exclude $expectedFileName",
            backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedFileName\" />")
        )
        assertFalse(
            "backup_rules.xml must not exclude legacy auth_prefs.xml",
            backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"auth_prefs.xml\" />")
        )
    }

    @Test
    fun testDataExtractionRulesExcludeSecurePrefs() {
        val prefsName = getPrefsNameFromTokenManager()
        val expectedFileName = "$prefsName.xml"

        val dataExtractionRulesFile = getProjectFile("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml not found at ${dataExtractionRulesFile.absolutePath}", dataExtractionRulesFile.exists())

        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertTrue(
            "data_extraction_rules.xml must exclude $expectedFileName",
            dataExtractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedFileName\" />")
        )
        assertFalse(
            "data_extraction_rules.xml must not exclude legacy auth_prefs.xml",
            dataExtractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"auth_prefs.xml\" />")
        )
    }

    private fun getPrefsNameFromTokenManager(): String {
        return try {
            val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
            field.isAccessible = true
            field.get(null) as String
        } catch (e: Exception) {
            "secure_auth_prefs" // Fallback if reflection fails, but test will likely catch mismatch
        }
    }

    private fun getProjectFile(relativePath: String): File {
        // Handle differences in working directory (e.g., CI vs local Android Studio)
        val appModulePath = Paths.get("app", relativePath).toFile()
        if (appModulePath.exists()) {
            return appModulePath
        }

        val rootPath = Paths.get(relativePath).toFile()
        if (rootPath.exists()) {
            return rootPath
        }

        // Fallback to resolving against user.dir
        val userDir = System.getProperty("user.dir") ?: ""
        val userDirPath = Paths.get(userDir, relativePath).toFile()
        if (userDirPath.exists()) {
            return userDirPath
        }
        val userDirAppPath = Paths.get(userDir, "app", relativePath).toFile()
        if (userDirAppPath.exists()) {
            return userDirAppPath
        }

        return rootPath // Return the default, which will fail the exists() check gracefully
    }
}
