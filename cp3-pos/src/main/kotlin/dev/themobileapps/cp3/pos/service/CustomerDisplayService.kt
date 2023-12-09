package dev.themobileapps.cp3.pos.service

import dev.themobileapps.cp3.core.dto.SerialPortDto
import dev.themobileapps.cp3.pos.config.AppProperties
import jssc.SerialPort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.springframework.stereotype.Service

@Service
class CustomerDisplayService(
    private val properties: AppProperties
) {

    fun clearDisplay() {
        if (!properties.withCustomerDisplay) return

        updateDisplay()
    }

    fun displayWelcome() {
        if (!properties.withCustomerDisplay) return

        updateDisplay(displayLine1 = properties.welcomeDisplay1, displayLine2 = properties.welcomeDisplay2)
    }

    fun displayThankYou() {
        if (!properties.withCustomerDisplay) return

        updateDisplay(displayLine1 = properties.thankYouDisplay1, displayLine2 = properties.thankYouDisplay2)
    }

    fun updateDisplay(displayLine1: String = "", displayLine2: String = "") {
        if (!properties.withCustomerDisplay) return

        CoroutineScope(Dispatchers.IO).launch {
            println("Opening Customer Display Port (${properties.displayPort.comPort})...")
            val port = SerialPort(properties.displayPort.comPort)
            port.openPort()
            port.setParams(
                properties.displayPort.baudRate,
                properties.displayPort.dataBits,
                properties.displayPort.stopBits,
                when (properties.displayPort.parity.uppercase()) {
                    "ODD" -> SerialPort.PARITY_ODD
                    "EVEN" -> SerialPort.PARITY_EVEN
                    "MARK" -> SerialPort.PARITY_MARK
                    "SPACE" -> SerialPort.PARITY_SPACE
                    else -> SerialPort.PARITY_NONE
                }
            )

            println("Updating Customer Display...")
            // clear display first
            if (displayLine1.isNotBlank() || displayLine2.isNotBlank()) {
                // display line 1
                port.writeString(" ".repeat(properties.customerDisplaySize))
                // display line 2
                port.writeString(" ".repeat(properties.customerDisplaySize))
            }

            // display line 1
            port.writeString((" ".repeat(properties.customerDisplaySize) + displayLine1)
                .take(properties.customerDisplaySize))
            // display line 2
            port.writeString((" ".repeat(properties.customerDisplaySize) + displayLine2)
                .take(properties.customerDisplaySize))

            println("Closing Customer Display Port (${properties.displayPort.comPort})...")
            port.closePort()
        }
    }
}