package dev.themobileapps.cp.calculator

import dev.themobileapps.cp.enums.DayOfWeek
import dev.themobileapps.cp.enums.TerminalStatus
import dev.themobileapps.cp.enums.TerminalType
import dev.themobileapps.cp.enums.UserType
import dev.themobileapps.cp.service.SystemParameterService
import org.openxava.calculators.ICalculator

class DefaultFieldValueCalculator : ICalculator {

    var fieldName: String? = null

    override fun calculate(): Any? {
        var key: String?
        var value: String?

        return when (fieldName) {
            "Rate.startDay" -> {
                key = "Default Rate Start Day"
                value = SystemParameterService.getParameterValue(key)
                if (value != null) {
                    DayOfWeek.valueOf(value)
                } else {
                    null
                }
            }
            "Rate.endDay" -> {
                key = "Default Rate End Day"
                value = SystemParameterService.getParameterValue(key)
                if (value != null) {
                    DayOfWeek.valueOf(value)
                } else {
                    null
                }
            }
            "Terminal.terminalType" -> {
                key = "Default Terminal Type"
                value = SystemParameterService.getParameterValue(key)
                if (value != null) {
                    TerminalType.valueOf(value)
                } else {
                    null
                }
            }
            "Terminal.status" -> {
                key = "Default Terminal Status"
                value = SystemParameterService.getParameterValue(key)
                if (value != null) {
                    TerminalStatus.valueOf(value)
                } else {
                    null
                }
            }
            "UserAccess.userType" -> {
                key = "Default User Type"
                value = SystemParameterService.getParameterValue(key)
                if (value != null) {
                    UserType.valueOf(value)
                } else {
                    null
                }
            }
            else -> null
        }
    }
}