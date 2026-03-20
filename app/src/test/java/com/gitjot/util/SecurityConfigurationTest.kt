package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `encrypted shared preferences must be excluded from backup`() {
        val rootPath = System.getProperty("user.dir") ?: ""
        val appPath = if (rootPath.endsWith("app")) rootPath else "$rootPath/app"

        val backupRulesFile = File("$appPath/src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File("$appPath/src/main/res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        val expectedExclude = "<exclude domain=\"sharedpref\" path=\"${TokenManager.PREFS_NAME}.xml\" />"

        assertThat(backupRulesContent).contains(expectedExclude)
        assertThat(dataExtractionRulesContent).contains(expectedExclude)
    }
}
