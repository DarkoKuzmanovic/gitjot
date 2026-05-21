package com.gitjot

import com.gitjot.util.TokenManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityConfigurationTest {

    private fun getFile(path: String): File {
        val f = File(path)
        if (f.exists()) return f

        // Attempt relative to user.dir if path isn't direct
        val cwd = System.getProperty("user.dir") ?: ""
        val f2 = File(cwd, path)
        if (f2.exists()) return f2

        // If in standard nested app/src/main location
        val f3 = File(cwd, "app/src/main/$path")
        if (f3.exists()) return f3

        // If relative to app module
        val f4 = File(cwd, "src/main/$path")
        if (f4.exists()) return f4

        throw AssertionError("File not found: $path")
    }

    @Test
    fun `android allowBackup must be false in AndroidManifest`() {
        val manifestFile = getFile("AndroidManifest.xml")
        val content = manifestFile.readText()
        assertTrue(content.contains("android:allowBackup=\"false\""))
    }

    @Test
    fun `TokenManager PREFS_NAME must be excluded from backup_rules`() {
        val rulesFile = getFile("res/xml/backup_rules.xml")
        val content = rulesFile.readText()

        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String

        assertTrue(content.contains("\"$prefsName.xml\""))
        assertFalse(content.contains("\"auth_prefs.xml\""))
    }

    @Test
    fun `TokenManager PREFS_NAME must be excluded from data_extraction_rules`() {
        val rulesFile = getFile("res/xml/data_extraction_rules.xml")
        val content = rulesFile.readText()

        val field = TokenManager::class.java.getDeclaredField("PREFS_NAME")
        field.isAccessible = true
        val prefsName = field.get(null) as String

        assertTrue(content.contains("\"$prefsName.xml\""))
        assertFalse(content.contains("\"auth_prefs.xml\""))
    }
}
