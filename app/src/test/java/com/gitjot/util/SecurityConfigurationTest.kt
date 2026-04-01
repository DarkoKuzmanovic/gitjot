package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    @Test
    fun `backup rules explicitly exclude EncryptedSharedPreferences`() {
        val rootDir = System.getProperty("user.dir") ?: ""

        // Handle path differences between local and CI execution
        val appDir = if (rootDir.endsWith("app")) {
            File(rootDir)
        } else {
            File(rootDir, "app")
        }

        val backupRulesFile = File(appDir, "src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File(appDir, "src/main/res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()

        // Check backup_rules.xml
        val backupDoc = builder.parse(backupRulesFile)
        val backupExcludeNodes = backupDoc.getElementsByTagName("exclude")
        var isExcludedInBackup = false
        for (i in 0 until backupExcludeNodes.length) {
            val node = backupExcludeNodes.item(i)
            val domain = node.attributes.getNamedItem("domain")?.nodeValue
            val path = node.attributes.getNamedItem("path")?.nodeValue
            if (domain == "sharedpref" && path == "${TokenManager.PREFS_NAME}.xml") {
                isExcludedInBackup = true
                break
            }
        }
        assertThat(isExcludedInBackup).isTrue()

        // Check data_extraction_rules.xml
        val dataExtractionDoc = builder.parse(dataExtractionRulesFile)
        val dataExtractionExcludeNodes = dataExtractionDoc.getElementsByTagName("exclude")
        var isExcludedInDataExtraction = false
        for (i in 0 until dataExtractionExcludeNodes.length) {
            val node = dataExtractionExcludeNodes.item(i)
            val domain = node.attributes.getNamedItem("domain")?.nodeValue
            val path = node.attributes.getNamedItem("path")?.nodeValue
            if (domain == "sharedpref" && path == "${TokenManager.PREFS_NAME}.xml") {
                isExcludedInDataExtraction = true
                break
            }
        }
        assertThat(isExcludedInDataExtraction).isTrue()
    }
}