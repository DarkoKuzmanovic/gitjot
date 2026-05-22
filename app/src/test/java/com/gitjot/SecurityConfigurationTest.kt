package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class SecurityConfigurationTest {

    @Test
    fun testAllowBackupIsFalse() {
        val manifestFile = getProjectFile("app/src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val content = manifestFile.readText()
        assertTrue("AndroidManifest.xml must set android:allowBackup to false", content.contains("android:allowBackup=\"false\""))
        assertFalse("AndroidManifest.xml must not set android:allowBackup to true", content.contains("android:allowBackup=\"true\""))
    }

    @Test
    fun testSecureAuthPrefsIsExcludedFromBackups() {
        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String
        // EncryptedSharedPreferences appends .xml
        val expectedExcludedPath = "$prefsName.xml"

        val backupRulesFile = getProjectFile("app/src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())
        val backupContent = backupRulesFile.readText()
        assertTrue("backup_rules.xml must exclude $expectedExcludedPath", backupContent.contains("path=\"$expectedExcludedPath\""))
        assertFalse("backup_rules.xml must not contain legacy auth_prefs.xml", backupContent.contains("\"auth_prefs.xml\""))

        val dataExtractionRulesFile = getProjectFile("app/src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())
        val extractionContent = dataExtractionRulesFile.readText()
        assertTrue("data_extraction_rules.xml must exclude $expectedExcludedPath", extractionContent.contains("path=\"$expectedExcludedPath\""))
        assertFalse("data_extraction_rules.xml must not contain legacy auth_prefs.xml", extractionContent.contains("\"auth_prefs.xml\""))
    }

    private fun getProjectFile(relativePath: String): File {
        var file = File(relativePath)
        if (!file.exists()) {
            // Try resolving against user.dir
            val userDir = System.getProperty("user.dir") ?: ""
            file = Paths.get(userDir, relativePath).toFile()
        }
        if (!file.exists()) {
            // In case user.dir is app module dir
            file = Paths.get(System.getProperty("user.dir") ?: "").parent.resolve(relativePath).toFile()
        }
        return file
    }
}
