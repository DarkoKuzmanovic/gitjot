package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class SecurityConfigurationTest {

    @Test
    fun `encrypted preferences must be excluded from android backup`() {
        // Read backup_rules.xml
        val backupRulesContent = readResXmlFile("backup_rules.xml")

        // Assert that the encrypted preferences file is explicitly excluded
        // EncryptedSharedPreferences appends .xml to the preference name
        val expectedFileName = "${TokenManager.PREFS_NAME}.xml"
        assertThat(backupRulesContent).contains(expectedFileName)

        // Verify legacy 'auth_prefs.xml' is removed
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }

    @Test
    fun `encrypted preferences must be excluded from data extraction rules`() {
        // Read data_extraction_rules.xml
        val dataExtractionRulesContent = readResXmlFile("data_extraction_rules.xml")

        // Assert that the encrypted preferences file is explicitly excluded
        // EncryptedSharedPreferences appends .xml to the preference name
        val expectedFileName = "${TokenManager.PREFS_NAME}.xml"
        assertThat(dataExtractionRulesContent).contains(expectedFileName)

        // Verify legacy 'auth_prefs.xml' is removed
        assertThat(dataExtractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }

    private fun readResXmlFile(fileName: String): String {
        // Handle CI vs local working directory discrepancies
        val currentDir = System.getProperty("user.dir") ?: ""

        val pathsToTry = listOf(
            Paths.get(currentDir, "app", "src", "main", "res", "xml", fileName).toFile(),
            Paths.get(currentDir, "src", "main", "res", "xml", fileName).toFile()
        )

        val file = pathsToTry.firstOrNull { it.exists() }
            ?: throw IllegalStateException("Could not find $fileName in any expected path")

        return file.readText()
    }
}
