package dev.themobileapps.cp3.dispenser.service

import dev.themobileapps.cp3.dispenser.config.AppProperties
import dev.themobileapps.cp3.dispenser.view.MainWindow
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

    lateinit var mainFrame: MainWindow



    fun run() {
        println(properties.toString())
        println("Starting QR Code Dispenser...")


        mainFrame = MainWindow()




    }
}