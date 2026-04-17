package com.gitjot.util

import org.junit.Test
import java.io.File

class SecurityConfigurationTest {
    @Test
    fun testBackupExcludes() {
        val prefsName = TokenManager.PREFS_NAME + ".xml"
        val userDir = System.getProperty("user.dir") ?: ""
        val basePath = if (File(userDir, "app").exists()) {
            File(userDir, "app/src/main/res/xml")
        } else {
            File(userDir, "src/main/res/xml")
        }

        val backupRules = File(basePath, "backup_rules.xml").readText()
        val dataExtractionRules = File(basePath, "data_extraction_rules.xml").readText()

        assert(backupRules.contains(prefsName)) { "backup_rules.xml missing $prefsName" }
        assert(!backupRules.contains("\"auth_prefs.xml\"")) { "backup_rules.xml still contains legacy auth_prefs.xml" }

        assert(dataExtractionRules.contains(prefsName)) { "data_extraction_rules.xml missing $prefsName" }
        assert(!dataExtractionRules.contains("\"auth_prefs.xml\"")) { "data_extraction_rules.xml still contains legacy auth_prefs.xml" }
    }
}
