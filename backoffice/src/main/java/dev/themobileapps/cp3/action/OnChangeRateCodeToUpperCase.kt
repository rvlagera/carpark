package dev.themobileapps.cp3.action

import org.openxava.actions.OnChangePropertyBaseAction

class OnChangeRateCodeToUpperCase : OnChangePropertyBaseAction() {
    override fun execute() {
        val rateCode: String? = newValue?.toString()
        if (!rateCode.isNullOrBlank()) {
            view.setValue("rateCode", rateCode.uppercase())
        }
    }
}