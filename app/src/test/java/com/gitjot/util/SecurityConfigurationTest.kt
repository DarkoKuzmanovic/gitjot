package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    @Test
    fun `secure shared preferences should be excluded from backups`() {
        val rootPath = System.getProperty("user.dir") ?: ""
        val appPath = if (rootPath.endsWith("app")) rootPath else "$rootPath/app"

        // Read backup_rules.xml
        val backupRulesFile = File("$appPath/src/main/res/xml/backup_rules.xml")
        assertThat(backupRulesFile.exists()).isTrue()

        val backupRulesContent = backupRulesFile.readText()

        // Assert that the explicit PREFS_NAME (secure_auth_prefs.xml) is in the backup rules
        assertThat(backupRulesContent).contains("<exclude domain=\"sharedpref\" path=\"${TokenManager.PREFS_NAME}.xml\" />")

        // Read data_extraction_rules.xml
        val dataExtractionRulesFile = File("$appPath/src/main/res/xml/data_extraction_rules.xml")
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        // Assert that the explicit PREFS_NAME (secure_auth_prefs.xml) is in the data extraction rules
        assertThat(dataExtractionRulesContent).contains("<exclude domain=\"sharedpref\" path=\"${TokenManager.PREFS_NAME}.xml\" />")
    }
}
