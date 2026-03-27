package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testBackupRulesExcludesEncryptedPrefs() {
        val userDir = System.getProperty("user.dir") ?: ""
        val basePath = if (userDir.endsWith("app")) userDir else "$userDir/app"
        val backupRulesFile = File(basePath, "src/main/res/xml/backup_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        val content = backupRulesFile.readText()

        val expectedPrefFile = "${TokenManager.PREFS_NAME}.xml"

        assertThat(content).contains(expectedPrefFile)
        assertThat(content).doesNotContain("\"auth_prefs.xml\"")
    }

    @Test
    fun testDataExtractionRulesExcludesEncryptedPrefs() {
        val userDir = System.getProperty("user.dir") ?: ""
        val basePath = if (userDir.endsWith("app")) userDir else "$userDir/app"
        val dataExtractionRulesFile = File(basePath, "src/main/res/xml/data_extraction_rules.xml")

        assertThat(dataExtractionRulesFile.exists()).isTrue()
        val content = dataExtractionRulesFile.readText()

        val expectedPrefFile = "${TokenManager.PREFS_NAME}.xml"

        assertThat(content).contains(expectedPrefFile)
        assertThat(content).doesNotContain("\"auth_prefs.xml\"")
    }
}
