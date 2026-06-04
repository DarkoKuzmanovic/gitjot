package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    @Test
    fun `manifest should not allow backup`() {
        // Read the manifest file
        val manifestFile = getProjectFile("app/src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml not found", manifestFile.exists())

        // Parse XML
        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val doc: Document = builder.parse(manifestFile)
        doc.documentElement.normalize()

        val applicationNodes = doc.getElementsByTagName("application")
        assertTrue("No application tag found", applicationNodes.length > 0)

        val appNode = applicationNodes.item(0)
        val allowBackupAttr = appNode.attributes.getNamedItem("android:allowBackup")

        // Either the attribute must be missing (which defaults to false on some API levels, though best practice is explicitly false)
        // or it must explicitly be "false". To be safe against security vulnerabilities, we enforce it to be explicitly false.
        val allowBackupStr = allowBackupAttr?.nodeValue ?: "missing"

        assertEquals(
            "Security vulnerability: android:allowBackup must be explicitly false to prevent extracting sensitive tokens.",
            "false",
            allowBackupStr
        )
    }

    @Test
    fun `backup rules should exclude TokenManager PREFS_NAME`() {
        val rulesFile = getProjectFile("app/src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml not found", rulesFile.exists())

        val xmlContent = rulesFile.readText()
        val prefsName = getPrefsName()

        assertTrue(
            "Security vulnerability: backup_rules.xml must exclude $prefsName.xml to prevent SecurityException on restore.",
            xmlContent.contains("\"$prefsName.xml\"")
        )
        assertFalse(
            "Legacy auth_prefs.xml shouldn't be matched unless it's secure_auth_prefs.xml",
            xmlContent.contains("\"auth_prefs.xml\"")
        )
    }

    @Test
    fun `data extraction rules should exclude TokenManager PREFS_NAME`() {
        val rulesFile = getProjectFile("app/src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml not found", rulesFile.exists())

        val xmlContent = rulesFile.readText()
        val prefsName = getPrefsName()

        assertTrue(
            "Security vulnerability: data_extraction_rules.xml must exclude $prefsName.xml.",
            xmlContent.contains("\"$prefsName.xml\"")
        )
        assertFalse(
            "Legacy auth_prefs.xml shouldn't be matched unless it's secure_auth_prefs.xml",
            xmlContent.contains("\"auth_prefs.xml\"")
        )
    }

    private fun getPrefsName(): String {
        // PREFS_NAME is a private const val in TokenManager's companion object.
        // It compiles down to a private static final field in the outer class (TokenManager).
        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        return field.get(null) as String
    }

    private fun getProjectFile(relativePath: String): File {
        // Handle path resolution whether running in app directory or project root
        var file = File(relativePath)
        if (!file.exists()) {
            // Remove 'app/' prefix if running from within app directory
            val alternativePath = relativePath.removePrefix("app/")
            file = File(alternativePath)
        }
        if (!file.exists()) {
            val projectDir = System.getProperty("user.dir") ?: ""
            file = File(projectDir, relativePath)
            if (!file.exists()) {
                file = File(projectDir, relativePath.removePrefix("app/"))
            }
        }
        return file
    }
}
