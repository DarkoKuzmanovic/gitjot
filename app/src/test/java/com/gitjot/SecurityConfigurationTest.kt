package com.gitjot

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class SecurityConfigurationTest {

    private fun getProjectRootDir(): File {
        val userDir = System.getProperty("user.dir") ?: ""
        var dir = File(userDir)
        // If we are running inside the app module, go up one level
        if (dir.name == "app") {
            dir = dir.parentFile
        }
        return dir
    }

    @Test
    fun testAndroidManifestDisablesBackup() {
        val manifestFile = File(getProjectRootDir(), "app/src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml not found at ${manifestFile.absolutePath}", manifestFile.exists())

        val content = manifestFile.readText()
        assertTrue("AndroidManifest.xml must set android:allowBackup=\"false\"", content.contains("android:allowBackup=\"false\""))
        assertFalse("AndroidManifest.xml must not set android:allowBackup=\"true\"", content.contains("android:allowBackup=\"true\""))
    }

    @Test
    fun testBackupRulesExcludesSecureAuthPrefs() {
        val backupRulesFile = File(getProjectRootDir(), "app/src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml not found at ${backupRulesFile.absolutePath}", backupRulesFile.exists())

        val content = backupRulesFile.readText()
        assertTrue("backup_rules.xml must exclude secure_auth_prefs.xml", content.contains("\"secure_auth_prefs.xml\""))
        assertFalse("backup_rules.xml must not exclude the legacy auth_prefs.xml", content.contains("\"auth_prefs.xml\""))
    }

    @Test
    fun testDataExtractionRulesExcludesSecureAuthPrefs() {
        val dataExtractionRulesFile = File(getProjectRootDir(), "app/src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml not found at ${dataExtractionRulesFile.absolutePath}", dataExtractionRulesFile.exists())

        val content = dataExtractionRulesFile.readText()
        assertTrue("data_extraction_rules.xml must exclude secure_auth_prefs.xml", content.contains("\"secure_auth_prefs.xml\""))
        assertFalse("data_extraction_rules.xml must not exclude the legacy auth_prefs.xml", content.contains("\"auth_prefs.xml\""))
    }
}
