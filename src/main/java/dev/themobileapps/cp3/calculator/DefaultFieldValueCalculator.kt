package dev.themobileapps.cp3.calculator

import org.openxava.calculators.ICalculator

class DefaultFieldValueCalculator : ICalculator {

    val fieldName: String? = null

    override fun calculate(): Any? {
        var key: String?
        var value: String?

        return when (fieldName) {
            "Rate.startDay" -> {
                key = "Default Rate Start Day"
                null
            }
            else -> null
        }
    }
}