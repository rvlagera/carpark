package dev.themobileapps.cp3.dispenser.service

import dev.themobileapps.cp3.dispenser.config.AppProperties
import dev.themobileapps.cp3.dispenser.view.DispenserView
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