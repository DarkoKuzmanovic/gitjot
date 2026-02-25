package com.gitjot.util

import org.junit.Test
import com.google.common.truth.Truth.assertWithMessage
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `encrypted shared prefs are excluded from backup`() {
        val prefsFile = "${TokenManager.PREFS_NAME}.xml"

        // Locate the resource files.
        // When running via ./gradlew from root, we are at root.
        // When running from IDE or module task, we might be at app/.
        val backupRules = findFile("app/src/main/res/xml/backup_rules.xml")
            ?: findFile("src/main/res/xml/backup_rules.xml")

        assertWithMessage("backup_rules.xml").that(backupRules).isNotNull()

        val backupContent = backupRules!!.readText()
        // Check for exclusion of the specific file
        // We look for path="secure_auth_prefs.xml"
        assertWithMessage("backup_rules.xml content").that(backupContent).contains("path=\"$prefsFile\"")

        val extractionRules = findFile("app/src/main/res/xml/data_extraction_rules.xml")
            ?: findFile("src/main/res/xml/data_extraction_rules.xml")

        assertWithMessage("data_extraction_rules.xml").that(extractionRules).isNotNull()

        val extractionContent = extractionRules!!.readText()
        assertWithMessage("data_extraction_rules.xml content").that(extractionContent).contains("path=\"$prefsFile\"")
    }

    private fun findFile(path: String): File? {
        val f = File(path)
        return if (f.exists()) f else null
    }
}
