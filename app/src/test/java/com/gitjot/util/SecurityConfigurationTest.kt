package com.gitjot.util

import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class SecurityConfigurationTest {

    private fun getFile(relativePath: String): File {
        val possiblePaths = listOf(
            relativePath,
            "app/$relativePath",
            Paths.get(System.getProperty("user.dir") ?: "", relativePath).toString(),
            Paths.get(System.getProperty("user.dir") ?: "", "app", relativePath).toString()
        )

        for (path in possiblePaths) {
            val file = File(path)
            if (file.exists()) {
                return file
            }
        }
        throw IllegalArgumentException("Could not find file: $relativePath")
    }

    @Test
    fun testManifestDisallowsBackup() {
        val manifestFile = getFile("src/main/AndroidManifest.xml")
        val content = manifestFile.readText()
        assertTrue("AndroidManifest.xml should explicitly disable allowBackup for security", content.contains("android:allowBackup=\"false\""))
        assertFalse("AndroidManifest.xml should not have allowBackup=\"true\"", content.contains("android:allowBackup=\"true\""))
    }

    @Test
    fun testBackupRulesExcludeSecureAuthPrefs() {
        val backupRulesFile = getFile("src/main/res/xml/backup_rules.xml")
        val content = backupRulesFile.readText()

        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String
        val expectedFilename = "$prefsName.xml"

        assertTrue("backup_rules.xml must exclude $expectedFilename", content.contains("\"$expectedFilename\""))
        assertFalse("backup_rules.xml must not contain legacy auth_prefs.xml", content.contains("\"auth_prefs.xml\""))
    }

    @Test
    fun testDataExtractionRulesExcludeSecureAuthPrefs() {
        val rulesFile = getFile("src/main/res/xml/data_extraction_rules.xml")
        val content = rulesFile.readText()

        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String
        val expectedFilename = "$prefsName.xml"

        assertTrue("data_extraction_rules.xml must exclude $expectedFilename", content.contains("\"$expectedFilename\""))
        assertFalse("data_extraction_rules.xml must not contain legacy auth_prefs.xml", content.contains("\"auth_prefs.xml\""))
    }
}
