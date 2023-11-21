package dev.themobileapps.cp3.relay.service

import dev.themobileapps.cp3.relay.config.AppProperties
import dev.themobileapps.cp3.relay.utility.getAutonixFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.springframework.stereotype.Service
import java.nio.file.*
import java.time.LocalDateTime



@Service
class AppService(
    val properties: AppProperties,
    val serialPortService: SerialPortService
) {

    val channel = Channel<String>()


    fun run() {
        println(properties.toString())
        println("Starting Barrier Relay...")
        setup()

        CoroutineScope(IO).launch {
            writeToSerialPort()
        }

        var lastDisplay = LocalDateTime.now()
        println("Starting a background process for watching folder")

        val directory = Path.of(properties.relayRequestFolder)
        val watchService = FileSystems.getDefault().newWatchService()

        val watchKey = directory.register(watchService, StandardWatchEventKinds.ENTRY_CREATE)

        while (true) {
            for (event in watchKey.pollEvents()) {
                if (event.kind() == StandardWatchEventKinds.ENTRY_CREATE) {
                    val filename = event.context().toString()
                    println("A new file was detected: $filename")

                    CoroutineScope(IO).launch {
                        processRequestFile(filename)
                    }

                }

            }
            if (!watchKey.reset()) {
                watchKey.cancel()
                watchService.close()
                break
            }
        }

    }

    private fun setup() {
        println("Available COM Ports:")
        serialPortService.listPorts()
        println()
        serialPortService.setup()
        println()
    }

    suspend fun processRequestFile(filename: String) {
        if (!(filename.isBlank() || filename == "null")) {
            val match = Regex("relay(\\d)active(\\d)sec.txt").find(filename)
            if (match != null) {
                activateRelay(match.groupValues[1].toInt(), match.groupValues[2].toInt())
            }

            // delete file
            delay(properties.fileDeleteDelay.toLong())
            val file = Paths.get(properties.relayRequestFolder, filename).toFile()
            println("Deleting file $file")
            file.delete()
        }

    }

    private suspend fun activateRelay(relayNo: Int, duration: Int) {
        val onCmd = "01#WY${relayNo}1"
        val offCmd = "01#WY${relayNo}0"

        println("Opening relay $relayNo...")
        channel.send(onCmd)

        println("Delaying for $duration seconds (relay $relayNo)...")
        delay((duration * 1_000L) + properties.serialWriteDelay)

        println("Closing relay $relayNo...")
        channel.send(offCmd)
    }

    private suspend fun writeToSerialPort() {
        for (cmd in channel) {
            println("Serial port write request detected...")

            serialPortService.write(getAutonixFormat(cmd.toByteArray()))
        }
    }

}
