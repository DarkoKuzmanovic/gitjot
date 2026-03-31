package com.gitjot.util

import org.junit.Test
import org.junit.Assert.fail
import org.w3c.dom.Document
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    @Test
    fun `encrypted shared preferences file must be excluded from backup`() {
        // The actual file created by EncryptedSharedPreferences has .xml extension
        val prefsFile = "${TokenManager.PREFS_NAME}.xml"
        val projectRoot = File(".").absolutePath

        // Handle different working directories (IDE vs Gradle vs CI)
        // If running from root, app/src...
        // If running from app module, src...
        var resXmlDir = File("app/src/main/res/xml")

        if (!resXmlDir.exists()) {
             resXmlDir = File("src/main/res/xml")
        }

        if (!resXmlDir.exists()) {
             // Last ditch effort: try to find it relative to user.dir
             resXmlDir = File(System.getProperty("user.dir"), "src/main/res/xml")
        }

        if (!resXmlDir.exists()) {
             fail("Could not locate resource directory. Working dir: $projectRoot")
        }

        checkFileExcludes(File(resXmlDir, "backup_rules.xml"), prefsFile)
        checkFileExcludes(File(resXmlDir, "data_extraction_rules.xml"), prefsFile)
    }

    private fun checkFileExcludes(file: File, fileName: String) {
        if (!file.exists()) {
            fail("Configuration file not found: ${file.absolutePath}")
        }

        val dbFactory = DocumentBuilderFactory.newInstance()
        val dBuilder = dbFactory.newDocumentBuilder()
        val doc: Document = dBuilder.parse(file)
        doc.documentElement.normalize()

        val excludes = doc.getElementsByTagName("exclude")
        var found = false

        for (i in 0 until excludes.length) {
            val node = excludes.item(i)
            val path = node.attributes.getNamedItem("path")?.nodeValue
            val domain = node.attributes.getNamedItem("domain")?.nodeValue

            // Domain should be sharedpref
            if (path == fileName && domain == "sharedpref") {
                found = true
                break
            }
        }

        if (!found) {
            fail("File ${file.name} does not exclude sensitive file '$fileName' with domain='sharedpref'. This is a security risk as Keystore keys are not backed up.")
        }
    }
}
