package com.gitjot

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testAllowBackupIsFalse() {
        // Gradle test execution usually runs from the app module directory, but could run from root.
        // We will try paths relative to app/ and root.
        var manifestPath = "src/main/AndroidManifest.xml"
        var manifestFile = File(manifestPath)
        if (!manifestFile.exists()) {
            manifestPath = "app/src/main/AndroidManifest.xml"
            manifestFile = File(manifestPath)
            if (!manifestFile.exists()) {
                manifestFile = File(System.getProperty("user.dir") ?: "", manifestPath)
            }
        }

        assertTrue("AndroidManifest.xml does not exist", manifestFile.exists())
        val manifestContent = manifestFile.readText()

        assertTrue("android:allowBackup is not explicitly disabled", manifestContent.contains("android:allowBackup=\"false\""))
        assertFalse("android:allowBackup is enabled", manifestContent.contains("android:allowBackup=\"true\""))
    }

    @Test
    fun testBackupRulesExcludeSecureAuthPrefs() {
        // Read PREFS_NAME dynamically using reflection (as per memory: TokenManager.PREFS_NAME is private)
        val tokenManagerClass = Class.forName("com.gitjot.util.TokenManager")
        val field = tokenManagerClass.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String
        val expectedExcludedPath = "$prefsName.xml"

        var backupRulesPath = "src/main/res/xml/backup_rules.xml"
        var dataExtractionRulesPath = "src/main/res/xml/data_extraction_rules.xml"

        var backupRulesFile = File(backupRulesPath)
        var dataExtractionRulesFile = File(dataExtractionRulesPath)

        if (!backupRulesFile.exists()) {
            backupRulesPath = "app/src/main/res/xml/backup_rules.xml"
            dataExtractionRulesPath = "app/src/main/res/xml/data_extraction_rules.xml"
            backupRulesFile = File(backupRulesPath)
            dataExtractionRulesFile = File(dataExtractionRulesPath)
            if (!backupRulesFile.exists()) {
                backupRulesFile = File(System.getProperty("user.dir") ?: "", backupRulesPath)
                dataExtractionRulesFile = File(System.getProperty("user.dir") ?: "", dataExtractionRulesPath)
            }
        }

        assertTrue("backup_rules.xml does not exist", backupRulesFile.exists())
        assertTrue("data_extraction_rules.xml does not exist", dataExtractionRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        assertTrue("backup_rules.xml should exclude $expectedExcludedPath", backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedExcludedPath\" />"))
        assertTrue("data_extraction_rules.xml should exclude $expectedExcludedPath", dataExtractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedExcludedPath\" />"))

        assertFalse("backup_rules.xml should not contain outdated auth_prefs.xml", backupRulesContent.contains("\"auth_prefs.xml\""))
        assertFalse("data_extraction_rules.xml should not contain outdated auth_prefs.xml", dataExtractionRulesContent.contains("\"auth_prefs.xml\""))
    }
}
