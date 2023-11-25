package dev.themobileapps.cp3.scanner.service

import dev.themobileapps.cp3.scanner.config.AppProperties
import dev.themobileapps.cp3.scanner.view.ScannerView
import org.springframework.stereotype.Service

@Service
class AppService(
    private val properties: AppProperties
) {

    fun run() {
        println(properties.toString())
        println("Starting QR Code Scanner...")

        ScannerView()
    }

}