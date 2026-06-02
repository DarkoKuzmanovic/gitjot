package com.gitjot

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getProjectFile(relativePath: String): File {
        val userDir = System.getProperty("user.dir") ?: ""

        // When running from root project
        val fromRoot = File(userDir, "app/$relativePath")
        if (fromRoot.exists()) return fromRoot

        // When running from app module
        val fromApp = File(userDir, relativePath)
        if (fromApp.exists()) return fromApp

        throw IllegalStateException("Could not find file: $relativePath")
    }

    @Test
    fun verifyBackupDisabledInManifest() {
        val manifestFile = getProjectFile("src/main/AndroidManifest.xml")
        val manifestContent = manifestFile.readText()

        assertTrue(
            "android:allowBackup must be disabled for security.",
            manifestContent.contains("android:allowBackup=\"false\"")
        )
        assertFalse(
            "android:allowBackup must not be true.",
            manifestContent.contains("android:allowBackup=\"true\"")
        )
    }

    @Test
    fun verifySecureAuthPrefsExcludedFromBackupRules() {
        val backupRulesFile = getProjectFile("src/main/res/xml/backup_rules.xml")
        val rulesContent = backupRulesFile.readText()

        // Get PREFS_NAME from TokenManager
        val clazz = Class.forName("com.gitjot.util.TokenManager")
        val field = clazz.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String
        val targetFilename = "$prefsName.xml"

        assertTrue(
            "backup_rules.xml must exclude $targetFilename",
            rulesContent.contains(targetFilename)
        )

        assertFalse(
            "backup_rules.xml must not exclude legacy auth_prefs.xml",
            rulesContent.contains("\"auth_prefs.xml\"")
        )
    }

    @Test
    fun verifySecureAuthPrefsExcludedFromDataExtractionRules() {
        val extractionRulesFile = getProjectFile("src/main/res/xml/data_extraction_rules.xml")
        val rulesContent = extractionRulesFile.readText()

        // Get PREFS_NAME from TokenManager
        val clazz = Class.forName("com.gitjot.util.TokenManager")
        val field = clazz.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String
        val targetFilename = "$prefsName.xml"

        assertTrue(
            "data_extraction_rules.xml must exclude $targetFilename",
            rulesContent.contains(targetFilename)
        )

        assertFalse(
            "data_extraction_rules.xml must not exclude legacy auth_prefs.xml",
            rulesContent.contains("\"auth_prefs.xml\"")
        )
    }
}
