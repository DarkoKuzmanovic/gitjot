package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `android allowBackup is disabled in AndroidManifest`() {
        val rootDir = System.getProperty("user.dir") ?: ""
        var manifestFile = File(rootDir, "src/main/AndroidManifest.xml")
        if (!manifestFile.exists()) {
            manifestFile = File(rootDir, "app/src/main/AndroidManifest.xml")
        }

        assertThat(manifestFile.exists()).isTrue()
        val content = manifestFile.readText()

        // Assert allowBackup is explicitly false
        assertThat(content).contains("android:allowBackup=\"false\"")
    }

    @Test
    fun `TokenManager PREFS_NAME is correctly excluded from backups`() {
        // Read TokenManager to get PREFS_NAME (since it's private, we read the source)
        val rootDir = System.getProperty("user.dir") ?: ""
        var tokenManagerFile = File(rootDir, "src/main/java/com/gitjot/util/TokenManager.kt")
        if (!tokenManagerFile.exists()) {
            tokenManagerFile = File(rootDir, "app/src/main/java/com/gitjot/util/TokenManager.kt")
        }

        assertThat(tokenManagerFile.exists()).isTrue()
        val tmContent = tokenManagerFile.readText()

        // Find the PREFS_NAME value
        val prefsNameRegex = """private const val PREFS_NAME = "([^"]+)"""".toRegex()
        val matchResult = prefsNameRegex.find(tmContent)
        val prefsName = matchResult?.groups?.get(1)?.value

        assertThat(prefsName).isNotNull()

        // EncryptedSharedPreferences appends .xml
        val expectedExcludedFile = "$prefsName.xml"

        // Check backup_rules.xml
        var backupRulesFile = File(rootDir, "src/main/res/xml/backup_rules.xml")
        if (!backupRulesFile.exists()) {
            backupRulesFile = File(rootDir, "app/src/main/res/xml/backup_rules.xml")
        }
        assertThat(backupRulesFile.exists()).isTrue()
        val backupRulesContent = backupRulesFile.readText()

        assertThat(backupRulesContent).contains(expectedExcludedFile)
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")

        // Check data_extraction_rules.xml
        var extractionRulesFile = File(rootDir, "src/main/res/xml/data_extraction_rules.xml")
        if (!extractionRulesFile.exists()) {
            extractionRulesFile = File(rootDir, "app/src/main/res/xml/data_extraction_rules.xml")
        }
        assertThat(extractionRulesFile.exists()).isTrue()
        val extractionRulesContent = extractionRulesFile.readText()

        assertThat(extractionRulesContent).contains(expectedExcludedFile)
        assertThat(extractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
