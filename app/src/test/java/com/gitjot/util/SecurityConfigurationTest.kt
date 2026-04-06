package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testBackupRulesExcludeSecureAuthPrefs() {
        val prefsFileName = "${TokenManager.PREFS_NAME}.xml"

        // Resolve project root taking into account execution context
        val userDir = System.getProperty("user.dir") ?: ""
        val appDir = if (userDir.endsWith("app")) userDir else "$userDir/app"

        val backupRulesFile = File("$appDir/src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File("$appDir/src/main/res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        assertThat(backupRulesContent).contains(prefsFileName)
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")

        assertThat(dataExtractionRulesContent).contains(prefsFileName)
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
