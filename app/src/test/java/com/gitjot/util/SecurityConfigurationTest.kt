package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getProjectRoot(): String {
        return System.getProperty("user.dir") ?: ""
    }

    private fun getXmlFile(relativePath: String): File {
        val root = getProjectRoot()
        // Handle potential differences in working directory (e.g. CI vs local execution)
        val fileInApp = File(root, "app/$relativePath")
        val fileInRoot = File(root, relativePath)

        return if (fileInApp.exists()) fileInApp else fileInRoot
    }

    @Test
    fun `secure_auth_prefs should be excluded in backup_rules xml`() {
        val backupRulesFile = getXmlFile("src/main/res/xml/backup_rules.xml")
        assertThat(backupRulesFile.exists()).isTrue()

        val content = backupRulesFile.readText()
        val expectedExclusion = "<exclude domain=\"sharedpref\" path=\"${TokenManager.PREFS_NAME}.xml\" />"

        assertThat(content).contains(expectedExclusion)
    }

    @Test
    fun `secure_auth_prefs should be excluded in data_extraction_rules xml`() {
        val dataExtractionRulesFile = getXmlFile("src/main/res/xml/data_extraction_rules.xml")
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val content = dataExtractionRulesFile.readText()
        val expectedExclusion = "<exclude domain=\"sharedpref\" path=\"${TokenManager.PREFS_NAME}.xml\" />"

        assertThat(content).contains(expectedExclusion)
    }
}
