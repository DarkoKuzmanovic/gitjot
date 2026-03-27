package com.gitjot.util

import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

class SecurityConfigurationTest {

    @Test
    fun encryptedPrefsAreExcludedFromBackup() {
        val prefsName = TokenManager.PREFS_NAME
        val expectedExclusion = "$prefsName.xml"

        // Check backup_rules.xml
        verifyExclusionIsPresent("backup_rules.xml", expectedExclusion)

        // Check data_extraction_rules.xml
        verifyExclusionIsPresent("data_extraction_rules.xml", expectedExclusion)
    }

    private fun verifyExclusionIsPresent(fileName: String, excludedFile: String) {
        val file = findFile(fileName)
        if (file == null) {
            fail("Could not find configuration file: $fileName")
            return
        }

        val dbFactory = DocumentBuilderFactory.newInstance()
        val dBuilder = dbFactory.newDocumentBuilder()
        val doc = dBuilder.parse(file)
        doc.documentElement.normalize()

        val excludes = doc.getElementsByTagName("exclude")
        var found = false

        for (i in 0 until excludes.length) {
            val element = excludes.item(i) as Element
            val domain = element.getAttribute("domain")
            val path = element.getAttribute("path")

            if (domain == "sharedpref" && path == excludedFile) {
                found = true
                break
            }
        }

        assertTrue(
            "File ${file.name} must exclude '$excludedFile' from backup. " +
            "EncryptedSharedPreferences depend on Keystore keys which are not backed up. " +
            "Restoring this file on a new device will cause crashes.",
            found
        )
    }

    private fun findFile(name: String): File? {
        // Try common locations depending on where the test runner starts
        val candidates = listOf(
            "src/main/res/xml/$name",             // Running from app module
            "app/src/main/res/xml/$name",         // Running from project root
            "../app/src/main/res/xml/$name"       // Running from deep inside?
        )

        for (path in candidates) {
            val file = File(path)
            if (file.exists()) {
                return file
            }
        }
        return null
    }
}
