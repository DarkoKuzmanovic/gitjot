package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    @Test
    fun `secure_auth_prefs is excluded from backup rules`() {
        val backupRulesFile = getResourceFile("app/src/main/res/xml/backup_rules.xml")
        val excludedFiles = parseExcludedFiles(backupRulesFile)

        val securePrefsName = TokenManager.PREFS_NAME + ".xml"
        assertThat(excludedFiles).contains(securePrefsName)
    }

    @Test
    fun `secure_auth_prefs is excluded from data extraction rules`() {
        val extractionRulesFile = getResourceFile("app/src/main/res/xml/data_extraction_rules.xml")
        val excludedFiles = parseExcludedFiles(extractionRulesFile)

        val securePrefsName = TokenManager.PREFS_NAME + ".xml"
        assertThat(excludedFiles).contains(securePrefsName)
    }

    private fun getResourceFile(relativePath: String): File {
        // Handle running from IDE (user.dir = project root) or CI/terminal (user.dir might vary)
        // We check current dir + relative path
        val userDir = System.getProperty("user.dir") ?: "."
        val file = File(userDir, relativePath)

        if (!file.exists()) {
             // Fallback: if running from inside app module
             val fromApp = File(userDir, "../$relativePath")
             if (fromApp.exists()) return fromApp

             // Fallback: Just assume relative to project root
             return File(relativePath)
        }
        return file
    }

    private fun parseExcludedFiles(file: File): List<String> {
        val excludedFiles = mutableListOf<String>()
        val docBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val doc = docBuilder.parse(file)

        val nodes = doc.getElementsByTagName("exclude")
        for (i in 0 until nodes.length) {
            val node = nodes.item(i)
            val attributes = node.attributes
            val path = attributes.getNamedItem("path")?.nodeValue
            if (path != null) {
                excludedFiles.add(path)
            }
        }
        return excludedFiles
    }
}
