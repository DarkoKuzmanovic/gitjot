package com.gitjot.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    @Test
    fun testAllowBackupIsFalse() {
        val manifestFile = getProjectFile("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val doc = builder.parse(manifestFile)

        val applicationNode = doc.getElementsByTagName("application").item(0)
        val allowBackupAttr = applicationNode.attributes.getNamedItem("android:allowBackup")

        assertTrue("android:allowBackup attribute should be present", allowBackupAttr != null)
        assertFalse("android:allowBackup should be false to prevent token extraction", allowBackupAttr.nodeValue.toBoolean())
    }

    @Test
    fun testBackupRulesExcludesEncryptedPrefs() {
        val prefsName = getEncryptedPrefsName()
        val expectedFileName = "$prefsName.xml"

        val backupRulesFile = getProjectFile("src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())

        val content = backupRulesFile.readText()
        assertTrue("backup_rules.xml must exclude the encrypted shared preferences file ($expectedFileName)", content.contains("\"$expectedFileName\""))
        assertFalse("backup_rules.xml must not exclude the old unencrypted preferences file", content.contains("\"auth_prefs.xml\""))
    }

    @Test
    fun testDataExtractionRulesExcludesEncryptedPrefs() {
        val prefsName = getEncryptedPrefsName()
        val expectedFileName = "$prefsName.xml"

        val dataExtractionRulesFile = getProjectFile("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())

        val content = dataExtractionRulesFile.readText()
        assertTrue("data_extraction_rules.xml must exclude the encrypted shared preferences file ($expectedFileName)", content.contains("\"$expectedFileName\""))
        assertFalse("data_extraction_rules.xml must not exclude the old unencrypted preferences file", content.contains("\"auth_prefs.xml\""))
    }

    private fun getProjectFile(relativePath: String): File {
        // Handle differences in working directory (running from root project vs app module)
        var file = File(relativePath)
        if (!file.exists()) {
            file = File("app/$relativePath")
        }
        if (!file.exists()) {
            val userDir = System.getProperty("user.dir") ?: ""
            file = File(userDir, relativePath)
        }
        return file
    }

    private fun getEncryptedPrefsName(): String {
        // Access private const val PREFS_NAME from TokenManager via reflection
        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        return field.get(null) as String
    }
}
