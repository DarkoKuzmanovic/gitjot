package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testBackupRulesExcludesEncryptedPrefs() {
        val rootDir = System.getProperty("user.dir") ?: ""
        val backupRulesFile = File(rootDir, "app/src/main/res/xml/backup_rules.xml").let {
            if (it.exists()) it else File(rootDir, "src/main/res/xml/backup_rules.xml")
        }
        val dataExtractionRulesFile = File(rootDir, "app/src/main/res/xml/data_extraction_rules.xml").let {
            if (it.exists()) it else File(rootDir, "src/main/res/xml/data_extraction_rules.xml")
        }

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        val expectedExclude = "${TokenManager.PREFS_NAME}.xml"

        assertThat(backupRulesContent).contains(expectedExclude)
        assertThat(dataExtractionRulesContent).contains(expectedExclude)

        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
