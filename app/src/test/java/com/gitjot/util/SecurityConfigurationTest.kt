package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun verifySecureAuthPrefsExcludedFromBackup() {
        val userDir = System.getProperty("user.dir") ?: ""

        // Handle variations in test working directory (module vs project root)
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

        // Ensure the secure preferences file is explicitly excluded
        assertThat(backupRulesContent).contains(expectedPrefFile)
        assertThat(dataExtractionRulesContent).contains(expectedPrefFile)

        // Ensure legacy prefs are NOT there, but use exact quotes because
        // "auth_prefs.xml" is a substring of "secure_auth_prefs.xml"
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
