package com.gitjot.util

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Paths

class SecurityConfigurationTest {

    @Test
    fun testSecureAuthPrefsExcludedFromBackup() {
        val projectDir = System.getProperty("user.dir") ?: ""
        val appDir = if (File(projectDir).name == "app") projectDir else Paths.get(projectDir, "app").toString()

        val backupRulesFile = File(Paths.get(appDir, "src", "main", "res", "xml", "backup_rules.xml").toString())
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()
        assertTrue("secure_auth_prefs.xml should be excluded in backup_rules.xml", backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"secure_auth_prefs.xml\" />"))

        val dataExtractionRulesFile = File(Paths.get(appDir, "src", "main", "res", "xml", "data_extraction_rules.xml").toString())
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())

        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertTrue("secure_auth_prefs.xml should be excluded in data_extraction_rules.xml", dataExtractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"secure_auth_prefs.xml\" />"))
    }
}
