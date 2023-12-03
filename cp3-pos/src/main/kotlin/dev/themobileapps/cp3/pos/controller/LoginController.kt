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
                            }
                        }
                    }

                } else {
                    println("Invalid Username or Password...")
                }

            } else {
                println("Terminal ${properties.terminal} is not a POS...")
            }

        } else {
            println("Terminal ${properties.terminal} not found...")
        }
    }
}