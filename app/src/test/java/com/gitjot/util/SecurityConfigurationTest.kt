package com.gitjot.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths

class SecurityConfigurationTest {

    private fun getProjectRoot(): String {
        return System.getProperty("user.dir") ?: ""
    }

    private fun getFileContent(relativePath: String): String {
        val root = getProjectRoot()

        // Handle CI vs local execution paths
        val possiblePaths = listOf(
            Paths.get(root, relativePath),
            Paths.get(root, "app", relativePath)
        )

        for (path in possiblePaths) {
            val file = path.toFile()
            if (file.exists() && file.isFile) {
                return String(Files.readAllBytes(path))
            }
        }

        throw IllegalStateException("File not found at any expected location for $relativePath")
    }

    @Test
    fun `android allowBackup is strictly false in AndroidManifest`() {
        val manifestContent = getFileContent("src/main/AndroidManifest.xml")

        // This regex ensures we match the attribute allowBackup set to false,
        // accounting for possible whitespace variations.
        val allowBackupRegex = Regex("""android:allowBackup\s*=\s*"false"""")

        assertTrue(
            "AndroidManifest.xml MUST disable allowBackup by setting it to 'false' to prevent exposing auth tokens.",
            allowBackupRegex.containsMatchIn(manifestContent)
        )
    }

    @Test
    fun `backup_rules excludes secure_auth_prefs file`() {
        val backupRulesContent = getFileContent("src/main/res/xml/backup_rules.xml")

        val securePrefsRegex = Regex("""path\s*=\s*"secure_auth_prefs\.xml"""")

        assertTrue(
            "backup_rules.xml MUST exclude 'secure_auth_prefs.xml'.",
            securePrefsRegex.containsMatchIn(backupRulesContent)
        )

        assertFalse(
            "backup_rules.xml SHOULD NOT exclude the legacy 'auth_prefs.xml' file.",
            backupRulesContent.contains("\"auth_prefs.xml\"")
        )
    }

    @Test
    fun `data_extraction_rules excludes secure_auth_prefs file`() {
        val dataExtractionRulesContent = getFileContent("src/main/res/xml/data_extraction_rules.xml")

        val securePrefsRegex = Regex("""path\s*=\s*"secure_auth_prefs\.xml"""")

        assertTrue(
            "data_extraction_rules.xml MUST exclude 'secure_auth_prefs.xml'.",
            securePrefsRegex.containsMatchIn(dataExtractionRulesContent)
        )

        assertFalse(
            "data_extraction_rules.xml SHOULD NOT exclude the legacy 'auth_prefs.xml' file.",
            dataExtractionRulesContent.contains("\"auth_prefs.xml\"")
        )
    }
}
