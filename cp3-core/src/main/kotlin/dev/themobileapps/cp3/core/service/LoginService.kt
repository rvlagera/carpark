package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.UserAccess
import org.springframework.stereotype.Service

@Service
class LoginService(
    private val userAccessService: UserAccessService,
    private val terminalService: TerminalService,
    private val transactionShiftService: TransactionShiftService
) {

    fun validateUser(username: String?, password: String?): UserAccess? {
        var result: UserAccess? = null
        if (!username.isNullOrEmpty() && !password.isNullOrEmpty()) {
            val userAccess = userAccessService.getUserAccess(username)
            if (userAccess != null) {
                if (userAccess.password == password) {
                    result = userAccess
                }
            }
        }

        return result
    }

    fun validateCashier(terminalCode: String, username: String): Boolean {
        var result = false

        val userAccess = userAccessService.getUserAccess(username)
        val terminal = terminalService.getTerminal(terminalCode)
        if (terminal != null && userAccess != null) {
            if (terminal.transactionShift != null) {
                val transactionShift = transactionShiftService.getTransactionShift(terminal.transactionShift!!.id!!)
                if (transactionShift != null) {
                    if (transactionShift.cashier!!.id!! == userAccess.id!!) {
                        result = true
                    }
                }
            }
        }

        return result
    }

}