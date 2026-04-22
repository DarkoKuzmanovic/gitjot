package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testAllowBackupIsFalse() {
        val manifestFile = getProjectFile("app/src/main/AndroidManifest.xml")
        val manifestContent = manifestFile.readText()
        assertTrue(
            "AndroidManifest.xml must set android:allowBackup to false to prevent key extraction",
            manifestContent.contains("android:allowBackup=\"false\"")
        )
    }

    @Test
    fun testBackupRulesExcludeSecureAuthPrefs() {
        val backupRulesFile = getProjectFile("app/src/main/res/xml/backup_rules.xml")
        val backupRulesContent = backupRulesFile.readText()

        val expectedFilename = "${TokenManager.PREFS_NAME}.xml"

        assertTrue(
            "backup_rules.xml must exclude $expectedFilename",
            backupRulesContent.contains(expectedFilename)
        )

        assertFalse(
            "backup_rules.xml must not contain the legacy \"auth_prefs.xml\"",
            backupRulesContent.contains("\"auth_prefs.xml\"")
        )
    }

    @Test
    fun testDataExtractionRulesExcludeSecureAuthPrefs() {
        val dataExtractionRulesFile = getProjectFile("app/src/main/res/xml/data_extraction_rules.xml")
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        val expectedFilename = "${TokenManager.PREFS_NAME}.xml"

        assertTrue(
            "data_extraction_rules.xml must exclude $expectedFilename",
            dataExtractionRulesContent.contains(expectedFilename)
        )

        assertFalse(
            "data_extraction_rules.xml must not contain the legacy \"auth_prefs.xml\"",
            dataExtractionRulesContent.contains("\"auth_prefs.xml\"")
        )
    }

    private fun getProjectFile(path: String): File {
        val rootDir = System.getProperty("user.dir") ?: ""
        var file = File(rootDir, path)
        if (!file.exists()) {
            // Depending on how tests are run, we might already be in the app directory
            file = File(rootDir, path.removePrefix("app/"))
        }
        assertTrue("Could not find file: $path", file.exists())
        return file
    }
}
