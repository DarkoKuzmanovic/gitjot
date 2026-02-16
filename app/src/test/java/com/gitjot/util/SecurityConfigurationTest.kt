package com.gitjot.util

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun findFile(path: String): File {
        val file = File(path)
        if (file.exists()) return file
        val appPath = "app/$path"
        val appFile = File(appPath)
        if (appFile.exists()) return appFile
        throw IllegalStateException("File not found at $path or $appPath. Working dir: " + System.getProperty("user.dir"))
    }

    @Test
    fun verifyBackupRulesExcludeTokenFile() {
        val tokenManagerFile = findFile("src/main/java/com/gitjot/util/TokenManager.kt")
        val backupRulesFile = findFile("src/main/res/xml/backup_rules.xml")
        val extractionRulesFile = findFile("src/main/res/xml/data_extraction_rules.xml")

        val tokenManagerContent = tokenManagerFile.readText()
        // Extract PREFS_NAME value
        val prefsNameRegex = "private const val PREFS_NAME = \"([^\"]+)\"".toRegex()
        val matchResult = prefsNameRegex.find(tokenManagerContent)
        assertTrue("Could not find PREFS_NAME in TokenManager.kt", matchResult != null)
        val prefsName = matchResult!!.groupValues[1]

        // Check backup_rules.xml
        val backupRulesContent = backupRulesFile.readText()
        assertTrue(
            "backup_rules.xml should exclude $prefsName.xml but found: $backupRulesContent",
            backupRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$prefsName.xml\" />")
        )

        // Check data_extraction_rules.xml
        val extractionRulesContent = extractionRulesFile.readText()
        assertTrue(
            "data_extraction_rules.xml should exclude $prefsName.xml but found: $extractionRulesContent",
            extractionRulesContent.contains("<exclude domain=\"sharedpref\" path=\"$prefsName.xml\" />")
        )
    }
}
