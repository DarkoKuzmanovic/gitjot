package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun encryptedSharedPreferencesShouldBeExcludedFromBackup() {
        val prefsName = TokenManager.PREFS_NAME
        // EncryptedSharedPreferences appends .xml to the file name
        val prefsFileName = "$prefsName.xml"

        val projectDir = File(System.getProperty("user.dir"))
        var backupRulesFile = File(projectDir, "app/src/main/res/xml/backup_rules.xml")
        if (!backupRulesFile.exists()) {
             backupRulesFile = File(projectDir, "src/main/res/xml/backup_rules.xml")
        }

        var dataExtractionRulesFile = File(projectDir, "app/src/main/res/xml/data_extraction_rules.xml")
        if (!dataExtractionRulesFile.exists()) {
             dataExtractionRulesFile = File(projectDir, "src/main/res/xml/data_extraction_rules.xml")
        }

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        // Check if the preferences file is excluded in backup_rules.xml
        // We look for path="secure_auth_prefs.xml"
        assertThat(backupRulesContent).contains("path=\"$prefsFileName\"")

        // Check if the preferences file is excluded in data_extraction_rules.xml
        assertThat(dataExtractionRulesContent).contains("path=\"$prefsFileName\"")
    }
}
