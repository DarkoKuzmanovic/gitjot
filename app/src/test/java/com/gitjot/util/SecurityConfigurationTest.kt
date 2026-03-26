package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class SecurityConfigurationTest {

    @Test
    fun `secure_auth_prefs must be excluded from backup rules`() {
        // Read backup_rules.xml
        val backupRulesFile = getProjectFile("app/src/main/res/xml/backup_rules.xml")
        assertThat(backupRulesFile.exists()).isTrue()

        val backupRulesContent = backupRulesFile.readText()

        // Assert that PREFS_NAME is excluded
        val expectedExclude = "<exclude domain=\"sharedpref\" path=\"${TokenManager.PREFS_NAME}.xml\" />"
        assertThat(backupRulesContent).contains(expectedExclude)
    }

    @Test
    fun `secure_auth_prefs must be excluded from data extraction rules`() {
        // Read data_extraction_rules.xml
        val dataExtractionRulesFile = getProjectFile("app/src/main/res/xml/data_extraction_rules.xml")
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        // Assert that PREFS_NAME is excluded
        val expectedExclude = "<exclude domain=\"sharedpref\" path=\"${TokenManager.PREFS_NAME}.xml\" />"
        assertThat(dataExtractionRulesContent).contains(expectedExclude)
    }

    /**
     * Helper to resolve paths regardless of whether the test is run from
     * the project root or the app/ module directory.
     */
    private fun getProjectFile(relativePath: String): File {
        val userDir = System.getProperty("user.dir") ?: ""
        val fileFromRoot = File(userDir, relativePath)
        if (fileFromRoot.exists()) return fileFromRoot

        // If run from within the app module, adjust the path
        val fileFromModule = File(userDir, relativePath.removePrefix("app/"))
        return fileFromModule
    }
}
