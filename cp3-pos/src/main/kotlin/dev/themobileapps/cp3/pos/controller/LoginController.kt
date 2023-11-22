package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.enums.UserType
import dev.themobileapps.cp3.core.service.LoginService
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
    private val loginService: LoginService
) {

    fun process(view: LoginView) {
        val userAccess = loginService.validate(view.txtUsername.text,
            String(view.txtPassword.password))
        if (userAccess != null) {
            println("Username: ${userAccess.username}, " +
                    "User Type: ${userAccess.userType}")
            properties.user = userAccess.username ?: ""

            when (userAccess.userType!!) {
                UserType.Supervisor -> {
                    CoroutineScope(Dispatchers.Swing).launch {
                        view.txtUsername.text = ""
                        view.txtPassword.text = ""
                        SupervisorView()
                        view.frame.dispose()
                    }
                }
                UserType.Cashier -> {
                    CoroutineScope(Dispatchers.Swing).launch {
                        view.txtUsername.text = ""
                        view.txtPassword.text = ""
                        CashierView()
                        view.frame.dispose()
                    }
                }
            }

        } else {
            println("Invalid Username or Password")
        }
    }
}