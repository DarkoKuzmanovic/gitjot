package com.gitjot.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class BackupRulesSecurityTest {

    @Test
    fun testDataExtractionRules_excludesSecureAuthPrefs() {
        val file = getProjectFile("src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml does not exist", file.exists())

        val content = file.readText()
        assertTrue(
            "data_extraction_rules.xml should exclude secure_auth_prefs.xml",
            content.contains("path=\"secure_auth_prefs.xml\"")
        )
        assertTrue(
            "data_extraction_rules.xml should still contain old auth_prefs.xml for legacy backups",
            content.contains("path=\"auth_prefs.xml\"")
        )
        assertTrue(
            "data_extraction_rules.xml should have device-transfer block to prevent D2D migration crashes",
            content.contains("<device-transfer>")
        )
    }

    @Test
    fun testBackupRules_excludesSecureAuthPrefs() {
        val file = getProjectFile("src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml does not exist", file.exists())

        val content = file.readText()
        assertTrue(
            "backup_rules.xml should exclude secure_auth_prefs.xml",
            content.contains("path=\"secure_auth_prefs.xml\"")
        )
        assertTrue(
            "backup_rules.xml should still contain old auth_prefs.xml for legacy backups",
            content.contains("path=\"auth_prefs.xml\"")
        )
    }

    private fun getProjectFile(relativePath: String): File {
        // Handle path differences depending on execution environment (IDE vs CI)
        val fileInApp = File("app/$relativePath")
        if (fileInApp.exists()) {
            return fileInApp
        }
        val fileInRoot = File(relativePath)
        if (fileInRoot.exists()) {
            return fileInRoot
        }
        val userDir = System.getProperty("user.dir") ?: ""
        return Paths.get(userDir, relativePath).toFile()
    }
}
