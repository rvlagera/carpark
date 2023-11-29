package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.service.ComputationService
import dev.themobileapps.cp3.core.service.ParkerTypeService
import dev.themobileapps.cp3.core.service.UtilityService
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.PaymentView
import dev.themobileapps.cp3.pos.view.TestPosView
import org.springframework.stereotype.Controller
import java.math.BigDecimal
import java.time.LocalDateTime

@Controller
class PaymentController(
    private val properties: AppProperties,
    private val parkerTypeService: ParkerTypeService,
    private val computationService: ComputationService,
    private val utilityService: UtilityService
) {

    fun computeParkingFee(view: PaymentView, parentView: TestPosView) {
        val transaction = parentView.posInfo.transaction

        if (transaction != null) {
            // get parker type
            val parkerType = parkerTypeService.getParkerType(transaction.parkerType!!.id!!)
            if (parkerType != null) {
                // compute amount due
                val timeOfPayment = LocalDateTime.now()
                val parkingFee =
                    computationService.computeParkingFee(
                        parkerType,
                        transaction.timeOfEntry!!,
                        timeOfPayment
                    )
                if (!parkingFee.gracePeriod) {
                    // update record
                    transaction.timeOfPayment = timeOfPayment
                    transaction.totalAmount = parkingFee.amount
                    transaction.parkingDuration = parkingFee.actualDuration
                    parentView.posInfo.transaction = transaction

                } else {
                    println("Within Grace Period of Parker Type ${parkerType.code}...")
                }
            } else {
                println("ParkerType record (${transaction.parkerType!!.code!!}) not found...")
            }
        } else {
            println("RetailTransaction record not found...")
        }

    }

    fun clearDisplay(view: PaymentView) {
        view.txtTimeOfEntry.text = ""
        view.txtParkingDuration.text = ""
        view.txtPlateNo.text = ""
        view.txtParkerType.text = ""
        view.txtLostCard.text = ""
        view.txtDiscountInfo.text = ""
        view.txtCustomerInfo.text = ""
        view.txtTotalAmount.value = 0.0
        view.txtAmountTendered.value = 0.0
        view.txtChangeDue.value = 0.0
    }

    fun updateDisplay(view: PaymentView, parentView: TestPosView) {
        val transaction = parentView.posInfo.transaction!!
        view.txtTimeOfEntry.text = utilityService.formatDate(transaction.timeOfEntry, "MM/dd/yyyy HH:mm")
        view.txtParkingDuration.text = utilityService.formatDuration(transaction.parkingDuration)
        if (view.txtPlateNo.text.isBlank()) {
            view.txtPlateNo.text = transaction.plateNo
        }
        view.txtParkerType.text = parkerTypeService.getParkerType(transaction.parkerType!!.id!!)!!.code ?: ""
        view.txtLostCard.text = if (transaction.lostCard!!) "Yes" else "No"
        view.txtDiscountInfo.text = getDiscountInfo(transaction)
        view.txtCustomerInfo.text = getCustomerInfo(transaction)
        view.txtTotalAmount.value = transaction.totalAmount
        recomputeChangeDue(view)
    }

    fun getDiscountInfo(transaction: RetailTransaction): String {
        var result = ""

        return result
    }

    fun getCustomerInfo(transaction: RetailTransaction): String {
        var result = ""

        return result
    }

    fun recomputeChangeDue(view: PaymentView) {
        println(BigDecimal(view.txtAmountTendered.value.toString()))
        println(BigDecimal.ZERO)
        if (BigDecimal(view.txtAmountTendered.value.toString()) > BigDecimal.ZERO) {
            view.txtChangeDue.value = BigDecimal(view.txtAmountTendered.value.toString()) -
                    BigDecimal(view.txtTotalAmount.value.toString())
        }
    }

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