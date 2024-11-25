package dev.themobileapps.cp3.pos.service

import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.LoginView
import org.springframework.stereotype.Service
import java.io.IOException
import java.net.ServerSocket
import javax.swing.JOptionPane

@Service
class AppService(
    private val properties: AppProperties
) {
    private val singleInstancePort = 12345

    fun run() {
        try {
            ServerSocket(singleInstancePort)

            println(properties.toString())
            println("Starting POS...")

            LoginView()
        } catch (e: IOException) {
            println("Another instance is running...")
            JOptionPane.showMessageDialog(null, "POS application already running.", "Error", JOptionPane.ERROR_MESSAGE)
        }
    }
}