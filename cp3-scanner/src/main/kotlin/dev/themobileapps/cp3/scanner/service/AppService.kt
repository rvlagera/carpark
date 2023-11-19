package dev.themobileapps.cp3.scanner.service

import dev.themobileapps.cp3.scanner.config.AppProperties
import dev.themobileapps.cp3.scanner.view.ScannerView
import jssc.SerialPort
import jssc.SerialPortList
import org.springframework.stereotype.Service
import javax.swing.SwingUtilities

@Service
class AppService(
    private val properties: AppProperties
) {

    fun run() {
        println(properties.toString())
        println("Starting QR Code Scanner...")

        ScannerView()
    }

//    lateinit var mainFrame: ScannerView
//    lateinit var port: SerialPort
//
//    fun run() {
//        println(properties.toString())
//        println("Starting QR Code Scanner...")
//
//        SwingUtilities.invokeLater {
//            mainFrame = ScannerView()
//        }
//
//        for (port in SerialPortList.getPortNames()) {
//            println(port)
//        }
//
//        port = SerialPort(properties.serialPort.comPort)
//        port.openPort()
//        port.setParams(
//            properties.serialPort.baudRate,
//            properties.serialPort.dataBits,
//            properties.serialPort.stopBits,
//            when (properties.serialPort.parity.uppercase()) {
//                "ODD" -> SerialPort.PARITY_ODD
//                "EVEN" -> SerialPort.PARITY_EVEN
//                "MARK" -> SerialPort.PARITY_MARK
//                "SPACE" -> SerialPort.PARITY_SPACE
//                else -> SerialPort.PARITY_NONE
//            }
//        )
//    }
}