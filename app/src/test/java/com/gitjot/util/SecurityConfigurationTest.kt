package com.gitjot.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class SecurityConfigurationTest {

    private fun getProjectRoot(): String {
        return System.getProperty("user.dir") ?: ""
    }

    private fun getFileContent(relativePath: String): String {
        val path1 = Paths.get(getProjectRoot(), relativePath).toFile()
        val path2 = Paths.get(getProjectRoot(), "app", relativePath).toFile()

        return when {
            path1.exists() -> path1.readText()
            path2.exists() -> path2.readText()
            else -> throw IllegalArgumentException("File not found: $relativePath")
        }
    }

    @Test
    fun testAllowBackupIsFalse() {
        val manifestContent = getFileContent("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should explicitly disable backup", manifestContent.contains("android:allowBackup=\"false\""))
        assertFalse("AndroidManifest.xml must not enable backup", manifestContent.contains("android:allowBackup=\"true\""))
    }

    @Test
    fun testBackupRulesIncludeCorrectPrefsFile() {
        // Use reflection to get the private PREFS_NAME from TokenManager
        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String
        val targetFilename = "$prefsName.xml"

        val backupRulesContent = getFileContent("src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml must exclude $targetFilename", backupRulesContent.contains(targetFilename))
        assertFalse("backup_rules.xml must not include legacy 'auth_prefs.xml'", backupRulesContent.contains("\"auth_prefs.xml\""))

        val dataExtractionRulesContent = getFileContent("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml must exclude $targetFilename", dataExtractionRulesContent.contains(targetFilename))
        assertFalse("data_extraction_rules.xml must not include legacy 'auth_prefs.xml'", dataExtractionRulesContent.contains("\"auth_prefs.xml\""))
    }
}
