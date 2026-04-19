package com.gitjot.security

import com.gitjot.util.TokenManager
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testBackupRulesExcludeSecureAuthPrefs() {
        val rootDir = System.getProperty("user.dir") ?: ""

        // Find the files, handling CI/local differences (could be in root or app/)
        val backupRulesFile = findFile(rootDir, "app/src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = findFile(rootDir, "app/src/main/res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val expectedPrefsName = TokenManager.PREFS_NAME + ".xml"

        val backupRulesContent = backupRulesFile.readText()
        assertThat(backupRulesContent).contains(expectedPrefsName)
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")

        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertThat(dataExtractionRulesContent).contains(expectedPrefsName)
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }

    private fun findFile(rootDir: String, relativePath: String): File {
        val rootFile = File(rootDir, relativePath)
        if (rootFile.exists()) {
            return rootFile
        }

        // If we are already in the 'app' directory, adjust the path
        val parentDir = File(rootDir).parentFile
        if (parentDir != null) {
             val parentFile = File(parentDir, relativePath)
             if (parentFile.exists()) return parentFile
        }

        // Fallback for when running in root, but the structure is directly `src`
        // (sometimes IDEs configure module test running differently)
        val directSrcFile = File(rootDir, relativePath.removePrefix("app/"))
        if (directSrcFile.exists()) return directSrcFile

        return rootFile // Return the default and let the assertion fail if it doesn't exist
    }
}
