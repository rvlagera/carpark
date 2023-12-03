package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.RetailTransactionDto
import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.enums.TerminalType
import dev.themobileapps.cp3.core.model.RetailSnapshot
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.model.UserAccess
import org.springframework.stereotype.Service

@Service
class PosService(
    private val terminalService: TerminalService,
    private val userAccessService: UserAccessService,
    private val parkerTypeService: ParkerTypeService,
    private val discountTypeService: DiscountTypeService,
    private val transactionDayService: TransactionDayService,
    private val transactionShiftService: TransactionShiftService,
    private val retailTransactionService: RetailTransactionService,
    private val retailSnapshotService: RetailSnapshotService
) {

    fun savePayment(terminalCode: String, username: String, transactionReq: RetailTransactionDto): RetailTransactionDto? {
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
                transaction.entryTerminal = transactionReq.entryTerminal
                transaction.paymentTerminal = terminal
                transaction.exitTerminal = transactionReq.exitTerminal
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
                transaction.lostTicket = transactionReq.lostTicket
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

    fun updatePayment(terminalCode: String, username: String, transaction: RetailTransaction): RetailTransaction? {
        var result: RetailTransaction? = null

        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        if (terminal != null && userAccess != null) {
            val transNo = terminal.lastTransNo!! + 1
            val orDate = if (transaction.payUponEntry!!) transaction.timeOfEntry else transaction.timeOfPayment
            val orNo = terminal.lastOrNo!! + 1
            val reprintNo = 0

            transaction.paymentTerminal = terminal
            transaction.orDate = orDate
            transaction.orNo = orNo
            transaction.transNo = transNo
            transaction.reprintNo = reprintNo

            // check if exit terminal
            if (terminal.terminalType == TerminalType.Exit) {
                transaction.exitTerminal = terminal
                transaction.timeOfExit = transaction.timeOfPayment
                transaction.status = RetailTransactionStatus.Exited
            }

            val newTransaction = retailTransactionService.save(transaction)
            result = newTransaction

            // update terminal
            terminal.lastTransNo = transNo
            terminal.lastOrNo = orNo
            terminalService.save(terminal)

            // update counters
            updateCounters(newTransaction)

        }

        return result
    }

    private fun updateCounters(newTransaction: RetailTransaction) {

    }

}