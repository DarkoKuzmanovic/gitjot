package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `encrypted preferences file is excluded from backup rules`() {
        val backupRulesFile = getProjectFile("app/src/main/res/xml/backup_rules.xml")
        val content = backupRulesFile.readText()

        // Assert that the new preferences file name is correctly used
        val expectedFileName = "${TokenManager.PREFS_NAME}.xml"
        assertThat(content).contains(expectedFileName)

        // Assert that the legacy preferences file name is NOT used
        assertThat(content).doesNotContain("\"auth_prefs.xml\"")
    }

    @Test
    fun `encrypted preferences file is excluded from data extraction rules`() {
        val dataExtractionRulesFile = getProjectFile("app/src/main/res/xml/data_extraction_rules.xml")
        val content = dataExtractionRulesFile.readText()

        // Assert that the new preferences file name is correctly used
        val expectedFileName = "${TokenManager.PREFS_NAME}.xml"
        assertThat(content).contains(expectedFileName)

        // Assert that the legacy preferences file name is NOT used
        assertThat(content).doesNotContain("\"auth_prefs.xml\"")
    }

    private fun getProjectFile(relativePath: String): File {
        val baseDir = System.getProperty("user.dir") ?: ""
        var file = File(baseDir, relativePath)

        if (!file.exists() && baseDir.endsWith("/app")) {
            // Running from within the app module directory (e.g. some IDEs)
            file = File(File(baseDir).parentFile, relativePath)
        }

        assertThat(file.exists()).isTrue()
        return file
    }
}
