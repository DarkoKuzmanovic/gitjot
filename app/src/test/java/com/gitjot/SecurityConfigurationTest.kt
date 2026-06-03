package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    @Test
    fun verifyAndroidAllowBackupIsFalse() {
        val manifestFile = getFileFromRelativePath("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val doc = builder.parse(manifestFile)

        val applicationNodes = doc.getElementsByTagName("application")
        assertTrue("Manifest must have an application tag", applicationNodes.length > 0)

        val applicationNode = applicationNodes.item(0)
        val allowBackupAttr = applicationNode.attributes.getNamedItem("android:allowBackup")

        assertTrue("android:allowBackup attribute must exist", allowBackupAttr != null)
        assertFalse("android:allowBackup must be explicitly false for security", allowBackupAttr.nodeValue.toBoolean())
    }

    @Test
    fun verifyTokenManagerPrefsNameIsExcludedInBackupRules() {
        // Use Java reflection to access the private PREFS_NAME from TokenManager
        val companionField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        companionField.isAccessible = true
        val prefsName = companionField.get(null) as String
        val expectedFileName = "$prefsName.xml"

        val backupRulesFile = getFileFromRelativePath("src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())

        val content = backupRulesFile.readText()
        assertTrue("backup_rules.xml must exclude $expectedFileName", content.contains(expectedFileName))
        assertFalse("backup_rules.xml must not contain the legacy string \"auth_prefs.xml\"", content.contains("\"auth_prefs.xml\""))
    }

    @Test
    fun verifyTokenManagerPrefsNameIsExcludedInDataExtractionRules() {
        // Use Java reflection to access the private PREFS_NAME from TokenManager
        val companionField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        companionField.isAccessible = true
        val prefsName = companionField.get(null) as String
        val expectedFileName = "$prefsName.xml"

        val dataExtractionRulesFile = getFileFromRelativePath("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())

        val content = dataExtractionRulesFile.readText()
        assertTrue("data_extraction_rules.xml must exclude $expectedFileName", content.contains(expectedFileName))
        assertFalse("data_extraction_rules.xml must not contain the legacy string \"auth_prefs.xml\"", content.contains("\"auth_prefs.xml\""))
    }

    private fun getFileFromRelativePath(relativePath: String): File {
        val directPath = File(relativePath)
        if (directPath.exists()) return directPath

        val appPath = File("app/$relativePath")
        if (appPath.exists()) return appPath

        val userDir = System.getProperty("user.dir") ?: ""
        return File(userDir, relativePath)
    }
}
