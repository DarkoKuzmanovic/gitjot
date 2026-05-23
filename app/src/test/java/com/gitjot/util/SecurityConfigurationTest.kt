package com.gitjot.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testAllowBackupIsFalse() {
        val manifestFile = getProjectFile("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())
        val manifestContent = manifestFile.readText()

        assertTrue(
            "android:allowBackup must be false in AndroidManifest.xml for security",
            manifestContent.contains("android:allowBackup=\"false\"")
        )
        assertFalse(
            "android:allowBackup must not be true",
            manifestContent.contains("android:allowBackup=\"true\"")
        )
    }

    @Test
    fun testBackupRulesExcludeAuthPrefs() {
        val backupRulesFile = getProjectFile("src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())
        val content = backupRulesFile.readText()

        val prefsName = getPrefsNameWithExtension()

        assertTrue(
            "backup_rules.xml must exclude $prefsName",
            content.contains(prefsName)
        )
        assertFalse(
            "backup_rules.xml must not contain legacy auth_prefs.xml",
            content.contains("\"auth_prefs.xml\"")
        )
    }

    @Test
    fun testDataExtractionRulesExcludeAuthPrefs() {
        val dataExtractionRulesFile = getProjectFile("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())
        val content = dataExtractionRulesFile.readText()

        val prefsName = getPrefsNameWithExtension()

        assertTrue(
            "data_extraction_rules.xml must exclude $prefsName",
            content.contains(prefsName)
        )
        assertFalse(
            "data_extraction_rules.xml must not contain legacy auth_prefs.xml",
            content.contains("\"auth_prefs.xml\"")
        )
    }

    private fun getPrefsNameWithExtension(): String {
        // Access the private companion object property using Java reflection
        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsNameBase = field.get(null) as String
        return "$prefsNameBase.xml"
    }

    private fun getProjectFile(relativePath: String): File {
        // Handle working directory discrepancy (e.g. CI vs local)
        var file = File(relativePath)
        if (!file.exists()) {
            file = File("app/$relativePath")
        }
        if (!file.exists()) {
            val userDir = System.getProperty("user.dir") ?: ""
            file = File(userDir, relativePath)
            if (!file.exists()) {
                file = File(userDir, "app/$relativePath")
            }
        }
        return file
    }
}
