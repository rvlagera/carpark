package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.service.ComputationService
import dev.themobileapps.cp3.core.service.ParkerTypeService
import dev.themobileapps.cp3.core.service.QrCodeService
import dev.themobileapps.cp3.core.service.RetailTransactionService
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.LostTicketView
import dev.themobileapps.cp3.pos.view.SnapshotView
import dev.themobileapps.cp3.pos.view.TestPosView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.springframework.stereotype.Controller
import java.time.LocalDateTime
import javax.swing.JOptionPane

@Controller
class LostTicketController(
    private val properties: AppProperties,
    private val qrCodeService: QrCodeService,
    private val retailTransactionService: RetailTransactionService,
    private val parkerTypeService: ParkerTypeService,
    private val computationService: ComputationService,
) {

    var processing = false

    fun nextStage(view: LostTicketView, parentView: TestPosView) {
        parentView.transaction = null
        processing = true

        CoroutineScope(Dispatchers.Default).launch {
            val transactionId = ("0".repeat(8) + view.txtCardUid.text).takeLast(8).toInt(16)
            val transaction = retailTransactionService.getRetailTransaction(transactionId)
            if (transaction != null) {
                if (transaction.status == RetailTransactionStatus.Parked) {
                    // get parker type
                    val parkerType = parkerTypeService.getParkerType(transaction.parkerType!!.id!!)
                    if (parkerType != null) {
                        // compute amount due
                        val timeOfPayment = LocalDateTime.now()
                        val parkingFee =
                            computationService.computeParkingFee(parkerType, transaction.timeOfEntry!!, timeOfPayment)
                        if (!parkingFee.gracePeriod) {
                            // update record
                            parentView.posInfo.transaction = transaction

                            // go to next stage
                            view.frame.isEnabled = false
                            view.lblHeader.text = "Please wait, retrieving snapshot..."
                            SnapshotView(parentView)
                            parentView.frame.isEnabled = true
                            view.frame.dispose()

                        } else {
                            println("Within Grace Period of Parker Type ${parkerType.code}...")
                            JOptionPane.showConfirmDialog(view.frame, "Within Grace Period, no charges yet.",
                                "POS", JOptionPane.DEFAULT_OPTION)
                        }

                    } else {
                        println("ParkerType record (${transaction.parkerType!!.code!!}) not found...")
                    }

                } else {
                    println("Status of transaction (Card UID: ${transaction.cardUid}) is not Parked...")
                }

            } else {
                println("RetailTransaction record (${transactionId}) not found...")
            }

            view.txtCardUid.text = ""
            processing = false
        }

    }

}