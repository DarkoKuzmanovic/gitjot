package com.gitjot.security

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getFileContent(relativePath: String): String {
        val userDir = System.getProperty("user.dir") ?: ""

        // Check both app/ root and project root
        val possiblePaths = listOf(
            File(userDir, relativePath),
            File(userDir, "app/$relativePath"),
            File(userDir, "../app/$relativePath")
        )

        for (file in possiblePaths) {
            if (file.exists() && file.isFile) {
                return file.readText()
            }
        }

        throw IllegalStateException("File not found: $relativePath. Searched: ${possiblePaths.joinToString { it.absolutePath }}")
    }

    @Test
    fun verifyAndroidBackupIsDisabled() {
        val manifestContent = getFileContent("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should explicitly disable backup", manifestContent.contains("android:allowBackup=\"false\""))
        assertFalse("AndroidManifest.xml should not have android:allowBackup=\"true\"", manifestContent.contains("android:allowBackup=\"true\""))
    }

    @Test
    fun verifyEncryptedPrefsAreExcludedFromBackup() {
        // Get the PREFS_NAME using reflection since it is private
        val tokenManagerClass = TokenManager::class.java
        val prefsNameField = tokenManagerClass.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String

        val expectedFileName = "$prefsName.xml"

        val backupRulesContent = getFileContent("src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml should exclude $expectedFileName", backupRulesContent.contains(expectedFileName))
        assertFalse("backup_rules.xml should not contain legacy auth_prefs.xml", backupRulesContent.contains("\"auth_prefs.xml\""))

        val dataExtractionRulesContent = getFileContent("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exclude $expectedFileName", dataExtractionRulesContent.contains(expectedFileName))
        assertFalse("data_extraction_rules.xml should not contain legacy auth_prefs.xml", dataExtractionRulesContent.contains("\"auth_prefs.xml\""))
    }
}
