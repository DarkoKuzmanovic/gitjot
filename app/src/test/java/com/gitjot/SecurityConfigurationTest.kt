package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getProjectRootDir(): File {
        var currentDir = File(System.getProperty("user.dir") ?: "")
        while (currentDir.exists()) {
            if (File(currentDir, "app/src/main/AndroidManifest.xml").exists()) {
                return currentDir
            }
            if (File(currentDir, "src/main/AndroidManifest.xml").exists()) {
                return currentDir.parentFile ?: currentDir
            }
            currentDir = currentDir.parentFile ?: break
        }
        return File(System.getProperty("user.dir") ?: "")
    }

    private fun getManifestFile(): File {
        val rootDir = getProjectRootDir()
        val appManifest = File(rootDir, "app/src/main/AndroidManifest.xml")
        if (appManifest.exists()) return appManifest

        val manifest = File(rootDir, "src/main/AndroidManifest.xml")
        return manifest
    }

    private fun getResFile(path: String): File {
        val rootDir = getProjectRootDir()
        val appRes = File(rootDir, "app/src/main/res/$path")
        if (appRes.exists()) return appRes

        val res = File(rootDir, "src/main/res/$path")
        return res
    }

    @Test
    fun testAllowBackupIsFalse() {
        val manifestFile = getManifestFile()
        assertTrue("Manifest file should exist at ${manifestFile.absolutePath}", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue(
            "android:allowBackup must be explicitly set to false to prevent Keystore key extraction vulnerabilities",
            manifestContent.contains("android:allowBackup=\"false\"")
        )
    }

    @Test
    fun testEncryptedSharedPreferencesExcludedFromBackup() {
        val backupRulesFile = getResFile("xml/backup_rules.xml")
        assertTrue("Backup rules file should exist", backupRulesFile.exists())

        val dataExtractionRulesFile = getResFile("xml/data_extraction_rules.xml")
        assertTrue("Data extraction rules file should exist", dataExtractionRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        // Use reflection to access the private PREFS_NAME from TokenManager
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val expectedFileName = "$prefsName.xml"

        assertTrue(
            "Backup rules must explicitly exclude the EncryptedSharedPreferences file ($expectedFileName)",
            backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedFileName\" />")
        )

        assertFalse(
            "Backup rules must not contain legacy auth_prefs.xml",
            backupRulesContent.contains("\"auth_prefs.xml\"")
        )

        assertTrue(
            "Data extraction rules must explicitly exclude the EncryptedSharedPreferences file ($expectedFileName)",
            dataExtractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedFileName\" />")
        )

        assertFalse(
            "Data extraction rules must not contain legacy auth_prefs.xml",
            dataExtractionRulesContent.contains("\"auth_prefs.xml\"")
        )
    }
}
