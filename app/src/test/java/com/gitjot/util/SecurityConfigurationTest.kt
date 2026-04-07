package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `encrypted shared preferences are excluded from backup`() {
        // Read the backup rules XML file
        val backupRulesFile = getProjectFile("app/src/main/res/xml/backup_rules.xml")
        assertThat(backupRulesFile.exists()).isTrue()
        val backupRulesContent = backupRulesFile.readText()

        // Read the data extraction rules XML file
        val dataExtractionRulesFile = getProjectFile("app/src/main/res/xml/data_extraction_rules.xml")
        assertThat(dataExtractionRulesFile.exists()).isTrue()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        // Verify that the correct EncryptedSharedPreferences file is excluded
        assertThat(backupRulesContent).contains("<exclude domain=\"sharedpref\" path=\"secure_auth_prefs.xml\" />")
        assertThat(dataExtractionRulesContent).contains("<exclude domain=\"sharedpref\" path=\"secure_auth_prefs.xml\" />")

        // Assert that the old file name is removed to avoid false positives in this test
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }

    private fun getProjectFile(relativePath: String): File {
        val rootPath = System.getProperty("user.dir") ?: ""
        val fileInRoot = File(rootPath, relativePath)

        // Handle CI vs local execution path differences
        if (fileInRoot.exists()) {
            return fileInRoot
        }

        val fileInApp = File(File(rootPath).parentFile, relativePath)
        if (fileInApp.exists()) {
            return fileInApp
        }

        // Fallback for direct execution
        return File(relativePath)
    }
}
