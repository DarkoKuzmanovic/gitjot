package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class SecurityConfigurationTest {

    @Test
    fun `secure_auth_prefs is excluded from android backups`() {
        val backupRulesFile = getProjectFile("app/src/main/res/xml/backup_rules.xml")
        assertThat(backupRulesFile.exists()).isTrue()

        val content = backupRulesFile.readText()

        // Assert that legacy prefs are gone
        assertThat(content).doesNotContain("\"auth_prefs.xml\"")

        // Assert that new secure prefs are excluded
        assertThat(content).contains("<exclude domain=\"sharedpref\" path=\"secure_auth_prefs.xml\" />")
    }

    @Test
    fun `secure_auth_prefs is excluded from data extraction rules`() {
        val rulesFile = getProjectFile("app/src/main/res/xml/data_extraction_rules.xml")
        assertThat(rulesFile.exists()).isTrue()

        val content = rulesFile.readText()

        // Assert that legacy prefs are gone
        assertThat(content).doesNotContain("\"auth_prefs.xml\"")

        // Assert that new secure prefs are excluded
        assertThat(content).contains("<exclude domain=\"sharedpref\" path=\"secure_auth_prefs.xml\" />")
    }

    @Test
    fun `TokenManager PREFS_NAME must match backup exclusion path`() {
        val tokenManagerFile = getProjectFile("app/src/main/java/com/gitjot/util/TokenManager.kt")
        assertThat(tokenManagerFile.exists()).isTrue()

        val content = tokenManagerFile.readText()

        // It must use the secure name that is excluded from backups
        assertThat(content).contains("private const val PREFS_NAME = \"secure_auth_prefs\"")

        // It must NOT use the old name
        assertThat(content).doesNotContain("private const val PREFS_NAME = \"auth_prefs\"")
    }

    private fun getProjectFile(relativePath: String): File {
        val userDir = System.getProperty("user.dir") ?: ""

        // When running tests via Gradle or IDE, the working directory varies.
        // It might be the root project dir or the module dir.
        var file = Paths.get(userDir, relativePath).toFile()
        if (!file.exists()) {
             // Fallback: If we're inside the 'app' module dir, strip the 'app/' prefix
             if (relativePath.startsWith("app/")) {
                 val fallbackPath = relativePath.substring(4)
                 file = Paths.get(userDir, fallbackPath).toFile()
             }
        }

        if (!file.exists()) {
             // Fallback: Try going up one level (e.g., if we're in app/build/...)
             file = Paths.get(userDir, "..", relativePath).toFile()
        }

        return file
    }
}