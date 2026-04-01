package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun backupRules_excludeEncryptedSharedPreferences() {
        val rootDir = System.getProperty("user.dir") ?: ""

        // Handle potential path differences (e.g. running from root vs app dir)
        val backupRulesFile = listOf(
            File(rootDir, "app/src/main/res/xml/backup_rules.xml"),
            File(rootDir, "src/main/res/xml/backup_rules.xml")
        ).firstOrNull { it.exists() }

        assertThat(backupRulesFile).isNotNull()
        val backupRulesContent = backupRulesFile!!.readText()

        // Assert new secure prefs are excluded
        assertThat(backupRulesContent).contains("path=\"${TokenManager.PREFS_NAME}.xml\"")

        // Assert old prefs are removed (use exact match to avoid substrings)
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }

    @Test
    fun dataExtractionRules_excludeEncryptedSharedPreferences() {
        val rootDir = System.getProperty("user.dir") ?: ""

        // Handle potential path differences
        val extractionRulesFile = listOf(
            File(rootDir, "app/src/main/res/xml/data_extraction_rules.xml"),
            File(rootDir, "src/main/res/xml/data_extraction_rules.xml")
        ).firstOrNull { it.exists() }

        assertThat(extractionRulesFile).isNotNull()
        val extractionRulesContent = extractionRulesFile!!.readText()

        // Assert new secure prefs are excluded
        assertThat(extractionRulesContent).contains("path=\"${TokenManager.PREFS_NAME}.xml\"")

        // Assert old prefs are removed (use exact match to avoid substrings)
        assertThat(extractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
