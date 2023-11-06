package dev.themobileapps.cp3.dispenser.view

import java.awt.Dimension
import javax.swing.JFrame

class MainFrame : JFrame() {

    init {
        this.title = "CarPark v3 - Dispenser"
        this.defaultCloseOperation = EXIT_ON_CLOSE
        this.isResizable = false
//        frame.setSize(800, 600)
//        frame.minimumSize = Dimension(800, 600)
//        frame.maximumSize = Dimension(1920, 1080)
        this.setSize(1366, 768)
//        frame.extendedState = JFrame.MAXIMIZED_BOTH
//        frame.isUndecorated = true
        this.setLocationRelativeTo(null)
        this.isVisible = true
    }
}