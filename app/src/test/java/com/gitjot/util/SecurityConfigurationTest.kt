package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `encrypted shared preferences are excluded from backups`() {
        val userDir = System.getProperty("user.dir") ?: ""

        // Handle CI vs local environments
        val basePath = if (userDir.endsWith("app")) {
            userDir
        } else {
            "$userDir/app"
        }

        val backupRulesFile = File("$basePath/src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File("$basePath/src/main/res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val expectedPath = "${TokenManager.PREFS_NAME}.xml"

        val backupRulesContent = backupRulesFile.readText()
        assertThat(backupRulesContent).contains(expectedPath)

        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertThat(dataExtractionRulesContent).contains(expectedPath)
    }
}
