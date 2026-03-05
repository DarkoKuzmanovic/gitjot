package com.gitjot.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    @Test
    fun `ensure secure preferences are excluded from backup`() {
        val prefsFileName = "${TokenManager.PREFS_NAME}.xml"

        val userDir = System.getProperty("user.dir") ?: ""
        val baseDir = if (userDir.endsWith("app")) File(userDir) else File(userDir, "app")

        val backupRulesFile = File(baseDir, "src/main/res/xml/backup_rules.xml")
        val dataExtractionRulesFile = File(baseDir, "src/main/res/xml/data_extraction_rules.xml")

        assertThat(backupRulesFile.exists()).isTrue()
        assertThat(dataExtractionRulesFile.exists()).isTrue()

        val backupRulesContent = backupRulesFile.readText()
        val dataExtractionRulesContent = dataExtractionRulesFile.readText()

        assertThat(backupRulesContent).contains("""path="$prefsFileName"""")
        assertThat(backupRulesContent).doesNotContain("""path="auth_prefs.xml"""")

        assertThat(dataExtractionRulesContent).contains("""path="$prefsFileName"""")
        assertThat(dataExtractionRulesContent).doesNotContain("""path="auth_prefs.xml"""")
    }
}
