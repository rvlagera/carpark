package dev.themobileapps.cp3.pos.service

import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.LoginView
import org.springframework.stereotype.Service
import javax.swing.JOptionPane

@Service
class AppService(
    private val properties: AppProperties
) {

    fun run() {
        val instance = SingleInstanceService.getInstance()
        if (instance == null) {
            println("Another instance is running...")
            JOptionPane.showMessageDialog(null, "POS application already running.", "Error", JOptionPane.ERROR_MESSAGE)
            return
        }

        println(properties.toString())
        println("Starting POS...")

        println()
        LoginView()
    }

}