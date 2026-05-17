package com.gitjot.util

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun testBackupConfigurationIsSecure() {
        // Read AndroidManifest.xml
        val manifestFile = getProjectFile("src/main/AndroidManifest.xml")
        val manifestContent = manifestFile.readText()

        // 1. Assert android:allowBackup is strictly false
        assertTrue("Manifest must explicitly set android:allowBackup=\"false\"",
            manifestContent.contains("android:allowBackup=\"false\""))
        assertFalse("Manifest must not allow backup",
            manifestContent.contains("android:allowBackup=\"true\""))

        // Read XML files
        val backupRulesFile = getProjectFile("src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = getProjectFile("src/main/res/xml/data_extraction_rules.xml")

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        // Get the internal PREFS_NAME from TokenManager via reflection
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        prefsNameField.isAccessible = true
        val prefsName = prefsNameField.get(null) as String
        val expectedPrefFileName = "$prefsName.xml"

        // 2. Assert secure preferences are excluded in backup_rules.xml
        assertTrue("backup_rules.xml must exclude $expectedPrefFileName",
            backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedPrefFileName\" />"))

        // 3. Assert legacy auth_prefs are not referenced to avoid false security sense
        assertFalse("backup_rules.xml should not reference the legacy auth_prefs.xml",
            backupRulesContent.contains("\"auth_prefs.xml\""))

        // 4. Assert secure preferences are excluded in data_extraction_rules.xml
        assertTrue("data_extraction_rules.xml must exclude $expectedPrefFileName",
            dataExtractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedPrefFileName\" />"))

        // 5. Assert legacy auth_prefs are not referenced
        assertFalse("data_extraction_rules.xml should not reference the legacy auth_prefs.xml",
            dataExtractionRulesContent.contains("\"auth_prefs.xml\""))
    }

    private fun getProjectFile(relativePath: String): File {
        val userDir = System.getProperty("user.dir") ?: ""

        // Handle CI vs local execution path discrepancies
        val fileInApp = File(userDir, "app/$relativePath")
        if (fileInApp.exists()) return fileInApp

        val fileInRoot = File(userDir, relativePath)
        if (fileInRoot.exists()) return fileInRoot

        throw IllegalStateException("Could not find file: $relativePath in $userDir")
    }
}
