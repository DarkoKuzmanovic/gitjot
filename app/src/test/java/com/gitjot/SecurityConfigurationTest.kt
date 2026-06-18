package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun verifyAndroidAllowBackupIsFalse() {
        val manifestFile = File(getProjectRoot(), "app/src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue("allowBackup must be false in AndroidManifest.xml", manifestContent.contains("android:allowBackup=\"false\""))
        assertFalse("allowBackup must not be true in AndroidManifest.xml", manifestContent.contains("android:allowBackup=\"true\""))
    }

    @Test
    fun verifySecureAuthPrefsIsExcludedFromBackups() {
        // Access PREFS_NAME from TokenManager
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String

        val expectedFileName = "$prefsName.xml"

        val backupRulesFile = File(getProjectRoot(), "app/src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())
        val backupRulesContent = backupRulesFile.readText()
        assertTrue("backup_rules.xml must exclude $expectedFileName", backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedFileName\" />"))
        assertFalse("backup_rules.xml must not contain the legacy string \"auth_prefs.xml\"", backupRulesContent.contains("\"auth_prefs.xml\""))


        val dataExtractionRulesFile = File(getProjectRoot(), "app/src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertTrue("data_extraction_rules.xml must exclude $expectedFileName", dataExtractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedFileName\" />"))
        assertFalse("data_extraction_rules.xml must not contain the legacy string \"auth_prefs.xml\"", dataExtractionRulesContent.contains("\"auth_prefs.xml\""))
    }

    private fun getProjectRoot(): String {
        val userDir = System.getProperty("user.dir") ?: ""
        // Handle CI vs local execution paths
        return if (userDir.endsWith("app")) {
            userDir.substring(0, userDir.length - 4) // Go up one level from /app
        } else {
            userDir
        }
    }
}
