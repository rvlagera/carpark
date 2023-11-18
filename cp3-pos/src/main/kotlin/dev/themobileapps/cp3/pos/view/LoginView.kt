package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.controller.LoginController
import dev.themobileapps.cp3.pos.service.ApplicationContextProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import net.miginfocom.swing.MigLayout
import javax.swing.*

class LoginView() {

    lateinit var frame: JFrame
    lateinit var panel: JPanel
    lateinit var txtUsername: JTextField
    lateinit var txtPassword: JPasswordField
    lateinit var btnLogin: JButton

    private val properties = ApplicationContextProvider.getBean("appProperties") as AppProperties
    private val controller = ApplicationContextProvider.getBean("loginController") as LoginController

    init {
        CoroutineScope(Dispatchers.Swing).launch {
            println(Thread.currentThread().name)

            frame = JFrame()
            frame.title = properties.appTitle
//        frame.size = Dimension(350, 350)
            frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
            frame.isResizable = false

            panel = JPanel()
            panel.layout = MigLayout("wrap,fillx,insets 25 45 40 45", "fill,250:280")

            panel.putClientProperty(
                FlatClientProperties.STYLE, "" +
                        "arc:20;" +
                        "[light]background:darken(@background,3%);" +
                        "[dark]background:lighten(@background,3%);")

            val lblTitle = JLabel("Welcome back!")
            val description = JLabel("Please sign in to access your account")
            lblTitle.putClientProperty(
                FlatClientProperties.STYLE, "" +
                        "font:bold +10")

            txtUsername = JTextField()

            txtPassword = JPasswordField()
            txtPassword.putClientProperty(
                FlatClientProperties.STYLE, "" +
                        "showRevealButton:true")

            btnLogin = JButton("Login")
            btnLogin.putClientProperty(
                FlatClientProperties.STYLE, "" +
                        "[light]background:darken(@background,10%);" +
                        "[dark]background:lighten(@background,10%);")
            btnLogin.addActionListener {
                controller.process(this@LoginView)

            }

            txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your username or email")
            txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your password")

            description.putClientProperty(
                FlatClientProperties.STYLE, "" +
                        "[light]background:darken(@background,30%);" +
                        "[dark]background:lighten(@background,30%);")

            panel.add(lblTitle)
            panel.add(description)
            panel.add(JLabel("Username"), "gapy 8")
            panel.add(txtUsername)
            panel.add(JLabel("Password"), "gapy 8")
            panel.add(txtPassword)
            panel.add(btnLogin, "gapy 25")

            frame.add(panel)
            frame.pack()
            frame.setLocationRelativeTo(null)
            frame.isVisible = true
        }

    }

    fun setVisible() {
        frame.isVisible = true
    }

    fun dispose() {
        frame.dispose()
    }
}