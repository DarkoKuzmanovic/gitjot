package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `encrypted shared preferences are excluded from backup`() {
        val backupRulesFile = getResFile("src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = getResFile("src/main/res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val expectedFileName = "${TokenManager.PREFS_NAME}.xml"

        val backupRulesContent = backupRulesFile.readText()
        assertThat(backupRulesContent).contains(expectedFileName)
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")

        val dataExtractionContent = dataExtractionRulesFile.readText()
        assertThat(dataExtractionContent).contains(expectedFileName)
        assertThat(dataExtractionContent).doesNotContain("\"auth_prefs.xml\"")
    }

    private fun getResFile(relativePath: String): File {
        val userDir = System.getProperty("user.dir") ?: ""
        val possiblePaths = listOf(
            File(userDir, relativePath),
            File(userDir, "app/$relativePath")
        )
        return possiblePaths.firstOrNull { it.exists() }
            ?: throw AssertionError("File not found: $relativePath in $userDir")
    }
}
