package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testBackupRulesExcludeEncryptedPrefs() {
        val projectDir = System.getProperty("user.dir") ?: ""

        // Handle CI vs local execution paths
        val basePath = if (File(projectDir, "app").exists()) {
            File(projectDir, "app")
        } else {
            File(projectDir)
        }

        val backupRulesFile = File(basePath, "src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File(basePath, "src/main/res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val expectedExcludeString = "\"${TokenManager.PREFS_NAME}.xml\""
        val legacyExcludeString = "\"auth_prefs.xml\""

        val backupRulesContent = backupRulesFile.readText()
        assertThat(backupRulesContent).contains(expectedExcludeString)
        assertThat(backupRulesContent).doesNotContain(legacyExcludeString)

        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertThat(dataExtractionRulesContent).contains(expectedExcludeString)
        assertThat(dataExtractionRulesContent).doesNotContain(legacyExcludeString)
    }
}
