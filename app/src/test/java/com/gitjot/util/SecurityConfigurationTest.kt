package com.gitjot.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    private fun getFileContent(relativePath: String): String {
        val possiblePaths = listOf(
            File("src/main/$relativePath"),
            File("app/src/main/$relativePath"),
            File(System.getProperty("user.dir") ?: "", relativePath)
        )

        for (file in possiblePaths) {
            if (file.exists()) {
                return file.readText()
            }
        }
        throw IllegalArgumentException("Could not find file: $relativePath")
    }

    private fun getFile(relativePath: String): File {
        val possiblePaths = listOf(
            File("src/main/$relativePath"),
            File("app/src/main/$relativePath"),
            File(System.getProperty("user.dir") ?: "", relativePath)
        )

        for (file in possiblePaths) {
            if (file.exists()) {
                return file
            }
        }
        throw IllegalArgumentException("Could not find file: $relativePath")
    }

    @Test
    fun testAllowBackupIsFalse() {
        val manifestContent = getFileContent("AndroidManifest.xml")
        assertTrue("AndroidManifest.xml must set android:allowBackup to false",
            manifestContent.contains("android:allowBackup=\"false\""))
    }

    @Test
    fun testBackupRulesExcludeSecureAuthPrefs() {
        // Use Java reflection to get the private const val from the outer class
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val expectedExcludedFileName = "$prefsName.xml"

        val backupRulesContent = getFileContent("res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml must exclude $expectedExcludedFileName",
            backupRulesContent.contains(expectedExcludedFileName))
        assertFalse("backup_rules.xml should not contain old auth_prefs.xml",
            backupRulesContent.contains("\"auth_prefs.xml\""))

        val dataExtractionRulesContent = getFileContent("res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml must exclude $expectedExcludedFileName",
            dataExtractionRulesContent.contains(expectedExcludedFileName))
        assertFalse("data_extraction_rules.xml should not contain old auth_prefs.xml",
            dataExtractionRulesContent.contains("\"auth_prefs.xml\""))
    }
}
