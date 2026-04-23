package com.gitjot.security

import com.gitjot.util.TokenManager
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getFile(relativePath: String): File {
        val root = System.getProperty("user.dir") ?: ""
        // Handle path resolution whether running from project root or module root
        val file = File(root, relativePath)
        return if (file.exists()) file else File(root, "app/$relativePath")
    }

    @Test
    fun `manifest disables application backup`() {
        val manifestFile = getFile("src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue(
            "android:allowBackup must be false to prevent unauthorized data extraction",
            manifestContent.contains("android:allowBackup=\"false\"")
        )
    }

    @Test
    fun `backup rules explicitly exclude secure auth preferences`() {
        val backupRulesFile = getFile("src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()
        val expectedPrefName = "${TokenManager.PREFS_NAME}.xml"

        assertTrue(
            "Backup rules must exclude $expectedPrefName",
            backupRulesContent.contains(expectedPrefName)
        )
        assertFalse(
            "Backup rules must not contain legacy auth_prefs.xml",
            backupRulesContent.contains("\"auth_prefs.xml\"")
        )
    }

    @Test
    fun `data extraction rules explicitly exclude secure auth preferences`() {
        val extractionRulesFile = getFile("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exist", extractionRulesFile.exists())

        val extractionRulesContent = extractionRulesFile.readText()
        val expectedPrefName = "${TokenManager.PREFS_NAME}.xml"

        assertTrue(
            "Data extraction rules must exclude $expectedPrefName",
            extractionRulesContent.contains(expectedPrefName)
        )
        assertFalse(
            "Data extraction rules must not contain legacy auth_prefs.xml",
            extractionRulesContent.contains("\"auth_prefs.xml\"")
        )
    }
}
