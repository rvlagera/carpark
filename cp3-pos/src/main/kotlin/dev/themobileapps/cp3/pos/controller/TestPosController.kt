package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.TestPosView
import jssc.SerialPort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.springframework.stereotype.Controller

@Controller
class TestPosController(
    private val properties: AppProperties,

) {

    var processing = false

    fun newTransaction(view: TestPosView) {
        if (processing) return
        processing = true

        CoroutineScope(Dispatchers.IO).launch {
            println("Opening Serial Port...")
            val port = SerialPort(properties.serialPort.comPort)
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
            var dataAvailable = false
            port.addEventListener() { event ->
                if (event.isRXCHAR) {
                    dataAvailable = true
                }
            }

            while (!dataAvailable) {
                delay(500)
            }

            val qrCodeData = port.readString()
            println(qrCodeData)

            port.closePort()
            println("Closing Serial Port...")

            // get last position of |, remove validation, verify

            // retrieve transaction record
            // compute amount due
            // update display
            // enable btnSavePrint, btnViewSnapshot

            view.btnNewTrans.isEnabled = true
            view.btnNewTrans.requestFocus()
            processing = false
        }

    }

    fun saveAndPrint(view: TestPosView) {
        CoroutineScope(Dispatchers.Default).launch {
            // retrieve transaction record
            // update values
            // print receipt
            // clear display
        }
    }

    fun viewSnapshot(view: TestPosView) {

    }

}