package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import org.w3c.dom.Document
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    private fun getProjectDir(): File {
        val userDir = System.getProperty("user.dir") ?: ""
        val dir = File(userDir)
        return if (File(dir, "app").exists()) {
            dir
        } else if (dir.name == "app") {
            dir.parentFile ?: dir
        } else {
            dir
        }
    }

    private fun getAppSrcDir(): File {
        val projDir = getProjectDir()
        return if (File(projDir, "app/src/main").exists()) {
            File(projDir, "app/src/main")
        } else if (File(projDir, "src/main").exists()) {
            File(projDir, "src/main")
        } else {
            throw IllegalStateException("Could not find app/src/main")
        }
    }

    private fun parseXml(file: File): Document {
        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        return builder.parse(file)
    }

    @Test
    fun testAllowBackupIsFalse() {
        val manifestFile = File(getAppSrcDir(), "AndroidManifest.xml")
        assertThat(manifestFile.exists()).isTrue()

        val doc = parseXml(manifestFile)
        val applications = doc.getElementsByTagName("application")
        assertThat(applications.length).isGreaterThan(0)

        val appNode = applications.item(0)
        val allowBackup = appNode.attributes.getNamedItem("android:allowBackup")?.nodeValue

        // Assert that allowBackup is explicitly set to false to prevent ADB extraction
        assertThat(allowBackup).isEqualTo("false")
    }

    @Test
    fun testSecureAuthPrefsExcludedFromBackupRules() {
        val rulesFile = File(getAppSrcDir(), "res/xml/backup_rules.xml")
        assertThat(rulesFile.exists()).isTrue()

        val content = rulesFile.readText()

        // Assert absence of legacy strings explicitly using exact quotes to avoid substring match
        assertThat(content).doesNotContain("\"auth_prefs.xml\"")

        // Get expected preference name using reflection
        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String
        val expectedFileName = "$prefsName.xml"

        // Check if the expected exclude path is present
        assertThat(content).contains("path=\"$expectedFileName\"")
    }

    @Test
    fun testSecureAuthPrefsExcludedFromDataExtractionRules() {
        val rulesFile = File(getAppSrcDir(), "res/xml/data_extraction_rules.xml")
        assertThat(rulesFile.exists()).isTrue()

        val content = rulesFile.readText()

        // Assert absence of legacy strings explicitly using exact quotes to avoid substring match
        assertThat(content).doesNotContain("\"auth_prefs.xml\"")

        // Get expected preference name using reflection
        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String
        val expectedFileName = "$prefsName.xml"

        // Check if the expected exclude path is present
        assertThat(content).contains("path=\"$expectedFileName\"")
    }
}
