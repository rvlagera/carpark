package dev.themobileapps.cp3.relay.service

import dev.themobileapps.cp3.relay.config.AppProperties
import org.springframework.stereotype.Service

@Service
class AppService(
    val properties: AppProperties
) {

    fun run() {
        println(properties.toString())
        println("Starting Barrier Relay...")
    }
}