package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun encryptedAuthPrefsExcludedFromBackup() {
        // Accessing the constant from TokenManager
        // This ensures that if the constant in code changes, this test will fail
        // if the XML files are not also updated.
        val prefsName = TokenManager.PREFS_NAME
        val expectedFileName = "$prefsName.xml"

        // Verify backup_rules.xml
        val backupRulesFile = File("src/main/res/xml/backup_rules.xml")
        // Check if file exists relative to module root or project root.
        // In Android Studio/Gradle, the working directory for unit tests is usually the project root.
        // However, sometimes it's the module root. I'll try both or checking relative to "app/".

        // Let's assume project root execution first based on previous ls.
        var file = File("app/src/main/res/xml/backup_rules.xml")
        if (!file.exists()) {
             // Fallback if running from module directory
             file = File("src/main/res/xml/backup_rules.xml")
        }

        assertThat(file.exists()).isTrue()
        val backupRulesContent = file.readText()

        // We look for the exact exclusion line.
        // Note: XML spacing might vary, but we expect standard formatting.
        // If formatting changes, we might need a more robust check, but for now exact string match is good for security verification.
        assertThat(backupRulesContent).contains("<exclude domain=\"sharedpref\" path=\"$expectedFileName\" />")

        // Verify data_extraction_rules.xml
        var extractionFile = File("app/src/main/res/xml/data_extraction_rules.xml")
        if (!extractionFile.exists()) {
             extractionFile = File("src/main/res/xml/data_extraction_rules.xml")
        }

        assertThat(extractionFile.exists()).isTrue()
        val extractionRulesContent = extractionFile.readText()

        assertThat(extractionRulesContent).contains("<exclude domain=\"sharedpref\" path=\"$expectedFileName\" />")
    }
}
