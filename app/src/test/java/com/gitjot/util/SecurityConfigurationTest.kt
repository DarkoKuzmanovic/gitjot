package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class SecurityConfigurationTest {

    @Test
    fun backupRules_excludeEncryptedPreferences() {
        val backupRulesFile = getProjectFile("app/src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = getProjectFile("app/src/main/res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        val expectedPath = "${TokenManager.PREFS_NAME}.xml"

        assertThat(backupRulesContent).contains("path=\"$expectedPath\"")
        assertThat(dataExtractionRulesContent).contains("path=\"$expectedPath\"")

        // Ensure legacy path is removed completely
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }

    private fun getProjectFile(relativePath: String): File {
        val userDir = System.getProperty("user.dir") ?: ""

        // Handle CI vs Local paths
        val possiblePaths = listOf(
            Paths.get(userDir, relativePath).toFile(),
            Paths.get(userDir, "..", relativePath).toFile()
        )

        return possiblePaths.firstOrNull { it.exists() } ?: possiblePaths.first()
    }
}
