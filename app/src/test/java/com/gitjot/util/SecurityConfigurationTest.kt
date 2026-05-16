package com.gitjot.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    @Test
    fun verifyAndroidManifestAllowBackupIsFalse() {
        // Read from app module path or project root path
        var manifestFile = File("src/main/AndroidManifest.xml")
        if (!manifestFile.exists()) {
            manifestFile = File("app/src/main/AndroidManifest.xml")
        }
        if (!manifestFile.exists()) {
            val userDir = System.getProperty("user.dir") ?: ""
            manifestFile = File(userDir, "src/main/AndroidManifest.xml")
        }

        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val document = builder.parse(manifestFile)
        val applicationNodes = document.getElementsByTagName("application")

        assertTrue("Manifest should have an application tag", applicationNodes.length > 0)

        val applicationNode = applicationNodes.item(0)
        val allowBackupAttribute = applicationNode.attributes.getNamedItem("android:allowBackup")

        assertTrue("Manifest application tag must explicitly specify android:allowBackup", allowBackupAttribute != null)
        assertFalse("android:allowBackup MUST be false to prevent token extraction via ADB", allowBackupAttribute.nodeValue.toBoolean())
    }

    @Test
    fun verifyBackupRulesExcludeSecureAuthPrefs() {
        val targetFileName = getTargetPrefsFileName()
        val expectedExcludePath = "$targetFileName.xml"

        // Verify backup_rules.xml
        var backupRulesFile = File("src/main/res/xml/backup_rules.xml")
        if (!backupRulesFile.exists()) {
            backupRulesFile = File("app/src/main/res/xml/backup_rules.xml")
        }
        if (!backupRulesFile.exists()) {
            val userDir = System.getProperty("user.dir") ?: ""
            backupRulesFile = File(userDir, "src/main/res/xml/backup_rules.xml")
        }

        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())
        val backupRulesContent = backupRulesFile.readText()
        assertTrue("backup_rules.xml must exclude $expectedExcludePath", backupRulesContent.contains("path=\"$expectedExcludePath\""))
        assertFalse("backup_rules.xml must not contain legacy auth_prefs.xml", backupRulesContent.contains("\"auth_prefs.xml\""))

        // Verify data_extraction_rules.xml
        var dataExtractionRulesFile = File("src/main/res/xml/data_extraction_rules.xml")
        if (!dataExtractionRulesFile.exists()) {
            dataExtractionRulesFile = File("app/src/main/res/xml/data_extraction_rules.xml")
        }
        if (!dataExtractionRulesFile.exists()) {
            val userDir = System.getProperty("user.dir") ?: ""
            dataExtractionRulesFile = File(userDir, "src/main/res/xml/data_extraction_rules.xml")
        }

        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertTrue("data_extraction_rules.xml must exclude $expectedExcludePath", dataExtractionRulesContent.contains("path=\"$expectedExcludePath\""))
        assertFalse("data_extraction_rules.xml must not contain legacy auth_prefs.xml", dataExtractionRulesContent.contains("\"auth_prefs.xml\""))
    }

    private fun getTargetPrefsFileName(): String {
        return try {
            val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
            field.isAccessible = true
            field.get(null) as String
        } catch (e: Exception) {
            "secure_auth_prefs"
        }
    }
}
