package dev.themobileapps.cp3.dispenser.view

import javax.swing.JFrame

class MainFrame {

    private val frame = JFrame("CarPark v3 - Dispenser")

    init {
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.isResizable = false
        frame.setSize(500, 400)
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }
}