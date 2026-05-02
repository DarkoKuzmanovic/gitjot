package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun verifyAndroidBackupIsDisabled() {
        val rootDir = System.getProperty("user.dir") ?: ""
        val manifestFile = File(rootDir, "app/src/main/AndroidManifest.xml").let {
            if (it.exists()) it else File(rootDir, "src/main/AndroidManifest.xml")
        }

        assertThat(manifestFile.exists()).isTrue()
        val manifestContent = manifestFile.readText()

        assertThat(manifestContent).contains("android:allowBackup=\"false\"")
    }

    @Test
    fun verifyBackupRulesExcludeSecureAuthPrefs() {
        val rootDir = System.getProperty("user.dir") ?: ""
        val backupRulesFile = File(rootDir, "app/src/main/res/xml/backup_rules.xml").let {
            if (it.exists()) it else File(rootDir, "src/main/res/xml/backup_rules.xml")
        }

        assertThat(backupRulesFile.exists()).isTrue()
        val backupRulesContent = backupRulesFile.readText()

        val prefsName = getPrefsNameFromTokenManager()
        val expectedFileName = "$prefsName.xml"

        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")
        assertThat(backupRulesContent).contains(expectedFileName)
    }

    @Test
    fun verifyDataExtractionRulesExcludeSecureAuthPrefs() {
        val rootDir = System.getProperty("user.dir") ?: ""
        val dataExtractionRulesFile = File(rootDir, "app/src/main/res/xml/data_extraction_rules.xml").let {
            if (it.exists()) it else File(rootDir, "src/main/res/xml/data_extraction_rules.xml")
        }

        assertThat(dataExtractionRulesFile.exists()).isTrue()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        val prefsName = getPrefsNameFromTokenManager()
        val expectedFileName = "$prefsName.xml"

        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
        assertThat(dataExtractionRulesContent).contains(expectedFileName)
    }

    private fun getPrefsNameFromTokenManager(): String {
        val javaField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        javaField.isAccessible = true
        return javaField.get(null) as String
    }
}
