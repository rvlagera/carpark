package dev.themobileapps.cp3.scanner.controller

import dev.themobileapps.cp3.scanner.config.AppProperties
import dev.themobileapps.cp3.scanner.view.ScannerView
import jssc.SerialPort
import jssc.SerialPortList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.springframework.stereotype.Controller
import java.nio.file.Files
import java.nio.file.Paths
import java.time.LocalDateTime

@Controller
class ScannerController(
    private val properties: AppProperties
) {
    private lateinit var port: SerialPort

    private var dataReceived = ""
    private var processing = false

    suspend fun process(view: ScannerView) {
//        view = dispenserView
        println(Thread.currentThread().name)

//        lastData = LocalDateTime.now()
//        currentData = lastData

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
                // skip if processing
                if (processing) {
                    port.readString()
                } else {
                    println("Serial event...")
                    dataReceived = port.readString()
                }
            }
        }

        val stopProcessFile = Paths.get("./stop-process.txt")
        CoroutineScope(Dispatchers.Default).launch { Files.deleteIfExists(stopProcessFile) }
        delay(1000)
        println("Waiting for Push Button event...")

        while(!Files.exists(stopProcessFile)) {
            if (dataReceived.length >= 3) {
                processing = true
                dataReceived = ""
                println("${LocalDateTime.now()} Button Pushed...")

                // create retail transaction record
                //if (saveEntry()) {
                // print QR
                //qrPrintService.process()

                // play announcement
                view.playAudio()

                // snapshot

                // barrier open request
                //}

                port.readString()
                delay(properties.processTimeout.toLong())
                processing = false
                println("Waiting for Push Button event...")

            } else {
                port.writeString("*")
                delay(properties.serialPortDelay.toLong())
            }

        }

    }
}