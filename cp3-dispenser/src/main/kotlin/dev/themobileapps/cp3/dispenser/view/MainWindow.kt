package dev.themobileapps.cp3.dispenser.view

import dev.themobileapps.cp3.dispenser.config.ApplicationContextProvider
import dev.themobileapps.cp3.dispenser.controller.DispenserController
import kotlinx.coroutines.*
import kotlinx.coroutines.swing.Swing

import javax.swing.JFrame

class MainWindow {

    var frame = JFrame()

    init {
        CoroutineScope(Dispatchers.Swing).launch {
            println(Thread.currentThread().name)
            frame.title = "CarPark v3 - Dispenser"
            frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
            frame.isResizable = false
//        frame.setSize(800, 600)
//        frame.minimumSize = Dimension(800, 600)
//        frame.maximumSize = Dimension(1920, 1080)
            frame.setSize(1366, 768)
//        frame.extendedState = JFrame.MAXIMIZED_BOTH
//        frame.isUndecorated = true
            frame.setLocationRelativeTo(null)
            frame.isVisible = true
        }
        val dispenserController = ApplicationContextProvider.getBean("dispenserController") as DispenserController
        CoroutineScope(Dispatchers.Default).launch {
            dispenserController.process(this@MainWindow)
        }


    }

//    suspend fun process() {
//        println(Thread.currentThread().name)
//        while (true) {
//            delay(1000)
//            println("[process] - running")
//            withContext(Dispatchers.Swing) {
//                frame.title += "."
//            }
//        }
//    }
}