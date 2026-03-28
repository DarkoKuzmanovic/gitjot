package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    @Test
    fun `TokenManager PREFS_NAME must be explicitly excluded in Android backup rules`() {
        // Enforce that TokenManager.PREFS_NAME is internal so we can access it here.
        val expectedExcludedFilename = "${TokenManager.PREFS_NAME}.xml"

        // Handle working directory discrepancies (CI vs local execution).
        val baseDir = System.getProperty("user.dir") ?: ""
        val appDir = if (baseDir.endsWith("app")) baseDir else "$baseDir/app"

        val backupRulesFile = File("$appDir/src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File("$appDir/src/main/res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()

        // Verify backup_rules.xml
        val backupDoc = builder.parse(backupRulesFile)
        val backupExcludes = backupDoc.getElementsByTagName("exclude")
        var backupContainsSecurePrefs = false
        for (i in 0 until backupExcludes.length) {
            val element = backupExcludes.item(i)
            val domain = element.attributes.getNamedItem("domain")?.nodeValue
            val path = element.attributes.getNamedItem("path")?.nodeValue
            if (domain == "sharedpref" && path == expectedExcludedFilename) {
                backupContainsSecurePrefs = true
                break
            }
        }
        assertThat(backupContainsSecurePrefs).isTrue()

        // Verify data_extraction_rules.xml
        val extractionDoc = builder.parse(dataExtractionRulesFile)
        val extractionExcludes = extractionDoc.getElementsByTagName("exclude")
        var extractionContainsSecurePrefs = false
        for (i in 0 until extractionExcludes.length) {
            val element = extractionExcludes.item(i)
            val domain = element.attributes.getNamedItem("domain")?.nodeValue
            val path = element.attributes.getNamedItem("path")?.nodeValue
            if (domain == "sharedpref" && path == expectedExcludedFilename) {
                extractionContainsSecurePrefs = true
                break
            }
        }
        assertThat(extractionContainsSecurePrefs).isTrue()
    }
}
