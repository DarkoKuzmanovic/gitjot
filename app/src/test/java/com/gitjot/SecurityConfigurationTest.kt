package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    @Test
    fun `test allowBackup is false in AndroidManifest`() {
        val manifestFile = getProjectFile("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val doc = builder.parse(manifestFile)

        val appNodes = doc.getElementsByTagName("application")
        assertTrue("Should have application tag", appNodes.length > 0)

        val appNode = appNodes.item(0)
        val allowBackup = appNode.attributes.getNamedItem("android:allowBackup")?.nodeValue

        assertTrue("android:allowBackup should be false", allowBackup == "false")
    }

    @Test
    fun `test secure_auth_prefs is excluded in backup rules`() {
        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String
        val targetPrefFile = "$prefsName.xml"

        val backupRulesFile = getProjectFile("src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = getProjectFile("src/main/res/xml/data_extraction_rules.xml")

        val backupContent = backupRulesFile.readText()
        val dataExtractionContent = dataExtractionRulesFile.readText()

        assertTrue("backup_rules.xml must exclude $targetPrefFile", backupContent.contains(targetPrefFile))
        assertTrue("data_extraction_rules.xml must exclude $targetPrefFile", dataExtractionContent.contains(targetPrefFile))

        assertFalse("legacy auth_prefs.xml must be removed", backupContent.contains("\"auth_prefs.xml\""))
        assertFalse("legacy auth_prefs.xml must be removed", dataExtractionContent.contains("\"auth_prefs.xml\""))
    }

    private fun getProjectFile(relativePath: String): File {
        val dir = System.getProperty("user.dir") ?: ""
        var file = File(dir, relativePath)
        if (!file.exists()) {
            file = File(dir, "app/$relativePath")
        }
        return file
    }
}
