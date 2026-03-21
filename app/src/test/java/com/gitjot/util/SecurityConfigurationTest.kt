package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `encrypted shared preferences must be excluded from backup`() {
        val userDir = System.getProperty("user.dir") ?: ""

        // Handle path differences whether run from root or app module
        val basePath = if (userDir.endsWith("app")) {
            "src/main/res/xml"
        } else {
            "app/src/main/res/xml"
        }

        val backupRulesFile = File(basePath, "backup_rules.xml")
        val dataExtractionRulesFile = File(basePath, "data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val expectedPrefFile = "${TokenManager.PREFS_NAME}.xml"
        val expectedExclusion = "<exclude domain=\"sharedpref\" path=\"$expectedPrefFile\" />"

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionContent = dataExtractionRulesFile.readText()

        assertThat(backupRulesContent).contains(expectedExclusion)
        assertThat(dataExtractionContent).contains(expectedExclusion)
    }
}
