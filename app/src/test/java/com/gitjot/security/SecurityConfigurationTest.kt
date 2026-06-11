package com.gitjot.security

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class SecurityConfigurationTest {

    private fun getProjectRootDir(): File {
        // Handle differences between running from Android Studio (module dir) vs Command Line (project dir)
        val userDir = System.getProperty("user.dir") ?: ""
        return if (userDir.endsWith("app")) {
            File(userDir).parentFile
        } else {
            File(userDir)
        }
    }

    @Test
    fun `manifest disables android backup`() {
        val rootDir = getProjectRootDir()
        val manifestFile = File(rootDir, "app/src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml not found at ${manifestFile.absolutePath}", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue("Manifest must explicitly disable backup using android:allowBackup=\"false\"",
            manifestContent.contains("android:allowBackup=\"false\""))
    }

    @Test
    fun `backup rules exclude secure preferences`() {
        // Retrieve PREFS_NAME from TokenManager via reflection
        // The Kotlin compiler places private const vals from companion objects
        // into the outer class as private static final fields.
        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String
        val expectedFileName = "$prefsName.xml"

        val rootDir = getProjectRootDir()

        // Check backup_rules.xml
        val backupRulesFile = File(rootDir, "app/src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml not found", backupRulesFile.exists())
        val backupRulesContent = backupRulesFile.readText()
        assertTrue("backup_rules.xml must exclude $expectedFileName",
            backupRulesContent.contains("\"$expectedFileName\""))
        assertFalse("backup_rules.xml should not contain old \"auth_prefs.xml\"",
            backupRulesContent.contains("\"auth_prefs.xml\""))

        // Check data_extraction_rules.xml
        val dataExtractionRulesFile = File(rootDir, "app/src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml not found", dataExtractionRulesFile.exists())
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertTrue("data_extraction_rules.xml must exclude $expectedFileName",
            dataExtractionRulesContent.contains("\"$expectedFileName\""))
        assertFalse("data_extraction_rules.xml should not contain old \"auth_prefs.xml\"",
            dataExtractionRulesContent.contains("\"auth_prefs.xml\""))
    }
}
