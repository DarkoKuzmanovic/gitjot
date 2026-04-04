package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `secure prefs should be excluded from backups`() {
        // Resolve path to the app module where the backup_rules.xml file is located
        val userDir = System.getProperty("user.dir") ?: ""
        val appDir = if (userDir.endsWith("app")) userDir else "$userDir/app"
        val backupRulesFile = File("$appDir/src/main/res/xml/backup_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        val backupRulesContent = backupRulesFile.readText()

        // Assert that the explicit sharedpref exclusion is in the backup rules
        assertThat(backupRulesContent).contains("\"secure_auth_prefs.xml\"")
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }

    @Test
    fun `secure prefs should be excluded from data extraction`() {
        val userDir = System.getProperty("user.dir") ?: ""
        val appDir = if (userDir.endsWith("app")) userDir else "$userDir/app"
        val dataExtractionRulesFile = File("$appDir/src/main/res/xml/data_extraction_rules.xml")

        assertThat(dataExtractionRulesFile.exists()).isTrue()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        // Assert that the explicit sharedpref exclusion is in the data extraction rules
        assertThat(dataExtractionRulesContent).contains("\"secure_auth_prefs.xml\"")
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
