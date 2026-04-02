package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    @Test
    fun `encrypted shared preferences are excluded from backups`() {
        val prefsFileName = TokenManager.PREFS_NAME + ".xml"

        // Define path relative to the app module directory, falling back if not found
        val userDir = System.getProperty("user.dir") ?: ""
        val appDir = if (userDir.endsWith("app")) File(userDir) else File(userDir, "app")
        val mainSrcDir = File(appDir, "src/main")

        val backupRulesFile = File(mainSrcDir, "res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File(mainSrcDir, "res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        // Verify backup_rules.xml
        val backupRulesDoc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(backupRulesFile)
        val backupExcludes = backupRulesDoc.getElementsByTagName("exclude")
        var foundInBackupRules = false
        for (i in 0 until backupExcludes.length) {
            val element = backupExcludes.item(i)
            val domain = element.attributes.getNamedItem("domain")?.nodeValue
            val path = element.attributes.getNamedItem("path")?.nodeValue
            if (domain == "sharedpref" && path == prefsFileName) {
                foundInBackupRules = true
                break
            }
        }
        assertWithMessage("TokenManager.PREFS_NAME ($prefsFileName) must be excluded in backup_rules.xml to prevent crashes on restore due to missing Keystore keys.")
            .that(foundInBackupRules)
            .isTrue()

        // Verify data_extraction_rules.xml
        val dataExtractionDoc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(dataExtractionRulesFile)
        val dataExtractionExcludes = dataExtractionDoc.getElementsByTagName("exclude")
        var foundInDataExtraction = false
        for (i in 0 until dataExtractionExcludes.length) {
            val element = dataExtractionExcludes.item(i)
            val domain = element.attributes.getNamedItem("domain")?.nodeValue
            val path = element.attributes.getNamedItem("path")?.nodeValue
            if (domain == "sharedpref" && path == prefsFileName) {
                foundInDataExtraction = true
                break
            }
        }
        assertWithMessage("TokenManager.PREFS_NAME ($prefsFileName) must be excluded in data_extraction_rules.xml to prevent crashes on restore due to missing Keystore keys.")
            .that(foundInDataExtraction)
            .isTrue()
    }
}
