package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.SerialPortDto
import jssc.SerialPort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.springframework.stereotype.Service

@Service
class CustomerDisplayService {

    suspend fun updateDisplay(displayPort: SerialPortDto, customerDisplaySize: Int,
                              displayLine1: String = "", displayLine2: String = "") {
        CoroutineScope(Dispatchers.IO).launch {
            println("Opening Serial Port ${displayPort.comPort}...")
            val port = SerialPort(displayPort.comPort)
            port.openPort()
            port.setParams(
                displayPort.baudRate,
                displayPort.dataBits,
                displayPort.stopBits,
                when (displayPort.parity.uppercase()) {
                    "ODD" -> SerialPort.PARITY_ODD
                    "EVEN" -> SerialPort.PARITY_EVEN
                    "MARK" -> SerialPort.PARITY_MARK
                    "SPACE" -> SerialPort.PARITY_SPACE
                    else -> SerialPort.PARITY_NONE
                }
            )

            // display line 1
            port.writeString((" ".repeat(customerDisplaySize) + displayLine1).take(customerDisplaySize))
            // display line 2
            port.writeString((" ".repeat(customerDisplaySize) + displayLine2).take(customerDisplaySize))

            port.closePort()
        }
    }
}