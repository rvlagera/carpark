package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.PaymentView
import dev.themobileapps.cp3.pos.view.TestPosView
import org.springframework.stereotype.Controller

@Controller
class PaymentController(
    private val properties: AppProperties
) {

    fun btnHelpAction(view: PaymentView) {

    }

    fun btnCarAction(view: PaymentView, parentView: TestPosView) {

    }

    fun btnMotorcycleAction(view: PaymentView, parentView: TestPosView) {

    }

    fun btnDeliveryAction(view: PaymentView, parentView: TestPosView) {

    }

    fun btnReservedAction(view: PaymentView, parentView: TestPosView) {

    }

    fun btnLostCardAction(view: PaymentView, parentView: TestPosView) {

    }

    fun btnDiscountInfoAction(view: PaymentView, parentView: TestPosView) {

    }

    fun btnCustomerInfoAction(view: PaymentView, parentView: TestPosView) {

    }



    fun saveAndPrint(view: PaymentView) {

    }
}