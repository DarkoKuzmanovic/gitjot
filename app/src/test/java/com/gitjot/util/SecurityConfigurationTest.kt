package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `encrypted shared preferences are excluded from backup`() {
        // Find the project directory
        val userDir = System.getProperty("user.dir") ?: ""
        val basePath = if (userDir.endsWith("app")) {
            userDir
        } else {
            "$userDir/app"
        }

        val backupRulesFile = File("$basePath/src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File("$basePath/src/main/res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        val expectedPrefFile = "${TokenManager.PREFS_NAME}.xml"

        // Verify the secure preferences are excluded
        assertThat(backupRulesContent).contains(expectedPrefFile)
        assertThat(dataExtractionRulesContent).contains(expectedPrefFile)

        // Verify legacy auth_prefs is not used by checking for exact string
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
