package dev.themobileapps.cp3.relay.service

import dev.themobileapps.cp3.relay.config.AppProperties
import dev.themobileapps.cp3.relay.utility.getAutonixFormat
import jssc.SerialPort
import jssc.SerialPortList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.Default
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.springframework.stereotype.Service
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class AppService(
    val properties: AppProperties,
) {

    var port: SerialPort? = null
    val channel = Channel<String>()

    fun run() {
        println(properties.toString())
        println("Starting Barrier Relay...")
        setup()

        CoroutineScope(IO).launch {
            port = SerialPort(properties.relayPort.comPort)
            port!!.openPort()
            port!!.setParams(
                properties.relayPort.baudRate,
                properties.relayPort.dataBits,
                properties.relayPort.stopBits,
                when (properties.relayPort.parity.uppercase()) {
                    "ODD" -> SerialPort.PARITY_ODD
                    "EVEN" -> SerialPort.PARITY_EVEN
                    "MARK" -> SerialPort.PARITY_MARK
                    "SPACE" -> SerialPort.PARITY_SPACE
                    else -> SerialPort.PARITY_NONE
                }
            )

            writeToSerialPort()
        }

        println("Monitoring request folder (${properties.relayRequestFolder})...")

        runBlocking {
            while (true) {

                val files = File(properties.relayRequestFolder).walk()
                    .filter { file -> Files.isRegularFile(file.toPath()) }
                    .filter { file -> file.toString().endsWith(".txt") }

                for (file in files) {
                    CoroutineScope(IO).launch {
                        processRequestFile(file.toString())
                    }

                    // delete file
                    println("Deleting file $file...")
                    file.delete()
                }

                delay(properties.processDelay.toLong())
            }
        }
    }

    private fun setup() {
        println("Available COM Ports:")
        for (port in SerialPortList.getPortNames()) {
            println(port)
        }
    }

    suspend fun processRequestFile(filename: String) {
        if (!(filename.isBlank() || filename == "null")) {
            println("${DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a")
                .format(LocalDateTime.now())}:  Processing file $filename...")
            val match = Regex("relay(\\d)active(\\d)sec.txt").find(filename)
            if (match != null) {
                activateRelay(match.groupValues[1].toInt(), match.groupValues[2].toInt())
            }
        }
    }

    private suspend fun activateRelay(relayNo: Int, duration: Int) {
        val onCmd = "01#WY${relayNo}1"
        val offCmd = "01#WY${relayNo}0"

        println("Opening relay $relayNo...")
        channel.send(onCmd)

        println("Delaying for ${duration * 1_000} milliseconds (relay $relayNo)...")
        delay(duration * 1_000L)

        println("Closing relay $relayNo...")
        channel.send(offCmd)

        if (properties.retryActivation) {
            println("Retry: Delaying for $duration milliseconds before retry (relay $relayNo)...")
            delay(properties.delayBeforeRetry.toLong())

            println("Retry: Opening relay $relayNo...")
            channel.send(onCmd)

            println("Retry: Delaying for $duration milliseconds (relay $relayNo)...")
            delay(properties.retryActiveDuration.toLong())

            println("Retry: Closing relay $relayNo...")
            channel.send(offCmd)
        }
    }

    private suspend fun writeToSerialPort() {
        for (cmd in channel) {
            println("Serial port write request detected...")

            port!!.writeBytes(getAutonixFormat(cmd.toByteArray()))
        }
    }

}
