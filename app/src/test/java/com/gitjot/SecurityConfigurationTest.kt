package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getProjectFile(relativePath: String): File {
        val userDir = System.getProperty("user.dir") ?: ""
        // Handle differences between running from project root vs module root
        val file1 = File(userDir, relativePath)
        if (file1.exists()) return file1

        val modulePath = relativePath.removePrefix("app/")
        val file2 = File(userDir, "app/$modulePath")
        if (file2.exists()) return file2

        val file3 = File(userDir, modulePath)
        if (file3.exists()) return file3

        return file1 // Return something, though it will fail the exists check
    }

    @Test
    fun `android allowBackup is false`() {
        val manifestFile = getProjectFile("src/main/AndroidManifest.xml")
        assertTrue("Manifest file not found at ${manifestFile.absolutePath}", manifestFile.exists())

        val content = manifestFile.readText()
        assertTrue("android:allowBackup must be false", content.contains("android:allowBackup=\"false\""))
    }

    @Test
    fun `secure prefs are excluded from backup`() {
        val backupRulesFile = getProjectFile("src/main/res/xml/backup_rules.xml")
        assertTrue("Backup rules file not found", backupRulesFile.exists())

        val extractionRulesFile = getProjectFile("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("Extraction rules file not found", extractionRulesFile.exists())

        // Read PREFS_NAME via reflection since it's private in TokenManager
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val expectedFileName = "$prefsName.xml"

        val backupRulesContent = backupRulesFile.readText()
        assertTrue(
            "Backup rules must exclude $expectedFileName",
            backupRulesContent.contains(expectedFileName)
        )
        assertFalse(
            "Backup rules must NOT contain legacy \"auth_prefs.xml\"",
            backupRulesContent.contains("\"auth_prefs.xml\"")
        )

        val extractionRulesContent = extractionRulesFile.readText()
        assertTrue(
            "Data extraction rules must exclude $expectedFileName",
            extractionRulesContent.contains(expectedFileName)
        )
        assertFalse(
            "Data extraction rules must NOT contain legacy \"auth_prefs.xml\"",
            extractionRulesContent.contains("\"auth_prefs.xml\"")
        )
    }
}
