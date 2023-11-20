package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.RetailTransactionDto
import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.repository.RetailTransactionRepository
import org.springframework.stereotype.Service

@Service
class DispenserService(
    val terminalService: TerminalService,
    val parkerTypeService: ParkerTypeService,
    val discountTypeService: DiscountTypeService,
    val transactionDayService: TransactionDayService,
    val transactionShiftService: TransactionShiftService,
    val retailTransactionService: RetailTransactionService,
    val systemParameterService: SystemParameterService, private val retailTransactionRepository: RetailTransactionRepository
) {

    fun saveEntry(terminalCode: String, transactionReq: RetailTransactionDto): RetailTransactionDto {
        var result = RetailTransactionDto()

        val terminal = terminalService.getTerminal(terminalCode)
        if (terminal != null) {
            val parkerType = parkerTypeService.getParkerType(
                systemParameterService.getParameterValue("Default Retail Parker Type"))
            val discountType = discountTypeService.getDiscountType(
                systemParameterService.getParameterValue("Default Discount Type"))

            if (parkerType != null && discountType != null) {
//                var previousTransaction: RetailTransaction? = null
//                if (transactionReq.previousTransactionId != null) {
//                    previousTransaction = retailTransactionService.getRetailTransaction(transactionReq.previousTransactionId)
//                }
//                var snapshot: RetailSnapshot? = null
//                if (transactionReq.retailSnapshotId != null) {
//                    snapshot = retailSnapshotService.getRetailSnapshot(transactionReq.retailSnapshotId)
//                }
                val transaction = RetailTransaction().apply {
                    this.terminal = terminal
                    payUponEntry = transactionReq.payUponEntry
                    timeOfEntry = transactionReq.timeOfEntry
                    timeOfExit = transactionReq.timeOfExit
                    timeOfPayment = transactionReq.timeOfPayment
                    parkingDuration = transactionReq.parkingDuration
                    cardUid = transactionReq.cardUid
                    plateNo = transactionReq.plateNo
                    this.parkerType = parkerType
                    this.discountType = discountType
                    discountName = transactionReq.discountName
                    discountNo = transactionReq.discountNo
                    notes = transactionReq.notes
                    status = RetailTransactionStatus.valueOf(transactionReq.status ?: "")
                    gracePeriod = transactionReq.gracePeriod
                    complimentary = transactionReq.complimentary
                    lostCard = transactionReq.lostCard
                    subtotal = transactionReq.subtotal
                    vatDiscount = transactionReq.vatDiscount
                    discount = transactionReq.discount
                    totalAmount = transactionReq.totalAmount
                    vatSales = transactionReq.vatSales
                    vat = transactionReq.vat
                    vatExempt = transactionReq.vatExempt
                    zeroRated = transactionReq.zeroRated
                    orDate = transactionReq.orDate
                    orNo = transactionReq.orNo
                    transNo = transactionReq.transNo
                    reprintNo = transactionReq.reprintNo
                    cashier = null
                    transactionDay = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
                    transactionShift = transactionShiftService.getTransactionShift(terminal.transactionShift!!.id!!)
                    previousTransaction = null
                    snapshot = null
                }
                val newTransaction = retailTransactionService.save(transaction)

                // update card uid
                newTransaction.cardUid = ("0".repeat(8) + newTransaction.id!!.toString(16)).takeLast(8)
                retailTransactionRepository.save(newTransaction)
                result = transactionReq.copy(
                    id = newTransaction.id,
                    cardUid = newTransaction.cardUid
                )

            }
        }

        return result
    }

}