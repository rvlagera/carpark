package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.dto.RetailTransactionDto
import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.service.*
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.service.CustomerDisplayService
import dev.themobileapps.cp3.pos.view.LostTicketView
import dev.themobileapps.cp3.pos.view.PaymentView
import dev.themobileapps.cp3.pos.view.OffsitePosView
import dev.themobileapps.cp3.pos.view.ParentPosView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.springframework.stereotype.Controller
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.*
import javax.swing.JOptionPane

@Controller
class LostTicketController(
    private val properties: AppProperties,
    private val retailTransactionService: RetailTransactionService,
    private val parkerTypeService: ParkerTypeService,
    private val computationService: ComputationService,
    private val posService: PosService,
    private val utilityService: UtilityService,
    private val customerDisplayService: CustomerDisplayService
) {

    var processing = false

    fun nextStage(view: LostTicketView, parentView: ParentPosView) {
        val confirm = JOptionPane.showConfirmDialog(view.frame, "Create Lost Ticket record (" +
                "${SimpleDateFormat("MM/dd/yyyy hh:mm a").format(view.txtTimeOfEntry.value as Date)})?",
            "Lost Ticket", JOptionPane.YES_NO_OPTION)
        if (confirm == JOptionPane.YES_OPTION) {
            parentView.transaction = null
            processing = true

            CoroutineScope(Dispatchers.Default).launch {
                // create entry record
                val timeOfEntry = LocalDateTime.ofInstant(Instant.ofEpochMilli(
                    (view.txtTimeOfEntry.value as Date).time), ZoneId.systemDefault())
                    .withSecond(0).withNano(0)
                val transactionReq = RetailTransactionDto().apply {
                    payUponEntry = false
                    this.timeOfEntry = timeOfEntry
                    // replace with id after saving
                    cardUid = utilityService.formatDate(utilityService.getNow(), "MM/dd HH:mm:ss")
                    parkingDuration = 0
                    status = (RetailTransactionStatus.Parked).toString()
                    gracePeriod = false
                    complimentary = false
                    lostTicket = true
                    subtotal = BigDecimal.ZERO
                    vatDiscount = BigDecimal.ZERO
                    discount = BigDecimal.ZERO
                    totalAmount = BigDecimal.ZERO
                    amountTendered = BigDecimal.ZERO
                    changeDue = BigDecimal.ZERO
                    transNo = 0
                    reprintNo = 0
                    vatSales = BigDecimal.ZERO
                    vat = BigDecimal.ZERO
                    vatExempt = BigDecimal.ZERO
                    zeroRated = BigDecimal.ZERO
                }
                val transaction = posService.saveEntry(properties.terminal, transactionReq)
                if (transaction != null) {
                    if (transaction.status == RetailTransactionStatus.Parked) {
                        // get parker type
                        val parkerType = parkerTypeService.getParkerType(transaction.parkerType!!.id!!)
                        if (parkerType != null) {
                            // compute amount due
                            val timeOfPayment = utilityService.getNow()
                            val parkingFee = try {
                                computationService.computeParkingFee(parkerType, transaction.timeOfEntry!!, timeOfPayment)
                            } catch (e: RateComputationException) {
                                // fail closed: cancel the just-created entry so no orphan Parked row remains
                                println("Cannot compute parking fee: ${e.message}")
                                posService.cancelTransaction(properties.terminal, properties.user, transaction)
                                JOptionPane.showConfirmDialog(view.frame, "Cannot compute parking fee. Please check the rate configuration.",
                                    "Lost Ticket", JOptionPane.DEFAULT_OPTION)
                                null
                            }
                            if (parkingFee != null && !parkingFee.gracePeriod) {
                                // update record
                                parentView.posInfo.transaction = transaction
                                parentView.posInfo.updateStatusIfCanceled = true

                                // go to next stage
                                view.frame.isEnabled = false
                                PaymentView(parentView)
                                parentView.frame.isEnabled = true
                                view.frame.dispose()

                            } else if (parkingFee != null) {
                                println("Within Grace Period of Parker Type ${parkerType.code}...")
                                JOptionPane.showConfirmDialog(view.frame, "Within Grace Period, no charges yet.",
                                    "Lost Ticket", JOptionPane.DEFAULT_OPTION)
                            }

                        } else {
                            println("ParkerType record (${transaction.parkerType!!.code!!}) not found...")
                            JOptionPane.showConfirmDialog(view.frame, "Error processing lost ticket.",
                                "Lost Ticket", JOptionPane.DEFAULT_OPTION)
                        }

                    } else {
                        println("Status of transaction (Card UID: ${transaction.cardUid}) is not Parked...")
                        JOptionPane.showConfirmDialog(view.frame, "Error processing lost ticket.",
                            "Lost Ticket", JOptionPane.DEFAULT_OPTION)
                    }

                } else {
                    println("Cannot create a Lost Ticket RetailTransaction...")
                    JOptionPane.showConfirmDialog(view.frame, "Error processing lost ticket.",
                        "Lost Ticket", JOptionPane.DEFAULT_OPTION)
                }

                view.txtTimeOfEntry.value = Date()

                processing = false
            }

        }

    }

    fun cancelTransaction(view: LostTicketView, parentView: ParentPosView) {
        parentView.posInfo.transaction = null
        parentView.posInfo.updateStatusIfCanceled = false
        parentView.frame.isEnabled = true
        view.frame.dispose()

        customerDisplayService.clearDisplay()
    }

    fun getNow(): LocalDateTime {
        return utilityService.getNow()
    }
}