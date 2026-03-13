package com.gitjot.util

import org.junit.Test
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun verifySecurePrefsExcludedFromBackup() {
        val prefsName = TokenManager.PREFS_NAME
        val expectedExclusion = "$prefsName.xml"

        // Locate the XML files.
        // Depending on how the test is run, user.dir might be the project root or the module root.
        val userDir = System.getProperty("user.dir") ?: "."
        val rootDir = File(userDir)

        // Try paths relative to project root
        var backupRulesFile = File(rootDir, "app/src/main/res/xml/backup_rules.xml")
        var dataExtractionRulesFile = File(rootDir, "app/src/main/res/xml/data_extraction_rules.xml")

        // If not found, try relative to module root (if user.dir is 'app')
        if (!backupRulesFile.exists()) {
            backupRulesFile = File(rootDir, "src/main/res/xml/backup_rules.xml")
            dataExtractionRulesFile = File(rootDir, "src/main/res/xml/data_extraction_rules.xml")
        }

        // If still not found, try going up one level (if user.dir is 'app' but we want to reference from project root for some reason, though the first check should cover project root, and second covers module root)
        if (!backupRulesFile.exists() && rootDir.name == "app") {
             val projectRoot = rootDir.parentFile
             if (projectRoot != null) {
                 backupRulesFile = File(projectRoot, "app/src/main/res/xml/backup_rules.xml")
                 dataExtractionRulesFile = File(projectRoot, "app/src/main/res/xml/data_extraction_rules.xml")
             }
        }

        if (!backupRulesFile.exists()) {
             fail("backup_rules.xml not found. Searched in: ${backupRulesFile.absolutePath} and others relative to $userDir")
        }
        if (!dataExtractionRulesFile.exists()) {
             fail("data_extraction_rules.xml not found at ${dataExtractionRulesFile.absolutePath}")
        }

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        // Check for exclusion
        // We look for path="secure_auth_prefs.xml"
        val exclusionPattern = "path=\"$expectedExclusion\""

        assertTrue(
            "backup_rules.xml must exclude $expectedExclusion to prevent encrypted prefs from being backed up without keys.",
            backupRulesContent.contains(exclusionPattern)
        )

        assertTrue(
            "data_extraction_rules.xml must exclude $expectedExclusion to prevent encrypted prefs from being backed up without keys.",
            dataExtractionRulesContent.contains(exclusionPattern)
        )
    }
}
