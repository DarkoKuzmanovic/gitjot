package com.gitjot.util

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

class SecurityConfigurationTest {

    @Test
    fun `TokenManager preferences file is excluded from backups`() {
        val prefsName = TokenManager.PREFS_NAME
        val prefsFileName = "$prefsName.xml"

        // Check backup_rules.xml
        val backupRulesFile = File("src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())

        verifyFileIsExcluded(backupRulesFile, prefsFileName)

        // Check data_extraction_rules.xml
        val dataExtractionRulesFile = File("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())

        verifyFileIsExcluded(dataExtractionRulesFile, prefsFileName)
    }

    private fun verifyFileIsExcluded(xmlFile: File, fileName: String) {
        val docBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val doc = docBuilder.parse(xmlFile)
        doc.documentElement.normalize()

        val excludeNodes = doc.getElementsByTagName("exclude")
        var isExcluded = false

        for (i in 0 until excludeNodes.length) {
            val node = excludeNodes.item(i)
            if (node.nodeType == org.w3c.dom.Node.ELEMENT_NODE) {
                val element = node as Element
                val path = element.getAttribute("path")
                val domain = element.getAttribute("domain")

                if (domain == "sharedpref" && path == fileName) {
                    isExcluded = true
                    break
                }
            }
        }

        assertTrue(
            "File '$fileName' must be excluded in ${xmlFile.name} to prevent backup of encrypted data without keys.",
            isExcluded
        )
    }
}
