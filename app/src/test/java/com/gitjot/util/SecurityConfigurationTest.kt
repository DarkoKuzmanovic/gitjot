package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `encrypted shared preferences file must be excluded from backup`() {
        val projectDir = System.getProperty("user.dir") ?: ""

        // Find backup_rules.xml
        val backupRulesFile = File(projectDir, "app/src/main/res/xml/backup_rules.xml").let {
            if (it.exists()) it else File(projectDir, "src/main/res/xml/backup_rules.xml")
        }

        // Find data_extraction_rules.xml
        val dataExtractionRulesFile = File(projectDir, "app/src/main/res/xml/data_extraction_rules.xml").let {
            if (it.exists()) it else File(projectDir, "src/main/res/xml/data_extraction_rules.xml")
        }

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        // Verify that the correct filename is excluded
        // We know from TokenManager.kt that PREFS_NAME = "secure_auth_prefs"
        // The file created by EncryptedSharedPreferences appends ".xml"
        val expectedExcludedFile = "secure_auth_prefs.xml"

        assertThat(backupRulesContent).contains(expectedExcludedFile)
        assertThat(dataExtractionRulesContent).contains(expectedExcludedFile)

        // Ensure the old legacy file is not the only one being excluded or that we haven't typoed
        assertThat(backupRulesContent).doesNotContain("path=\"auth_prefs.xml\"")
        assertThat(dataExtractionRulesContent).doesNotContain("path=\"auth_prefs.xml\"")
    }
}
