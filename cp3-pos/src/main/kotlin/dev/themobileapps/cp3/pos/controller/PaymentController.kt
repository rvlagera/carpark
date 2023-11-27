package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.PaymentView
import org.springframework.stereotype.Controller

@Controller
class PaymentController(
    private val properties: AppProperties
) {

    fun saveAndPrint(view: PaymentView) {

    }
}