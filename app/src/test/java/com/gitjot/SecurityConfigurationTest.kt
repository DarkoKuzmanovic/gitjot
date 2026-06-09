package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    @Test
    fun `manifest should disable allowBackup to prevent token extraction`() {
        val manifestFile = getProjectFile("app/src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml not found at ${manifestFile.absolutePath}", manifestFile.exists())

        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val document = builder.parse(manifestFile)

        val applicationNodes = document.getElementsByTagName("application")
        assertTrue("No application tag found in manifest", applicationNodes.length > 0)

        val applicationNode = applicationNodes.item(0)
        val allowBackupAttr = applicationNode.attributes.getNamedItem("android:allowBackup")

        // Assert allowBackup is explicitly set and is false
        assertTrue("android:allowBackup must be explicitly defined", allowBackupAttr != null)
        assertEquals("android:allowBackup must be false for security", "false", allowBackupAttr.nodeValue)
    }

    @Test
    fun `backup rules should exclude TokenManager PREFS_NAME`() {
        val backupRulesFile = getProjectFile("app/src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml not found at ${backupRulesFile.absolutePath}", backupRulesFile.exists())

        val content = backupRulesFile.readText()
        val prefsName = getPrefsNameFromTokenManager()
        val expectedExclusion = "$prefsName.xml"

        assertTrue("backup_rules.xml must exclude $expectedExclusion", content.contains(expectedExclusion))
        assertFalse("backup_rules.xml should not contain legacy auth_prefs.xml", content.contains("\"auth_prefs.xml\""))
    }

    @Test
    fun `data extraction rules should exclude TokenManager PREFS_NAME`() {
        val dataExtractionRulesFile = getProjectFile("app/src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml not found at ${dataExtractionRulesFile.absolutePath}", dataExtractionRulesFile.exists())

        val content = dataExtractionRulesFile.readText()
        val prefsName = getPrefsNameFromTokenManager()
        val expectedExclusion = "$prefsName.xml"

        assertTrue("data_extraction_rules.xml must exclude $expectedExclusion", content.contains(expectedExclusion))
        assertFalse("data_extraction_rules.xml should not contain legacy auth_prefs.xml", content.contains("\"auth_prefs.xml\""))
    }

    private fun getProjectFile(relativePath: String): File {
        // Handle path differences between IDE and command-line execution
        val directFile = File(relativePath)
        if (directFile.exists()) return directFile

        // When running from app module rather than project root
        val modulePath = relativePath.removePrefix("app/")
        val moduleFile = File(modulePath)
        if (moduleFile.exists()) return moduleFile

        // Fallback
        return File(System.getProperty("user.dir"), relativePath)
    }

    private fun getPrefsNameFromTokenManager(): String {
        // Use reflection to access the private const val PREFS_NAME
        // Note: Kotlin const vals are compiled as static fields on the declaring class
        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        return field.get(null) as String
    }
}
