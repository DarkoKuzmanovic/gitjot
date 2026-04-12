package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `encrypted shared preferences file must be excluded from backups`() {
        // Find the project directory
        val userDir = System.getProperty("user.dir") ?: ""

        // Resolve paths correctly whether run from the project root or the app module
        val appDir = if (userDir.endsWith("app")) File(userDir) else File(userDir, "app")
        val backupRulesFile = File(appDir, "src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File(appDir, "src/main/res/xml/data_extraction_rules.xml")

        // Ensure both files exist
        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val expectedFileName = "${TokenManager.PREFS_NAME}.xml"

        // Verify backup rules
        val backupRulesContent = backupRulesFile.readText()
        assertThat(backupRulesContent).contains(expectedFileName)
        // Ensure the legacy auth_prefs.xml is NOT present
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")

        // Verify data extraction rules
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertThat(dataExtractionRulesContent).contains(expectedFileName)
        // Ensure the legacy auth_prefs.xml is NOT present
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
