package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.service.ComputationService
import dev.themobileapps.cp3.core.service.ParkerTypeService
import dev.themobileapps.cp3.core.service.UtilityService
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.PaymentView
import dev.themobileapps.cp3.pos.view.TestPosView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.springframework.stereotype.Controller
import java.math.BigDecimal
import java.time.LocalDateTime
import javax.swing.JOptionPane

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
                    if (transaction.lostTicket!!) {
                        transaction.totalAmount = transaction.totalAmount!! + parkerType.lostTicketFee!!
                    }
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
        view.txtLostTicket.text = ""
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
        view.txtLostTicket.text = if (transaction.lostTicket!!) "Yes" else "No"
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
        if (BigDecimal(view.txtAmountTendered.value.toString()) > BigDecimal.ZERO) {
            view.txtChangeDue.value = BigDecimal(view.txtAmountTendered.value.toString()) -
                    BigDecimal(view.txtTotalAmount.value.toString())
        }
    }

    fun btnHelpAction(view: PaymentView) {
        val message = """
            F1 - Help
            F2 - Car
            F3 - Motorcycle
            F4 - Delivery
            F5 - <Reserved>
            F6 - Toggle Lost Ticket
            F7 - Update Discount Info
            F8 - Update Customer Info
        """.trimIndent()
        val confirm = JOptionPane.showConfirmDialog(view.frame, message,
            "Open Cashier Shift", JOptionPane.DEFAULT_OPTION)
    }

    fun btnCarAction(view: PaymentView, parentView: TestPosView) {
        CoroutineScope(Dispatchers.Default).launch {
            val parkerType = parkerTypeService.getParkerType("CAR")
            if (parkerType != null && parentView.posInfo.transaction != null) {
                parentView.posInfo.transaction!!.parkerType = parkerType
                computeParkingFee(view, parentView)
                updateDisplay(view, parentView)
            }
        }
    }

    fun btnMotorcycleAction(view: PaymentView, parentView: TestPosView) {
        CoroutineScope(Dispatchers.Default).launch {
            val parkerType = parkerTypeService.getParkerType("MOTORCYCLE")
            if (parkerType != null && parentView.posInfo.transaction != null) {
                parentView.posInfo.transaction!!.parkerType = parkerType
                computeParkingFee(view, parentView)
                updateDisplay(view, parentView)
            }
        }
    }

    fun btnDeliveryAction(view: PaymentView, parentView: TestPosView) {
        CoroutineScope(Dispatchers.Default).launch {
            val parkerType = parkerTypeService.getParkerType("DELIVERY")
            if (parkerType != null && parentView.posInfo.transaction != null) {
                parentView.posInfo.transaction!!.parkerType = parkerType
                computeParkingFee(view, parentView)
                updateDisplay(view, parentView)
            }
        }
    }

    fun btnReservedAction(view: PaymentView, parentView: TestPosView) {

    }

    fun btnLostTicketAction(view: PaymentView, parentView: TestPosView) {
        parentView.posInfo.transaction!!.lostTicket = !parentView.posInfo.transaction!!.lostTicket!!
        computeParkingFee(view, parentView)
        updateDisplay(view, parentView)
    }

    fun btnDiscountInfoAction(view: PaymentView, parentView: TestPosView) {

    }

    fun btnCustomerInfoAction(view: PaymentView, parentView: TestPosView) {

    }



    fun saveAndPrint(view: PaymentView) {

    }
}