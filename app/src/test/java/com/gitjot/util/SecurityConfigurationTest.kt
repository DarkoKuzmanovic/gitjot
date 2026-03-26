package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getProjectDir(): File {
        val userDir = System.getProperty("user.dir") ?: ""
        // Handle differences between running from CLI vs IDE
        return if (userDir.endsWith("app")) File(userDir).parentFile!! else File(userDir)
    }

    @Test
    fun `encrypted shared preferences are excluded from auto backup`() {
        val projectDir = getProjectDir()
        val backupRulesFile = File(projectDir, "app/src/main/res/xml/backup_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()

        val content = backupRulesFile.readText()

        // Assert that the exact PREFS_NAME with .xml extension is excluded
        val expectedExclusionPath = "${TokenManager.PREFS_NAME}.xml"
        assertThat(content).contains(expectedExclusionPath)
        assertThat(content).contains("<exclude domain=\"sharedpref\" path=\"$expectedExclusionPath\" />")

        // Assert that the legacy auth_prefs.xml is NOT present
        assertThat(content).doesNotContain("\"auth_prefs.xml\"")
    }

    @Test
    fun `encrypted shared preferences are excluded from data extraction`() {
        val projectDir = getProjectDir()
        val dataExtractionRulesFile = File(projectDir, "app/src/main/res/xml/data_extraction_rules.xml")

        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val content = dataExtractionRulesFile.readText()

        // Assert that the exact PREFS_NAME with .xml extension is excluded
        val expectedExclusionPath = "${TokenManager.PREFS_NAME}.xml"
        assertThat(content).contains(expectedExclusionPath)
        assertThat(content).contains("<exclude domain=\"sharedpref\" path=\"$expectedExclusionPath\" />")

        // Assert that the legacy auth_prefs.xml is NOT present
        assertThat(content).doesNotContain("\"auth_prefs.xml\"")
    }
}
