package com.gitjot.util

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun verifyTokenStorageExcludedFromBackups() {
        // Locate TokenManager.kt
        val tokenManagerFile = findFile("TokenManager.kt")
        assertTrue("Could not find TokenManager.kt", tokenManagerFile.exists())

        // Extract PREFS_NAME
        val tokenManagerContent = tokenManagerFile.readText()
        val prefsNameRegex = "private const val PREFS_NAME = \"([^\"]+)\"".toRegex()
        val matchResult = prefsNameRegex.find(tokenManagerContent)
        assertTrue("Could not find PREFS_NAME in TokenManager.kt", matchResult != null)

        val prefsName = matchResult!!.groupValues[1]
        val prefsFileName = "$prefsName.xml"

        println("Found preferences file name: $prefsFileName")

        // Verify backup_rules.xml
        val backupRulesFile = findFile("backup_rules.xml")
        assertTrue("Could not find backup_rules.xml", backupRulesFile.exists())

        val backupRulesContent = backupRulesFile.readText()
        assertTrue(
            "backup_rules.xml must exclude $prefsFileName to prevent key unavailability issues on restore.",
            backupRulesContent.contains("path=\"$prefsFileName\"")
        )

        // Verify data_extraction_rules.xml
        val dataExtractionRulesFile = findFile("data_extraction_rules.xml")
        assertTrue("Could not find data_extraction_rules.xml", dataExtractionRulesFile.exists())

        val dataExtractionRulesContent = dataExtractionRulesFile.readText()
        assertTrue(
            "data_extraction_rules.xml must exclude $prefsFileName to prevent key unavailability issues on restore.",
            dataExtractionRulesContent.contains("path=\"$prefsFileName\"")
        )
    }

    private fun findFile(filename: String): File {
        // Try common locations relative to execution directory
        val paths = listOf(
            "src/main/java/com/gitjot/util/$filename",
            "app/src/main/java/com/gitjot/util/$filename",
            "src/main/res/xml/$filename",
            "app/src/main/res/xml/$filename"
        )

        for (path in paths) {
            val file = File(path)
            if (file.exists()) return file
        }

        // Fallback: search recursively if not found in standard paths
        // This is slow but robust for test environments
        val userDir = File(System.getProperty("user.dir"))
        val found = userDir.walkTopDown().find { it.name == filename }
        return found ?: File(filename) // Return verify-fail file if not found
    }
}
