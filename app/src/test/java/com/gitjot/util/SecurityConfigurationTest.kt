package com.gitjot.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getProjectDir(): File {
        val userDir = System.getProperty("user.dir") ?: ""
        var dir = File(userDir)
        if (dir.name != "app" && File(dir, "app").exists()) {
            dir = File(dir, "app")
        }
        return dir
    }

    @Test
    fun `android allowBackup must be false to prevent token extraction`() {
        val manifestFile = File(getProjectDir(), "src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml not found at ${manifestFile.absolutePath}", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue("AndroidManifest.xml must explicitly set android:allowBackup", manifestContent.contains("android:allowBackup"))
        assertTrue("android:allowBackup must be false for security", manifestContent.contains("android:allowBackup=\"false\""))
    }

    @Test
    fun `secure_auth_prefs xml must be excluded from backups`() {
        // Read the private const val PREFS_NAME from TokenManager via reflection
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val expectedFileName = "$prefsName.xml"

        val backupRulesFile = File(getProjectDir(), "src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml not found", backupRulesFile.exists())
        val backupRulesContent = backupRulesFile.readText()

        assertTrue(
            "backup_rules.xml must exclude the encrypted shared preferences file ($expectedFileName)",
            backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedFileName\" />")
        )

        val extractionRulesFile = File(getProjectDir(), "src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml not found", extractionRulesFile.exists())
        val extractionRulesContent = extractionRulesFile.readText()

        assertTrue(
            "data_extraction_rules.xml must exclude the encrypted shared preferences file ($expectedFileName)",
            extractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedFileName\" />")
        )

        // Verify the old string is removed completely to avoid substrings like 'secure_auth_prefs.xml' triggering a pass for 'auth_prefs.xml'
        assertFalse("Legacy \"auth_prefs.xml\" should be removed from backup_rules", backupRulesContent.contains("\"auth_prefs.xml\""))
        assertFalse("Legacy \"auth_prefs.xml\" should be removed from data_extraction_rules", extractionRulesContent.contains("\"auth_prefs.xml\""))
    }
}
