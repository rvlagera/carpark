package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.RetailTransactionDto
import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.model.RetailSnapshot
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.model.UserAccess
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

@Service
class PosService @Autowired constructor(
    val terminalService: TerminalService,
    val userAccessService: UserAccessService,
    val parkerTypeService: ParkerTypeService,
    val discountTypeService: DiscountTypeService,
    val transactionDayService: TransactionDayService,
    val transactionShiftService: TransactionShiftService,
    val retailTransactionService: RetailTransactionService,
    val retailSnapshotService: RetailSnapshotService
) {

    fun saveEntry(terminalCode: String, username: String, transactionReq: RetailTransactionDto): RetailTransactionDto? {
        var result: RetailTransactionDto? = null

        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        if (terminal != null && userAccess != null) {
            val parkerType = parkerTypeService.getParkerType(transactionReq.parkerType)
            val discountType = discountTypeService.getDiscountType(transactionReq.discountType)

            if (parkerType != null && discountType != null) {
                var cashier: UserAccess? = null
                if (transactionReq.cashierId != null) {
                    cashier = userAccessService.getUserAccess(transactionReq.cashierId)
                }
                var previousTransaction: RetailTransaction? = null
                if (transactionReq.previousTransactionId != null) {
                    previousTransaction = retailTransactionService.getRetailTransaction(transactionReq.previousTransactionId)
                }
                var snapshot: RetailSnapshot? = null
                if (transactionReq.retailSnapshotId != null) {
                    snapshot = retailSnapshotService.getRetailSnapshot(transactionReq.retailSnapshotId)
                }
                val transaction = RetailTransaction()
                transaction.terminal = terminal
                transaction.payUponEntry = transactionReq.payUponEntry
                transaction.timeOfEntry = transactionReq.timeOfEntry
                transaction.timeOfExit = transactionReq.timeOfExit
                transaction.timeOfPayment = transactionReq.timeOfPayment
                transaction.parkingDuration = transactionReq.parkingDuration
                transaction.cardUid = transactionReq.cardUid
                transaction.plateNo = transactionReq.plateNo
                transaction.parkerType = parkerType
                transaction.discountType = discountType
                transaction.discountName = transactionReq.discountName
                transaction.discountNo = transactionReq.discountNo
                transaction.notes = transactionReq.notes
                transaction.status = RetailTransactionStatus.Exited
                transaction.gracePeriod = transactionReq.gracePeriod
                transaction.complimentary = transactionReq.complimentary
                transaction.lostCard = transactionReq.lostCard
                transaction.subtotal = transactionReq.subtotal
                transaction.vatDiscount = transactionReq.vatDiscount
                transaction.discount = transactionReq.discount
                transaction.totalAmount = transactionReq.totalAmount
                transaction.vatSales = transactionReq.vatSales
                transaction.vat = transactionReq.vat
                transaction.vatExempt = transactionReq.vatExempt
                transaction.zeroRated = transactionReq.zeroRated
                transaction.orDate = transactionReq.orDate
                transaction.orNo = transactionReq.orNo
                transaction.transNo = transactionReq.transNo
                transaction.reprintNo = transactionReq.reprintNo
                transaction.cashier = cashier
                transaction.transactionDay = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
                transaction.transactionShift = transactionShiftService.getTransactionShift(terminal.transactionShift!!.id!!)
                transaction.previousTransaction = previousTransaction
                transaction.snapshot = snapshot
                val newTransaction = retailTransactionService.save(transaction)
                result = transactionReq.copy(
                    id = newTransaction.id
                )

            }

        }

        return result
    }

    fun saveAndPrint(terminalCode: String, username: String, transactionReq: RetailTransactionDto): RetailTransactionDto? {
        var result: RetailTransactionDto? = null

        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        if (terminal != null && userAccess != null) {
            val parkerType = parkerTypeService.getParkerType(transactionReq.parkerType)
            val discountType = discountTypeService.getDiscountType(transactionReq.discountType)
            if (parkerType != null && discountType != null) {
                var cashier: UserAccess? = null
                if (transactionReq.cashierId != null) {
                    cashier = userAccessService.getUserAccess(transactionReq.cashierId)
                }
                var previousTransaction: RetailTransaction? = null
                if (transactionReq.previousTransactionId != null) {
                    previousTransaction = retailTransactionService.getRetailTransaction(transactionReq.previousTransactionId)
                }
                var snapshot: RetailSnapshot? = null
                if (transactionReq.retailSnapshotId != null) {
                    snapshot = retailSnapshotService.getRetailSnapshot(transactionReq.retailSnapshotId)
                }

                val transNo = terminal.lastTransNo!! + 1
                val orDate = if (transactionReq.payUponEntry!!) transactionReq.timeOfEntry else transactionReq.timeOfExit
                val orNo = terminal.lastOrNo!! + 1
                val reprintNo = 0

                val transaction = RetailTransaction()
                transaction.terminal = terminal
                transaction.payUponEntry = transactionReq.payUponEntry
                transaction.timeOfEntry = transactionReq.timeOfEntry
                transaction.timeOfExit = transactionReq.timeOfExit
                transaction.timeOfPayment = transactionReq.timeOfPayment
                transaction.parkingDuration = transactionReq.parkingDuration
                transaction.cardUid = transactionReq.cardUid
                transaction.plateNo = transactionReq.plateNo
                transaction.parkerType = parkerType
                transaction.discountType = discountType
                transaction.discountName = transactionReq.discountName
                transaction.discountNo = transactionReq.discountNo
                transaction.notes = transactionReq.notes
                transaction.status = RetailTransactionStatus.Exited
                transaction.gracePeriod = transactionReq.gracePeriod
                transaction.complimentary = transactionReq.complimentary
                transaction.lostCard = transactionReq.lostCard
                transaction.subtotal = transactionReq.subtotal
                transaction.vatDiscount = transactionReq.vatDiscount
                transaction.discount = transactionReq.discount
                transaction.totalAmount = transactionReq.totalAmount
                transaction.vatSales = transactionReq.vatSales
                transaction.vat = transactionReq.vat
                transaction.vatExempt = transactionReq.vatExempt
                transaction.zeroRated = transactionReq.zeroRated
                transaction.orDate = orDate
                transaction.orNo = orNo
                transaction.transNo = transNo
                transaction.reprintNo = reprintNo
                transaction.cashier = cashier
                transaction.transactionDay = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
                transaction.transactionShift = transactionShiftService.getTransactionShift(terminal.transactionShift!!.id!!)
                transaction.previousTransaction = previousTransaction
                transaction.snapshot = snapshot
                val newTransaction = retailTransactionService.save(transaction)
                result = transactionReq.copy(
                    id = newTransaction.id,
                    orDate = orDate,
                    orNo = orNo,
                    transNo = transNo,
                    reprintNo = reprintNo
                )

                // update counters
                updateCounters(newTransaction)
                
                // print receipt
            }
        }

        return result
    }

    private fun updateCounters(newTransaction: RetailTransaction) {

    }

}