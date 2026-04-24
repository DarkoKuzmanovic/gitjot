package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class SecurityConfigurationTest {

    @Test
    fun `manifest sets allowBackup to false`() {
        val manifestFile = File(System.getProperty("user.dir") ?: "", "app/src/main/AndroidManifest.xml").let {
            if (it.exists()) it else File(System.getProperty("user.dir") ?: "", "src/main/AndroidManifest.xml")
        }
        assertThat(manifestFile.exists()).isTrue()

        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val doc = builder.parse(manifestFile)

        val applicationNodes = doc.getElementsByTagName("application")
        assertThat(applicationNodes.length).isEqualTo(1)

        val applicationNode = applicationNodes.item(0)
        val allowBackupAttr = applicationNode.attributes.getNamedItem("android:allowBackup")

        assertThat(allowBackupAttr).isNotNull()
        assertThat(allowBackupAttr.nodeValue).isEqualTo("false")
    }

    @Test
    fun `backup_rules excludes secure_auth_prefs`() {
        val rulesFile = File(System.getProperty("user.dir") ?: "", "app/src/main/res/xml/backup_rules.xml").let {
            if (it.exists()) it else File(System.getProperty("user.dir") ?: "", "src/main/res/xml/backup_rules.xml")
        }
        assertThat(rulesFile.exists()).isTrue()

        val text = rulesFile.readText()
        assertThat(text).contains("secure_auth_prefs.xml")
        assertThat(text).doesNotContain("\"auth_prefs.xml\"")
    }

    @Test
    fun `data_extraction_rules excludes secure_auth_prefs`() {
        val rulesFile = File(System.getProperty("user.dir") ?: "", "app/src/main/res/xml/data_extraction_rules.xml").let {
            if (it.exists()) it else File(System.getProperty("user.dir") ?: "", "src/main/res/xml/data_extraction_rules.xml")
        }
        assertThat(rulesFile.exists()).isTrue()

        val text = rulesFile.readText()
        assertThat(text).contains("secure_auth_prefs.xml")
        assertThat(text).doesNotContain("\"auth_prefs.xml\"")
    }
}
