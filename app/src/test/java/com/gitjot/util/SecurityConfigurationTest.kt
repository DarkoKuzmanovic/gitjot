package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `android allowBackup is disabled in AndroidManifest`() {
        // Read the manifest file. We check both paths depending on where the test runs from
        val manifestFile = listOf(
            File("src/main/AndroidManifest.xml"),
            File("app/src/main/AndroidManifest.xml"),
            File(System.getProperty("user.dir"), "app/src/main/AndroidManifest.xml")
        ).firstOrNull { it.exists() } ?: throw IllegalStateException("Could not find AndroidManifest.xml")

        val manifestContent = manifestFile.readText()

        // It must explicitly disable backup
        assertThat(manifestContent).contains("android:allowBackup=\"false\"")
        assertThat(manifestContent).doesNotContain("android:allowBackup=\"true\"")
    }

    @Test
    fun `secure_auth_prefs are correctly excluded from backups`() {
        // Get the private PREFS_NAME from TokenManager
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val expectedExclusion = "$prefsName.xml"

        // Check backup_rules.xml
        val backupRulesFile = listOf(
            File("src/main/res/xml/backup_rules.xml"),
            File("app/src/main/res/xml/backup_rules.xml"),
            File(System.getProperty("user.dir"), "app/src/main/res/xml/backup_rules.xml")
        ).firstOrNull { it.exists() } ?: throw IllegalStateException("Could not find backup_rules.xml")

        val backupRulesContent = backupRulesFile.readText()
        assertThat(backupRulesContent).contains("<exclude domain=\"sharedpref\" path=\"$expectedExclusion\" />")
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")

        // Check data_extraction_rules.xml
        val extractionRulesFile = listOf(
            File("src/main/res/xml/data_extraction_rules.xml"),
            File("app/src/main/res/xml/data_extraction_rules.xml"),
            File(System.getProperty("user.dir"), "app/src/main/res/xml/data_extraction_rules.xml")
        ).firstOrNull { it.exists() } ?: throw IllegalStateException("Could not find data_extraction_rules.xml")

        val extractionRulesContent = extractionRulesFile.readText()
        assertThat(extractionRulesContent).contains("<exclude domain=\"sharedpref\" path=\"$expectedExclusion\" />")
        assertThat(extractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
