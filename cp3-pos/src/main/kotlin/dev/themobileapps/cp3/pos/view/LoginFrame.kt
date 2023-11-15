package dev.themobileapps.cp3.pos.view

import com.formdev.flatlaf.FlatClientProperties
import dev.themobileapps.cp3.core.enums.UserType
import dev.themobileapps.cp3.core.service.LoginService
import dev.themobileapps.cp3.pos.config.AppProperties
import net.miginfocom.swing.MigLayout
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Controller
import javax.swing.*

@Controller
class LoginFrame(
    val properties: AppProperties,
    val loginService: LoginService,
    val supervisorFrame: SupervisorFrame,
    val cashierFrame: CashierFrame
) {

    private val frame = JFrame("CarPark v3 - POS")
    private val panel = JPanel()
    private val txtUsername = JTextField()
    private val txtPassword = JPasswordField()
    private val btnLogin = JButton("Login")

    init {
//        frame.size = Dimension(350, 350)
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.isResizable = false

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
        txtPassword.putClientProperty(
            FlatClientProperties.STYLE, "" +
                "showRevealButton:true")
        btnLogin.putClientProperty(
            FlatClientProperties.STYLE, "" +
                "[light]background:darken(@background,10%);" +
                "[dark]background:lighten(@background,10%);")
        btnLogin.addActionListener {
            val userAccess = loginService.validate(txtUsername.text,
                String(txtPassword.password))
            if (userAccess != null) {
                println("Username: ${userAccess.username}, " +
                        "Password: [${userAccess.password}], " +
                        "User Type: ${userAccess.userType}")
                properties.user = userAccess.username ?: ""

                when (userAccess.userType!!) {
                    UserType.Supervisor -> {
                        txtUsername.text = ""
                        txtPassword.text = ""
                        frame.isVisible = false
                        supervisorFrame.setVisible()
                    }
                    UserType.Cashier -> {
                        txtUsername.text = ""
                        txtPassword.text = ""
                        frame.isVisible = false
                        cashierFrame.setVisible()
                    }
                }

            } else {
                println("Invalid Username or Password")
            }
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

    }

    fun setVisible() {
        frame.isVisible = true
    }

    fun dispose() {
        frame.dispose()
    }
}