package com.gitjot.security

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testAllowBackupIsFalse() {
        val manifestFile = getProjectFile("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist at ${manifestFile.absolutePath}", manifestFile.exists())

        val content = manifestFile.readText()
        assertTrue("android:allowBackup must be explicitly set to false", content.contains("android:allowBackup=\"false\""))
        assertFalse("android:allowBackup should not be true", content.contains("android:allowBackup=\"true\""))
    }

    @Test
    fun testSecureAuthPrefsExcludedFromBackup() {
        val backupRulesFile = getProjectFile("src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = getProjectFile("src/main/res/xml/data_extraction_rules.xml")

        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())

        // Get PREFS_NAME from TokenManager
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String

        val expectedPath = "$prefsName.xml"

        val backupRulesContent = backupRulesFile.readText()
        assertTrue("backup_rules.xml must exclude $expectedPath", backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedPath\" />"))
        assertFalse("backup_rules.xml must not contain legacy auth_prefs.xml", backupRulesContent.contains("\"auth_prefs.xml\""))

        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertTrue("data_extraction_rules.xml must exclude $expectedPath", dataExtractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedPath\" />"))
        assertFalse("data_extraction_rules.xml must not contain legacy auth_prefs.xml", dataExtractionRulesContent.contains("\"auth_prefs.xml\""))
    }

    private fun getProjectFile(relativePath: String): File {
        val fileInApp = File("app/$relativePath")
        if (fileInApp.exists()) return fileInApp

        val fileInRoot = File(relativePath)
        if (fileInRoot.exists()) return fileInRoot

        val projectDir = System.getProperty("user.dir") ?: ""
        val fileInUserDirApp = File(projectDir, "app/$relativePath")
        if (fileInUserDirApp.exists()) return fileInUserDirApp

        return File(projectDir, relativePath)
    }
}
