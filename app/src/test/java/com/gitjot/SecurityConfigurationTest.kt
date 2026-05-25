package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    private fun getProjectDir(): File {
        var dir = File(System.getProperty("user.dir") ?: "")
        if (dir.name == "app") {
            dir = dir.parentFile
        }
        return dir
    }

    @Test
    fun testAllowBackupIsFalse() {
        val manifestFile = File(getProjectDir(), "app/src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val document = builder.parse(manifestFile)

        val appElements = document.getElementsByTagName("application")
        assertTrue("Should have application tag", appElements.length > 0)

        val appElement = appElements.item(0) as org.w3c.dom.Element
        val allowBackup = appElement.getAttribute("android:allowBackup")

        assertFalse("android:allowBackup MUST be explicitly false to prevent token extraction", allowBackup == "true")
        assertTrue("android:allowBackup MUST be explicitly false to prevent token extraction", allowBackup == "false")
    }

    @Test
    fun testTokenManagerPrefsAreExcludedFromBackup() {
        // Get PREFS_NAME using reflection
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        // The value from TokenManager.PREFS_NAME is just "secure_auth_prefs"
        // But the actual file created by EncryptedSharedPreferences appends ".xml"
        val prefsName = prefsNameField.get(null) as String
        val targetFileName = "$prefsName.xml"

        val backupRulesFile = File(getProjectDir(), "app/src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File(getProjectDir(), "app/src/main/res/xml/data_extraction_rules.xml")

        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        assertTrue(
            "backup_rules.xml MUST exclude $targetFileName to prevent SecurityException on restore",
            backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$targetFileName\" />") ||
            backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$targetFileName\"/>")
        )

        assertTrue(
            "data_extraction_rules.xml MUST exclude $targetFileName to prevent SecurityException on restore",
            dataExtractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$targetFileName\" />") ||
            dataExtractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$targetFileName\"/>")
        )

        // Ensure the old legacy one is removed (to ensure clean code and avoid confusion)
        assertFalse("backup_rules.xml should NOT contain the old \"auth_prefs.xml\"", backupRulesContent.contains("\"auth_prefs.xml\""))
        assertFalse("data_extraction_rules.xml should NOT contain the old \"auth_prefs.xml\"", dataExtractionRulesContent.contains("\"auth_prefs.xml\""))
    }
}
