package dev.themobileapps.cp3.pos.service

import dev.themobileapps.cp3.pos.config.AppProperties
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.condition.EnabledOnOs
import org.junit.jupiter.api.condition.OS
import org.junit.jupiter.api.io.TempDir
import java.io.File

@EnabledOnOs(OS.WINDOWS)
@Timeout(30, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class DatabaseBackupServiceTest {

    @TempDir
    lateinit var folder: File

    @Test
    fun `successful script reports the saved file`() {
        val result = backup("echo Backup saved: a.backup", "exit /b 0")

        assertTrue(result.completed)
        assertEquals("Backup saved: a.backup", result.message)
    }

    @Test
    fun `failed script is not reported as completed`() {
        val result = backup("echo ERROR: backup failed.", "exit /b 1")

        assertFalse(result.completed)
        assertEquals("ERROR: backup failed.", result.message)
    }

    @Test
    fun `missing script is reported as failed`() {
        assertFalse(backupWith(File(folder, "missing.bat")).completed)
    }

    @Test
    fun `long log on the error output does not stop the backup`() {
        val result = backup(
            "for /L %%i in (1,1,2000) do echo pg_dump: dumping contents of table %%i 1>&2",
            "echo Backup saved: a.backup",
            "exit /b 0"
        )

        assertTrue(result.completed)
        assertEquals("Backup saved: a.backup", result.message)
    }

    private fun backup(vararg lines: String): DatabaseBackupService.Result {
        val script = File(folder, "backup.bat")
        script.writeText((listOf("@echo off") + lines).joinToString("\r\n", postfix = "\r\n"))
        return backupWith(script)
    }

    private fun backupWith(script: File): DatabaseBackupService.Result {
        return DatabaseBackupService(AppProperties().apply { databaseBackupCommand = script.path }).backup()
    }

}
