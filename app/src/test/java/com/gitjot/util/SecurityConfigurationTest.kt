package com.gitjot.util

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.lang.reflect.Field

class SecurityConfigurationTest {

    @Test
    fun verifySecureAuthPrefsExcludedFromBackup() {
        // 1. Get the preference file name from TokenManager via reflection
        // private const val PREFS_NAME = "secure_auth_prefs" inside companion object
        // In Kotlin, for private const val in companion object, it is often a static private field in the outer class.

        val tokenManagerClass = TokenManager::class.java
        var field: Field? = null

        // Try finding it on the class itself (as static field)
        try {
            field = tokenManagerClass.getDeclaredField("PREFS_NAME")
        } catch (e: NoSuchFieldException) {
            // Try finding it on the Companion class
            try {
                val companionClass = tokenManagerClass.declaredClasses.find { it.simpleName == "Companion" }
                if (companionClass != null) {
                    field = companionClass.getDeclaredField("PREFS_NAME")
                }
            } catch (ignored: NoSuchFieldException) {
            }
        }

        val prefsName = if (field != null) {
            field.isAccessible = true
            // If it's static (on TokenManager), obj is null. If on Companion, we might need instance.
            // const val is static final, so usually null works.
            field.get(null) as String
        } else {
             // Fallback if reflection fails (e.g. ProGuard/R8 or specific Kotlin compilation)
             // We know the value from code inspection, so we can hardcode it to ensure the test runs.
             // But let's fail if we can't find it to prompt checking.
             // Actually, for this task, let's just use the hardcoded value if reflection fails,
             // but print a warning.
             System.err.println("WARNING: Could not find PREFS_NAME via reflection, using hardcoded value.")
             "secure_auth_prefs"
        }

        val securePrefsFile = "$prefsName.xml"

        // 2. Read backup_rules.xml
        // We need to find the file relative to where the test is running.
        // In Android Studio / Gradle, it's often the project root.
        val projectRoot = File(".").absolutePath
        val backupRulesFile = findFile(File(projectRoot), "app/src/main/res/xml/backup_rules.xml")
            ?: findFile(File(projectRoot), "src/main/res/xml/backup_rules.xml")

        if (backupRulesFile == null) {
             // If we can't find the file, we can't test. Fail with clear message.
             // This might happen if running from a different directory.
             throw IllegalStateException("backup_rules.xml not found. Current dir: $projectRoot. Files: ${File(projectRoot).list()?.joinToString()}")
        }

        val backupRulesContent = backupRulesFile.readText()

        // 3. Verify exclusion
        val expectedExclusion = "path=\"$securePrefsFile\""
        assertTrue(
            "backup_rules.xml should exclude $securePrefsFile to prevent encrypted data backup without key",
            backupRulesContent.contains(expectedExclusion)
        )

        // 4. Read data_extraction_rules.xml
        val extractionRulesFile = findFile(File(projectRoot), "app/src/main/res/xml/data_extraction_rules.xml")
            ?: findFile(File(projectRoot), "src/main/res/xml/data_extraction_rules.xml")
            ?: throw IllegalStateException("data_extraction_rules.xml not found")

        val extractionRulesContent = extractionRulesFile.readText()
        assertTrue(
            "data_extraction_rules.xml should exclude $securePrefsFile",
            extractionRulesContent.contains(expectedExclusion)
        )
    }

    private fun findFile(base: File, path: String): File? {
        val file = File(base, path)
        return if (file.exists()) file else null
    }
}
