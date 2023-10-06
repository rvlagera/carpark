package dev.themobileapps.cp3.calculator

import dev.themobileapps.cp3.enums.DayOfWeek
import dev.themobileapps.cp3.enums.TerminalStatus
import dev.themobileapps.cp3.service.SystemParameterService
import org.openxava.calculators.ICalculator

class DefaultFieldValueCalculator : ICalculator {

    val fieldName: String? = null

    override fun calculate(): Any? {
        var key: String?
        var value: String?

        return when (fieldName) {
            "Rate.startDay" -> {
                key = "Default Rate Start Day"
                value = SystemParameterService().getParameterValue(key)
                if (value != null) {
                    DayOfWeek.valueOf(value)
                } else {
                    null
                }
            }
            "Rate.endDay" -> {
                key = "Default Rate End Day"
                value = SystemParameterService().getParameterValue(key)
                if (value != null) {
                    DayOfWeek.valueOf(value)
                } else {
                    null
                }
            }
            "Terminal.status" -> {
                key = "Default Terminal Status"
                value = SystemParameterService().getParameterValue(key)
                if (value != null) {
                    TerminalStatus.valueOf(value)
                } else {
                    null
                }
            }
            else -> null
        }
    }
}