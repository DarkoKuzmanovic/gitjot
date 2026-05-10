package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths

class SecurityConfigurationTest {

    @Test
    fun testAllowBackupIsFalse() {
        val projectDir = System.getProperty("user.dir") ?: ""

        // Search in possible manifest locations depending on where test is run
        val manifestPaths = listOf(
            "$projectDir/app/src/main/AndroidManifest.xml",
            "$projectDir/src/main/AndroidManifest.xml"
        )

        val manifestFile = manifestPaths.map { File(it) }.firstOrNull { it.exists() }
        requireNotNull(manifestFile) { "AndroidManifest.xml not found" }

        val content = manifestFile.readText()
        assertTrue("android:allowBackup must be false for security", content.contains("android:allowBackup=\"false\""))
        assertFalse("android:allowBackup must not be true", content.contains("android:allowBackup=\"true\""))
    }

    @Test
    fun testSecureAuthPrefsIsExcludedFromBackups() {
        // Use reflection to get private PREFS_NAME from TokenManager companion
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val targetFileName = "$prefsName.xml"

        val projectDir = System.getProperty("user.dir") ?: ""

        // Check backup_rules.xml
        val backupRulesPaths = listOf(
            "$projectDir/app/src/main/res/xml/backup_rules.xml",
            "$projectDir/src/main/res/xml/backup_rules.xml"
        )
        val backupRulesFile = backupRulesPaths.map { File(it) }.firstOrNull { it.exists() }
        requireNotNull(backupRulesFile) { "backup_rules.xml not found" }
        val backupRulesContent = backupRulesFile.readText()

        assertTrue("backup_rules.xml must exclude $targetFileName", backupRulesContent.contains(targetFileName))
        assertFalse("backup_rules.xml must not exclude legacy auth_prefs.xml", backupRulesContent.contains("\"auth_prefs.xml\""))

        // Check data_extraction_rules.xml
        val dataExtractionPaths = listOf(
            "$projectDir/app/src/main/res/xml/data_extraction_rules.xml",
            "$projectDir/src/main/res/xml/data_extraction_rules.xml"
        )
        val dataExtractionFile = dataExtractionPaths.map { File(it) }.firstOrNull { it.exists() }
        requireNotNull(dataExtractionFile) { "data_extraction_rules.xml not found" }
        val dataExtractionContent = dataExtractionFile.readText()

        assertTrue("data_extraction_rules.xml must exclude $targetFileName", dataExtractionContent.contains(targetFileName))
        assertFalse("data_extraction_rules.xml must not exclude legacy auth_prefs.xml", dataExtractionContent.contains("\"auth_prefs.xml\""))
    }
}
