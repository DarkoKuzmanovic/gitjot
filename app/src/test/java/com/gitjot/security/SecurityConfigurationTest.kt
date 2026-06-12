package com.gitjot.security

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getProjectRootPath(): String {
        val userDir = System.getProperty("user.dir") ?: ""
        return if (userDir.endsWith("app")) {
            userDir.removeSuffix("/app")
        } else {
            userDir
        }
    }

    private fun getFilePath(relativePath: String): File {
        val rootPath = getProjectRootPath()
        var file = File(rootPath, "app/$relativePath")
        if (!file.exists()) {
            file = File(rootPath, relativePath)
        }
        return file
    }

    @Test
    fun `manifest sets allowBackup to false`() {
        val manifestFile = getFilePath("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue("AndroidManifest.xml must set android:allowBackup=\"false\"", manifestContent.contains("android:allowBackup=\"false\""))
        assertFalse("AndroidManifest.xml must NOT set android:allowBackup=\"true\"", manifestContent.contains("android:allowBackup=\"true\""))
    }

    @Test
    fun `backup rules correctly exclude encrypted shared preferences`() {
        // Read TokenManager.PREFS_NAME via reflection
        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String
        val targetFileName = "$prefsName.xml" // EncryptedSharedPreferences adds .xml

        val backupRulesFile = getFilePath("src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()
        assertTrue("backup_rules.xml must exclude $targetFileName", backupRulesContent.contains("\"$targetFileName\""))
        assertFalse("backup_rules.xml must NOT exclude legacy \"auth_prefs.xml\"", backupRulesContent.contains("\"auth_prefs.xml\""))

        val dataExtractionRulesFile = getFilePath("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())

        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertTrue("data_extraction_rules.xml must exclude $targetFileName", dataExtractionRulesContent.contains("\"$targetFileName\""))
        assertFalse("data_extraction_rules.xml must NOT exclude legacy \"auth_prefs.xml\"", dataExtractionRulesContent.contains("\"auth_prefs.xml\""))
    }
}
