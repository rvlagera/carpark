package dev.themobileapps.cp3.pos.service

import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.LoginView
import org.springframework.stereotype.Service

@Service
class AppService(
    private val properties: AppProperties
) {

    fun run() {
        println(properties.toString())
        println("Starting POS...")

        LoginView()
    }
}