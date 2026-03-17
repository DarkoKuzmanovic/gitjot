package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `ensure secure prefs are excluded from backup`() {
        val userDir = System.getProperty("user.dir") ?: ""
        val appDir = if (userDir.endsWith("app")) userDir else "$userDir/app"

        val backupRulesFile = File("$appDir/src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File("$appDir/src/main/res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        val expectedExclude = "<exclude domain=\"sharedpref\" path=\"${TokenManager.PREFS_NAME}.xml\" />"

        assertThat(backupRulesContent).contains(expectedExclude)
        assertThat(dataExtractionRulesContent).contains(expectedExclude)
    }
}
