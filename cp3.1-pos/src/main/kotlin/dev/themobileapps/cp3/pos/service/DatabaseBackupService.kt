package dev.themobileapps.cp3.pos.service

import dev.themobileapps.cp3.pos.config.AppProperties
import org.springframework.stereotype.Service
import java.io.IOException

@Service
class DatabaseBackupService(
    private val properties: AppProperties
) {

    data class Result(val completed: Boolean, val message: String)

    /** Runs the backup script and waits for it. An exit code other than 0 means the backup failed. */
    fun backup(): Result {
        return try {
            val process = ProcessBuilder(properties.databaseBackupCommand)
                .redirectErrorStream(true)
                .start()

            // read all output, otherwise pg_dump stops and waits once the buffer is full
            var lastLine = ""
            process.inputStream.bufferedReader().forEachLine { line ->
                println(line)
                if (line.isNotBlank()) lastLine = line.trim()
            }

            Result(process.waitFor() == 0, lastLine)
        } catch (e: IOException) {
            println("Cannot run the database backup: ${e.message}")
            Result(false, "ERROR: cannot run ${properties.databaseBackupCommand}")
        }
    }

}
