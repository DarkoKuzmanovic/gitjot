package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testSecurePrefsExcludedFromBackup() {
        val prefsFileName = "${TokenManager.PREFS_NAME}.xml"

        val baseDir = System.getProperty("user.dir") ?: ""
        val appDir = if (baseDir.endsWith("app")) baseDir else "$baseDir/app"

        val backupRulesFile = File("$appDir/src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File("$appDir/src/main/res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        assertThat(backupRulesContent).contains(prefsFileName)
        assertThat(dataExtractionRulesContent).contains(prefsFileName)

        // Ensure legacy filename is not present to avoid confusion (auth_prefs is part of secure_auth_prefs, so we must check exact quotes)
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
