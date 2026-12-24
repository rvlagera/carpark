package dev.themobileapps.cp.dispenser.service

import dev.themobileapps.cp.dispenser.config.AppProperties
import dev.themobileapps.cp.dispenser.view.DispenserView
import org.springframework.stereotype.Service

@Service
class AppService(
    private val properties: AppProperties
) {

    fun run() {
        println(properties.toString())
        println("Starting QR Code Dispenser...")

        DispenserView()
    }
}