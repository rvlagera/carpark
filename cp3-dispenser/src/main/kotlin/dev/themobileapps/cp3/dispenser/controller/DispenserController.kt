package dev.themobileapps.cp3.dispenser.controller

import dev.themobileapps.cp3.dispenser.config.AppProperties
import dev.themobileapps.cp3.dispenser.view.MainWindow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.swing.Swing
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Controller

@Controller
class DispenserController(
    private val properties: AppProperties
) {

    suspend fun process(mainWindow: MainWindow) {
        println(Thread.currentThread().name)
        while (true) {
            delay(1000)
            println("[process] - running")
            withContext(Dispatchers.Swing) {
                mainWindow.frame.title += "."
                println(Thread.currentThread().name)
            }
        }

    }

}