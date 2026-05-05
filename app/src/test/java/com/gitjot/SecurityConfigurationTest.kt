package com.gitjot

import com.gitjot.util.TokenManager
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    private fun getProjectDir(): String {
        val userDir = System.getProperty("user.dir") ?: ""
        return if (userDir.endsWith("app")) {
            userDir
        } else {
            "$userDir/app"
        }
    }

    private fun getFileContent(relativePath: String): String {
        val file = File(getProjectDir(), relativePath)
        require(file.exists()) { "File not found: ${file.absolutePath}" }
        return file.readText()
    }

    @Test
    fun verifyAndroidAllowBackupIsFalse() {
        val manifestContent = getFileContent("src/main/AndroidManifest.xml")

        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val document = builder.parse(File(getProjectDir(), "src/main/AndroidManifest.xml"))

        val applicationNodes = document.getElementsByTagName("application")
        assertThat(applicationNodes.length).isGreaterThan(0)

        val applicationNode = applicationNodes.item(0)
        val allowBackupAttr = applicationNode.attributes.getNamedItem("android:allowBackup")

        assertThat(allowBackupAttr).isNotNull()
        assertThat(allowBackupAttr.nodeValue).isEqualTo("false")
    }

    @Test
    fun verifySecureAuthPrefsExcludedFromBackup() {
        // Use Java reflection to get the private PREFS_NAME
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val targetPath = "$prefsName.xml"

        // Verify backup_rules.xml
        val backupRulesContent = getFileContent("src/main/res/xml/backup_rules.xml")
        assertThat(backupRulesContent).contains(targetPath)
        assertThat(backupRulesContent).doesNotContain("\"auth_prefs.xml\"")

        // Verify data_extraction_rules.xml
        val extractionRulesContent = getFileContent("src/main/res/xml/data_extraction_rules.xml")
        assertThat(extractionRulesContent).contains(targetPath)
        assertThat(extractionRulesContent).doesNotContain("\"auth_prefs.xml\"")
    }
}
