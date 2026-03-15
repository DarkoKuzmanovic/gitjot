package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    @Test
    fun `EncryptedSharedPreferences must be excluded from backup_rules`() {
        // Resolve path considering different working directories (CI vs local)
        val basePath = System.getProperty("user.dir") ?: ""
        val appPrefix = if (basePath.endsWith("app")) "" else "app/"
        val file = File("$appPrefix${"src/main/res/xml/backup_rules.xml"}")

        assertThat(file.exists()).isTrue()

        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val doc = builder.parse(file)

        val excludes = doc.getElementsByTagName("exclude")
        var isExcluded = false

        for (i in 0 until excludes.length) {
            val node = excludes.item(i)
            val domain = node.attributes.getNamedItem("domain")?.nodeValue
            val path = node.attributes.getNamedItem("path")?.nodeValue

            if (domain == "sharedpref" && path == "${TokenManager.PREFS_NAME}.xml") {
                isExcluded = true
                break
            }
        }

        assertThat(isExcluded).isTrue()
    }

    @Test
    fun `EncryptedSharedPreferences must be excluded from data_extraction_rules`() {
        // Resolve path considering different working directories (CI vs local)
        val basePath = System.getProperty("user.dir") ?: ""
        val appPrefix = if (basePath.endsWith("app")) "" else "app/"
        val file = File("$appPrefix${"src/main/res/xml/data_extraction_rules.xml"}")

        assertThat(file.exists()).isTrue()

        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val doc = builder.parse(file)

        val excludes = doc.getElementsByTagName("exclude")
        var isExcluded = false

        for (i in 0 until excludes.length) {
            val node = excludes.item(i)
            val domain = node.attributes.getNamedItem("domain")?.nodeValue
            val path = node.attributes.getNamedItem("path")?.nodeValue

            if (domain == "sharedpref" && path == "${TokenManager.PREFS_NAME}.xml") {
                isExcluded = true
                break
            }
        }

        assertThat(isExcluded).isTrue()
    }
}
