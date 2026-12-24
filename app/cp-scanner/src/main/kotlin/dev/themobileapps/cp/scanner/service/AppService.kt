package dev.themobileapps.cp.scanner.service

import dev.themobileapps.cp.scanner.config.AppProperties
import dev.themobileapps.cp.scanner.view.ScannerView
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