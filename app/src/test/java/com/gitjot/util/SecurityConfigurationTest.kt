package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun backupRules_excludeEncryptedSharedPreferences() {
        // Resolve project root taking into account different execution contexts (e.g. CI vs IDE)
        val userDir = System.getProperty("user.dir") ?: ""
        val basePath = if (userDir.endsWith("app")) userDir else "$userDir/app"

        val backupRulesFile = File("$basePath/src/main/res/xml/backup_rules.xml")
        assertThat(backupRulesFile.exists()).isTrue()

        val content = backupRulesFile.readText()
        val expectedExclusion = "<exclude domain=\"sharedpref\" path=\"${TokenManager.PREFS_NAME}.xml\" />"

        assertThat(content.replace("\\s+".toRegex(), " ")).contains(expectedExclusion.replace("\\s+".toRegex(), " "))
    }

    @Test
    fun dataExtractionRules_excludeEncryptedSharedPreferences() {
        val userDir = System.getProperty("user.dir") ?: ""
        val basePath = if (userDir.endsWith("app")) userDir else "$userDir/app"

        val extractionRulesFile = File("$basePath/src/main/res/xml/data_extraction_rules.xml")
        assertThat(extractionRulesFile.exists()).isTrue()

        val content = extractionRulesFile.readText()
        val expectedExclusion = "<exclude domain=\"sharedpref\" path=\"${TokenManager.PREFS_NAME}.xml\" />"

        assertThat(content.replace("\\s+".toRegex(), " ")).contains(expectedExclusion.replace("\\s+".toRegex(), " "))
    }
}
