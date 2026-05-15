package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun verifyAndroidBackupIsDisabled() {
        val manifestFile = getFile("app/src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml should exist", manifestFile.exists())

        val manifestContent = manifestFile.readText()
        assertTrue(
            "android:allowBackup must be false to prevent token extraction or Keystore restore crashes",
            manifestContent.contains("android:allowBackup=\"false\"")
        )
    }

    @Test
    fun verifySecureAuthPrefsIsExcludedFromBackups() {
        val prefsNameField = TokenManager::class.java.getDeclaredField("PREFS_NAME").apply {
            isAccessible = true
        }
        val prefsName = prefsNameField.get(null) as String
        val expectedExcludedFile = "$prefsName.xml"

        val backupRulesFile = getFile("app/src/main/res/xml/backup_rules.xml")
        assertTrue("backup_rules.xml should exist", backupRulesFile.exists())
        val backupRulesContent = backupRulesFile.readText()
        assertTrue(
            "backup_rules.xml must exclude $expectedExcludedFile",
            backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedExcludedFile\" />")
        )
        assertFalse(
            "backup_rules.xml must not contain legacy auth_prefs.xml",
            backupRulesContent.contains("\"auth_prefs.xml\"")
        )

        val extractionRulesFile = getFile("app/src/main/res/xml/data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exist", extractionRulesFile.exists())
        val extractionRulesContent = extractionRulesFile.readText()
        assertTrue(
            "data_extraction_rules.xml must exclude $expectedExcludedFile",
            extractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$expectedExcludedFile\" />")
        )
        assertFalse(
            "data_extraction_rules.xml must not contain legacy auth_prefs.xml",
            extractionRulesContent.contains("\"auth_prefs.xml\"")
        )
    }

    private fun getFile(relativePath: String): File {
        val userDir = System.getProperty("user.dir") ?: ""
        val file = File(userDir, relativePath)
        if (file.exists()) return file

        // Handle case where tests are run from the app directory instead of root
        val appDirFile = File(userDir, relativePath.removePrefix("app/"))
        if (appDirFile.exists()) return appDirFile

        // Fallback to absolute path relative to project root (assuming we can find it)
        var currentDir = File(userDir)
        while (currentDir.parentFile != null && !File(currentDir, "app").exists()) {
            currentDir = currentDir.parentFile
        }
        return File(currentDir, relativePath)
    }
}
