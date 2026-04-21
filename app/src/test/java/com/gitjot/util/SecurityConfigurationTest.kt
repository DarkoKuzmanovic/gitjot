package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun backupRules_excludeSecureAuthPrefs() {
        val backupRulesFile = getProjectFile("app/src/main/res/xml/backup_rules.xml")
        assertThat(backupRulesFile.exists()).isTrue()

        val content = backupRulesFile.readText()
        val expectedFilename = "${TokenManager.PREFS_NAME}.xml"

        // It must NOT include the legacy file name
        assertThat(content).doesNotContain("\"auth_prefs.xml\"")

        // It MUST include the new file name
        assertThat(content).contains("\"$expectedFilename\"")
    }

    @Test
    fun dataExtractionRules_excludeSecureAuthPrefs() {
        val dataExtractionRulesFile = getProjectFile("app/src/main/res/xml/data_extraction_rules.xml")
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val content = dataExtractionRulesFile.readText()
        val expectedFilename = "${TokenManager.PREFS_NAME}.xml"

        // It must NOT include the legacy file name
        assertThat(content).doesNotContain("\"auth_prefs.xml\"")

        // It MUST include the new file name
        assertThat(content).contains("\"$expectedFilename\"")
    }

    private fun getProjectFile(relativePath: String): File {
        val userDir = System.getProperty("user.dir") ?: ""
        var file = File(userDir, relativePath)

        // If we're already running inside the 'app' module, adjust path
        if (!file.exists() && userDir.endsWith("app")) {
            file = File(userDir.replaceAfterLast("app", ""), relativePath.removePrefix("app/"))
        } else if (!file.exists() && File(userDir, "app").exists()) {
             // We are at project root but the path doesn't start with app maybe? Just as fallback.
        }

        // Another fallback: let's try just the relative path from where we are
        if (!file.exists()) {
             file = File(relativePath)
        }
        if(!file.exists()){
             file = File(relativePath.removePrefix("app/"))
        }

        return file
    }
}
