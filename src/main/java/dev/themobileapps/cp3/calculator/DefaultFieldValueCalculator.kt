package dev.themobileapps.cp3.calculator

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
                SystemParameterService().getParameterValue(key)
            }
            "Rate.endDay" -> {
                key = "Default Rate End Day"
                SystemParameterService().getParameterValue(key)
            }
            else -> null
        }
    }
}