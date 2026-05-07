package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getFileContent(relativePath: String): String {
        val userDir = System.getProperty("user.dir") ?: ""
        var file = File(userDir, "app/$relativePath")
        if (!file.exists()) {
            file = File(userDir, relativePath)
        }
        return file.readText()
    }

    @Test
    fun testAllowBackupIsFalse() {
        val content = getFileContent("src/main/AndroidManifest.xml")
        assertThat(content).contains("android:allowBackup=\"false\"")
    }

    @Test
    fun testBackupRulesExcludeSecureAuthPrefs() {
        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String
        val expectedPath = "$prefsName.xml"

        val backupContent = getFileContent("src/main/res/xml/backup_rules.xml")
        assertThat(backupContent).contains("path=\"$expectedPath\"")
        assertThat(backupContent).doesNotContain("\"auth_prefs.xml\"")

        val extractionContent = getFileContent("src/main/res/xml/data_extraction_rules.xml")
        assertThat(extractionContent).contains("path=\"$expectedPath\"")
        assertThat(extractionContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
