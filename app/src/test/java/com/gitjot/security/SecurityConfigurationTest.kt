package com.gitjot.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getProjectDir(): String {
        val userDir = System.getProperty("user.dir") ?: ""
        return if (userDir.endsWith("app")) {
            userDir.removeSuffix("/app")
        } else {
            userDir
        }
    }

    @Test
    fun verifyBackupIsDisabledInManifest() {
        val manifestFile = File(getProjectDir(), "app/src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue("android:allowBackup should be false", manifestContent.contains("android:allowBackup=\"false\""))
        assertFalse("android:allowBackup should not be true", manifestContent.contains("android:allowBackup=\"true\""))
    }

    @Test
    fun verifySecureAuthPrefsExcludedInBackupRules() {
        val backupRulesFile = File(getProjectDir(), "app/src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()
        assertTrue("secure_auth_prefs.xml should be excluded", backupRulesContent.contains("\"secure_auth_prefs.xml\""))
        assertFalse("Legacy auth_prefs.xml should not be excluded", backupRulesContent.contains("\"auth_prefs.xml\""))
    }

    @Test
    fun verifySecureAuthPrefsExcludedInDataExtractionRules() {
        val dataExtractionRulesFile = File(getProjectDir(), "app/src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exist", dataExtractionRulesFile.exists())

        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertTrue("secure_auth_prefs.xml should be excluded", dataExtractionRulesContent.contains("\"secure_auth_prefs.xml\""))
        assertFalse("Legacy auth_prefs.xml should not be excluded", dataExtractionRulesContent.contains("\"auth_prefs.xml\""))
    }
}
