package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import org.junit.Before

class SecurityConfigurationTest {

    private lateinit var manifestFile: File
    private lateinit var backupRulesFile: File
    private lateinit var dataExtractionRulesFile: File

    @Before
    fun setup() {
        val projectDir = System.getProperty("user.dir") ?: ""
        val appPath = if (projectDir.endsWith("app")) "" else "app/"

        manifestFile = File("$projectDir/${appPath}src/main/AndroidManifest.xml")
        backupRulesFile = File("$projectDir/${appPath}src/main/res/xml/backup_rules.xml")
        dataExtractionRulesFile = File("$projectDir/${appPath}src/main/res/xml/data_extraction_rules.xml")
    }

    @Test
    fun verifyBackupIsDisabledInManifest() {
        assertThat(manifestFile.exists()).isTrue()
        val manifestContent = manifestFile.readText()

        // Backup should be explicitly disabled
        assertThat(manifestContent).contains("android:allowBackup=\"false\"")
    }

    @Test
    fun verifySecureAuthPrefsExcludedFromBackup() {
        assertThat(backupRulesFile.exists()).isTrue()
        val backupRulesContent = backupRulesFile.readText()

        // The secure_auth_prefs.xml file must be excluded to prevent SecurityException crashes on restore
        assertThat(backupRulesContent).contains("\"secure_auth_prefs.xml\"")

        // Ensure legacy auth_prefs.xml is not the ONLY file excluded or is completely replaced
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }

    @Test
    fun verifySecureAuthPrefsExcludedFromDataExtraction() {
        assertThat(dataExtractionRulesFile.exists()).isTrue()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        // The secure_auth_prefs.xml file must be excluded from cloud backups for Android 12+
        assertThat(dataExtractionRulesContent).contains("\"secure_auth_prefs.xml\"")

        // Ensure legacy auth_prefs.xml is not there
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
