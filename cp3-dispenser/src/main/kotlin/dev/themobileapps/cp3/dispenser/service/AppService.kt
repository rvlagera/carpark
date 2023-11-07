package dev.themobileapps.cp3.dispenser.service

import dev.themobileapps.cp3.dispenser.config.AppProperties
import dev.themobileapps.cp3.dispenser.view.MainFrame
import jssc.SerialPort
import jssc.SerialPortList
import org.springframework.stereotype.Service
import java.nio.file.Files
import java.nio.file.Paths
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit
import javax.swing.SwingUtilities

@Service
class AppService(
    private val properties: AppProperties,
    private val qrPrintService: QrPrintService
) {

    lateinit var mainFrame: MainFrame
    lateinit var lastData: LocalDateTime
    lateinit var currentData: LocalDateTime
    lateinit var port: SerialPort

    fun run() {
        println(properties.toString())
        println("Starting QR Code Dispenser...")

        SwingUtilities.invokeLater {
            mainFrame = MainFrame()
        }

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
                lastData = currentData
                currentData = LocalDateTime.now()
            }
        }

        val pushButtonDuration: IntRange = properties.buttonPushDuration.split("-").
                let { (a, b) -> a.toInt()..b.toInt()}
        println(pushButtonDuration)

        val stopProcessFile = Paths.get("./stop-process.txt")
        Files.deleteIfExists(stopProcessFile)
        while(!Files.exists(stopProcessFile)) {
            val millis = ChronoUnit.MILLIS.between(lastData, currentData)
            if (millis in pushButtonDuration) {
                lastData = currentData
                println("${LocalDateTime.now()} button pushed...")

                // print QR
                qrPrintService.process()

                // play announcement

                // snapshot

                // barrier open request

                TimeUnit.MILLISECONDS.sleep(properties.processTimeout.toLong())

            } else {
                port.writeString("*")
                TimeUnit.MILLISECONDS.sleep(properties.serialPortDelay.toLong())
            }

        }

    }
}