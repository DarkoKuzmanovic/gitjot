package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class SecurityConfigurationTest {

    @Test
    fun `encrypted shared prefs should be excluded from android backups`() {
        val backupRulesFile = getProjectFile("app/src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = getProjectFile("app/src/main/res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        val expectedPrefFile = "${TokenManager.PREFS_NAME}.xml"

        // Ensure the correct secure prefs file is excluded
        assertThat(backupRulesContent).contains(expectedPrefFile)
        assertThat(dataExtractionRulesContent).contains(expectedPrefFile)

        // Ensure legacy/incorrect auth_prefs.xml is not present
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }

    private fun getProjectFile(relativePath: String): File {
        val userDir = System.getProperty("user.dir") ?: ""
        val fileInRoot = File(userDir, relativePath)

        // If run from within 'app' module, adjust the path
        if (!fileInRoot.exists() && userDir.endsWith("/app")) {
            return File(File(userDir).parentFile, relativePath)
        }

        return fileInRoot
    }
}
