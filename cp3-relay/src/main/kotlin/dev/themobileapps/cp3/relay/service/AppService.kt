package dev.themobileapps.cp3.relay.service

import dev.themobileapps.cp3.relay.config.AppProperties
import org.springframework.stereotype.Service

@Service
class AppService(
    val properties: AppProperties,
    val serialPortService: SerialPortService
) {

    fun run() {
        println(properties.toString())
        println("Starting Barrier Relay...")
        setup()
    }

    fun setup() {
        println("Available COM Ports:")
        serialPortService.listPorts()
        println()
        serialPortService.setup()
        println()
    }
}