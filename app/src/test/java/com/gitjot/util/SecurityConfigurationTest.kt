package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testSecureAuthPrefsExcludedFromBackup() {
        val userDir = System.getProperty("user.dir") ?: ""

        // Define paths properly accounting for working directory
        val isAppModule = userDir.endsWith("/app")
        val prefix = if (isAppModule) "" else "app/"

        val backupRulesFile = File("$userDir/$prefix", "src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File("$userDir/$prefix", "src/main/res/xml/data_extraction_rules.xml")

        // Fallback for paths without the userDir
        val backupRulesFileLocal = File("${prefix}src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFileLocal = File("${prefix}src/main/res/xml/data_extraction_rules.xml")

        // Use the files that exist
        val backupRulesContent = if (backupRulesFile.exists()) backupRulesFile.readText() else backupRulesFileLocal.readText()
        val dataExtractionRulesContent = if (dataExtractionRulesFile.exists()) dataExtractionRulesFile.readText() else dataExtractionRulesFileLocal.readText()

        val expectedPrefFileName = "${TokenManager.PREFS_NAME}.xml"

        // Verify the secure prefs file is explicitly excluded
        assertThat(backupRulesContent).contains(expectedPrefFileName)
        assertThat(dataExtractionRulesContent).contains(expectedPrefFileName)

        // Ensure legacy references are removed completely (using exact quotes to avoid substring match of the secure one)
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
