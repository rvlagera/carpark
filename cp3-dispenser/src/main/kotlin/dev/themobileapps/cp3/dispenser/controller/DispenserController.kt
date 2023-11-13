package dev.themobileapps.cp3.dispenser.controller

import dev.themobileapps.cp3.dispenser.config.AppProperties
import dev.themobileapps.cp3.dispenser.service.QrPrintService
import dev.themobileapps.cp3.dispenser.view.MainWindow
import jssc.SerialPort
import jssc.SerialPortList
import kotlinx.coroutines.*
import kotlinx.coroutines.swing.Swing
import org.springframework.stereotype.Controller
import java.nio.file.Files
import java.nio.file.Paths
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit

@Controller
class DispenserController(
    private val properties: AppProperties,
    private val qrPrintService: QrPrintService
) {

    private lateinit var lastData: LocalDateTime
    private lateinit var currentData: LocalDateTime
    private lateinit var port: SerialPort
    private var dataReceived = ""

    suspend fun process(mainWindow: MainWindow) {
        println(Thread.currentThread().name)

        lastData = LocalDateTime.now()
        currentData = lastData

        for (port in SerialPortList.getPortNames()) {
            println(port)
        }

        port = SerialPort(properties.serialPort.comPort)
        port.openPort()
        port.setParams(
            properties.serialPort.baudRate,
            properties.serialPort.dataBits,
            properties.serialPort.stopBits,
            when (properties.serialPort.parity.uppercase()) {
                "ODD" -> SerialPort.PARITY_ODD
                "EVEN" -> SerialPort.PARITY_EVEN
                "MARK" -> SerialPort.PARITY_MARK
                "SPACE" -> SerialPort.PARITY_SPACE
                else -> SerialPort.PARITY_NONE
            }
        )
        port.addEventListener() { event ->
            if (event.isRXCHAR) {
                println("Event")
                CoroutineScope(Dispatchers.Default).launch { waitAndRead() }
            }
        }

        val pushedTimeRange: IntRange = properties.pushedTimeRange.split("-")
                .let { (a, b) -> a.toInt()..b.toInt()}
        println("Pushed Time Range: $pushedTimeRange")

        val stopProcessFile = Paths.get("./stop-process.txt")
        CoroutineScope(Dispatchers.Default).launch { Files.deleteIfExists(stopProcessFile) }
        delay(1000)
        println("Waiting for Push Button event...")

        while(!Files.exists(stopProcessFile)) {
            if (dataReceived.length >= 3) {
                dataReceived = ""
                println("${LocalDateTime.now()} Button Pushed...")

                // print QR
                qrPrintService.process()

                // play announcement
                mainWindow.playAudio()

                // snapshot

                // barrier open request

                port.readString()
                delay(properties.processTimeout.toLong())
                println("Waiting for Push Button event...")

            } else {
                port.writeString("*")
                delay(properties.serialPortDelay.toLong())
            }

        }

    }

    private suspend fun waitAndRead() {
        delay(properties.serialPortDelay.toLong() * 4)
        dataReceived = port.readString() ?: ""
        println(dataReceived)
    }

}