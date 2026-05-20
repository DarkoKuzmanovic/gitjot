package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

    @Test
    fun testAllowBackupIsFalse() {
        val manifestFile = File(getProjectDir(), "src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml not found", manifestFile.exists())

        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val doc = builder.parse(manifestFile)

        val applicationNode = doc.getElementsByTagName("application").item(0)
        val allowBackupAttr = applicationNode.attributes.getNamedItem("android:allowBackup")

        assertTrue("android:allowBackup attribute must exist", allowBackupAttr != null)
        assertFalse("android:allowBackup must be false for security", allowBackupAttr.nodeValue == "true")
    }

    @Test
    fun testPrefsNameReflection() {
        val prefsName = getPrefsName()
        assertTrue("TokenManager PREFS_NAME should be secure_auth_prefs", prefsName == "secure_auth_prefs")
    }

    @Test
    fun testBackupRulesExcludeCorrectFile() {
        val backupRulesFile = File(getProjectDir(), "src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml not found", backupRulesFile.exists())

        val content = backupRulesFile.readText()
        assertTrue("backup_rules.xml must exclude secure_auth_prefs.xml", content.contains("\"secure_auth_prefs.xml\""))
        assertFalse("backup_rules.xml must not exclude auth_prefs.xml", content.contains("\"auth_prefs.xml\""))
    }

    @Test
    fun testDataExtractionRulesExcludeCorrectFile() {
        val dataExtractionRulesFile = File(getProjectDir(), "src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml not found", dataExtractionRulesFile.exists())

        val content = dataExtractionRulesFile.readText()
        assertTrue("data_extraction_rules.xml must exclude secure_auth_prefs.xml", content.contains("\"secure_auth_prefs.xml\""))
        assertFalse("data_extraction_rules.xml must not exclude auth_prefs.xml", content.contains("\"auth_prefs.xml\""))
    }

    private fun getPrefsName(): String {
        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        return field.get(null) as String
    }
}
