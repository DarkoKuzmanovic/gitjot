package com.gitjot.util

import org.junit.Test
import java.io.File
import com.google.common.truth.Truth.assertThat

class SecurityConfigurationTest {

    @Test
    fun verifySecurePrefsExcludedFromBackup() {
        // Resolve project root by finding settings.gradle.kts
        var rootDir = File(".").absoluteFile
        // If run from 'app' subdir, go up
        while (!File(rootDir, "settings.gradle.kts").exists() && rootDir.parentFile != null) {
            rootDir = rootDir.parentFile!!
        }

        println("Project root resolved to: ${rootDir.absolutePath}")

        val tokenManagerPath = "app/src/main/java/com/gitjot/util/TokenManager.kt"
        val backupRulesPath = "app/src/main/res/xml/backup_rules.xml"
        val dataExtractionRulesPath = "app/src/main/res/xml/data_extraction_rules.xml"

        val tokenManagerFile = File(rootDir, tokenManagerPath)
        val backupRulesFile = File(rootDir, backupRulesPath)
        val dataExtractionRulesFile = File(rootDir, dataExtractionRulesPath)

        assertThat(tokenManagerFile.exists()).isTrue()
        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        // Read TokenManager.kt and find the PREFS_NAME
        val tokenManagerContent = tokenManagerFile.readText()
        // Regex to find: private const val PREFS_NAME = "something"
        val prefsNameRegex = "private\\s+const\\s+val\\s+PREFS_NAME\\s*=\\s*\"([^\"]+)\"".toRegex()
        val matchResult = prefsNameRegex.find(tokenManagerContent)

        assertThat(matchResult).isNotNull()

        val prefsName = matchResult!!.groupValues[1]
        println("Found PREFS_NAME: $prefsName")

        // SharedPreferences adds .xml extension
        val prefsFileName = "$prefsName.xml"
        println("Expecting exclusion of: $prefsFileName")

        // Check backup_rules.xml
        val backupRulesContent = backupRulesFile.readText()
        assertThat(backupRulesContent).contains("path=\"$prefsFileName\"")

        // Check data_extraction_rules.xml
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertThat(dataExtractionRulesContent).contains("path=\"$prefsFileName\"")
    }
}
