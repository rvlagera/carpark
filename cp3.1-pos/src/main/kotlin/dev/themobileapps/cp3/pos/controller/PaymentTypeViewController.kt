package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.service.PaymentTypeService
import dev.themobileapps.cp3.pos.config.AppProperties
import org.springframework.stereotype.Controller

@Controller
class PaymentTypeViewController(
    private val properties: AppProperties,
    private val paymentTypeService: PaymentTypeService
) {

    fun getPaymentTypeCodes(): Array<String> {
        val result = mutableListOf<String>()

        val parkerTypes = paymentTypeService.getAllPaymentTypeByDisplayOrder()
        for (parkerType in parkerTypes) {
            result.add(parkerType.code ?: "")
        }

        return  result.toTypedArray()
    }
}