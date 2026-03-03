package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testEncryptedPrefsExcludedFromBackup() {
        val prefsFileName = "${TokenManager.PREFS_NAME}.xml"

        // Handle working directory discrepancies (e.g., CI vs local execution)
        val userDir = System.getProperty("user.dir") ?: ""
        val basePath = if (userDir.endsWith("/app")) {
            userDir
        } else {
            "$userDir/app"
        }

        val backupRulesFile = File("$basePath/src/main/res/xml/backup_rules.xml")
        assertThat(backupRulesFile.exists()).isTrue()
        val backupRulesContent = backupRulesFile.readText()
        assertThat(backupRulesContent).contains("""path="$prefsFileName"""")

        val dataExtractionRulesFile = File("$basePath/src/main/res/xml/data_extraction_rules.xml")
        assertThat(dataExtractionRulesFile.exists()).isTrue()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertThat(dataExtractionRulesContent).contains("""path="$prefsFileName"""")
    }
}
