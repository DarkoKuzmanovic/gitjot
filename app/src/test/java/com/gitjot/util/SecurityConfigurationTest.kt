package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testEncryptedPrefsExcludedFromBackup() {
        // Read backup_rules.xml and data_extraction_rules.xml
        val projectDir = System.getProperty("user.dir") ?: ""

        val backupRulesPath = if (projectDir.endsWith("app")) "src/main/res/xml/backup_rules.xml" else "app/src/main/res/xml/backup_rules.xml"
        val dataExtractionRulesPath = if (projectDir.endsWith("app")) "src/main/res/xml/data_extraction_rules.xml" else "app/src/main/res/xml/data_extraction_rules.xml"

        val backupRulesFile = File(projectDir, backupRulesPath)
        val dataExtractionRulesFile = File(projectDir, dataExtractionRulesPath)

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        val expectedFileName = "${TokenManager.PREFS_NAME}.xml"

        assertThat(backupRulesContent).contains(expectedFileName)
        assertThat(dataExtractionRulesContent).contains(expectedFileName)

        // Ensure legacy "auth_prefs.xml" is completely removed
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
