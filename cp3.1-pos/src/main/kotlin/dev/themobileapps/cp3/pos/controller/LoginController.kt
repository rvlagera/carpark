package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.enums.UserType
import dev.themobileapps.cp3.core.service.LoginService
import dev.themobileapps.cp3.core.service.TerminalService
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.CashierView
import dev.themobileapps.cp3.pos.view.LoginView
import dev.themobileapps.cp3.pos.view.SupervisorView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import org.springframework.stereotype.Controller
import javax.swing.JOptionPane

@Controller
class LoginController(
    private val properties: AppProperties,
    private val loginService: LoginService,
    private val terminalService: TerminalService
) {

    fun process(view: LoginView) {
        val terminal = terminalService.getTerminal(properties.terminal)
        if (terminal != null) {
            if (terminal.posOperation!!) {

                val user = loginService.validateUser(view.txtUsername.text,
                    String(view.txtPassword.password))
                if (user != null) {
                    println("Username: ${user.username}, " +
                            "User Type: ${user.userType}")
                    properties.user = user.username ?: ""

                    when (user.userType!!) {
                        UserType.Supervisor -> {
                            CoroutineScope(Dispatchers.Swing).launch {
                                view.txtUsername.text = ""
                                view.txtPassword.text = ""
                                SupervisorView()
                                view.frame.dispose()
                            }
                        }
                        UserType.Cashier -> {
                            if (loginService.validateCashier(properties.terminal, user.username!!)) {
                                CoroutineScope(Dispatchers.Swing).launch {
                                    view.txtUsername.text = ""
                                    view.txtPassword.text = ""
                                    CashierView()
                                    view.frame.dispose()
                                }
                            } else {
                                println("Invalid Cashier in Shift or no Shift open...")
                                properties.user = ""
                                showLoginError(view, "Cashier is not assigned to the current open shift.")
                            }
                        }
                    }

                } else {
                    println("Invalid Username or Password...")
                    showLoginError(view, "Invalid username or password.")
                }

            } else {
                println("Terminal ${properties.terminal} is not a POS...")
                showLoginError(view, "Terminal ${properties.terminal} is not configured for POS operation.")
            }

        } else {
            println("Terminal ${properties.terminal} not found...")
            showLoginError(view, "Terminal ${properties.terminal} was not found.")
        }
    }

    private fun showLoginError(view: LoginView, message: String) {
        CoroutineScope(Dispatchers.Swing).launch {
            JOptionPane.showMessageDialog(
                view.frame,
                message,
                "Login Failed",
                JOptionPane.ERROR_MESSAGE
            )
        }
    }
}
