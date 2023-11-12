package dev.themobileapps.cp3.relay.service

import dev.themobileapps.cp3.relay.config.AppProperties
import jssc.SerialPort
import jssc.SerialPortList
import org.springframework.stereotype.Service

@Service
class SerialPortService(
    val properties: AppProperties
) {

    private lateinit var port: SerialPort

    fun setup() {
        println("----- Serial Port -----")
        println(properties.serialPort.toString())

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
                // do nothing

            } else if (event.isCTS) {
                println(if (event.eventValue == 1) "CTS - ON" else "CTS - OFF")

            } else if (event.isDSR) {
                println(if (event.eventValue == 1) "DSR - ON" else "DSR - OFF")

            }
        }
    }

    fun write(buffer: ByteArray) {
        port.writeBytes(buffer)
    }

    fun read(): ByteArray  {
        return port.readBytes()
    }

    fun listPorts() {
        for (port in SerialPortList.getPortNames()) {
            println(port)
        }
    }

}