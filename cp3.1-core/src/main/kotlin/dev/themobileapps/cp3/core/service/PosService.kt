package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.RetailTransactionDto
import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.enums.TerminalType
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.model.UserAccess
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class PosService(
    private val terminalService: TerminalService,
    private val userAccessService: UserAccessService,
    private val parkerTypeService: ParkerTypeService,
    private val discountTypeService: DiscountTypeService,
    private val paymentTypeService: PaymentTypeService,
    private val transactionDayService: TransactionDayService,
    private val transactionShiftService: TransactionShiftService,
    private val retailTransactionService: RetailTransactionService,
    private val posTransactionService: PosTransactionService,
    private val systemParameterService: SystemParameterService,
    private val utilityService: UtilityService
) {

    fun saveEntry(terminalCode: String, transactionReq: RetailTransactionDto): RetailTransaction? {
        var result: RetailTransaction? = null

        val terminal = terminalService.getTerminal(terminalCode)
        if (terminal != null) {
            val parkerType = parkerTypeService.getParkerType(transactionReq.parkerType ?:
                systemParameterService.getParameterValue("Default Retail Parker Type"))
            val discountType = discountTypeService.getDiscountType(
                systemParameterService.getParameterValue("Default Discount Type"))
            val paymentType = paymentTypeService.getPaymentType(
                systemParameterService.getParameterValue("Default Payment Type"))

            if (parkerType != null && discountType != null) {
                val transaction = RetailTransaction().apply {
                    entryTerminal = terminal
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
                    lostTicket = transactionReq.lostTicket
                    subtotal = transactionReq.subtotal
                    vatDiscount = transactionReq.vatDiscount
                    discount = transactionReq.discount
                    totalAmount = transactionReq.totalAmount
                    amountTendered = transactionReq.amountTendered
                    changeDue = transactionReq.changeDue
                    vatSales = transactionReq.vatSales
                    vat = transactionReq.vat
                    vatExempt = transactionReq.vatExempt
                    zeroRated = transactionReq.zeroRated
                    orDate = transactionReq.orDate
                    orNo = transactionReq.orNo
                    this.paymentType = paymentType
                    transNo = transactionReq.transNo
                    reprintNo = transactionReq.reprintNo
                    cashier = null
                    transactionDay = null
                    transactionShift = null
                    previousTransaction = null
                    snapshot = null
                }
                val newTransaction = retailTransactionService.save(transaction)

                // update card uid
                newTransaction.cardUid = ("0".repeat(8) + newTransaction.id!!.toString(16)).takeLast(8)
                retailTransactionService.save(newTransaction)
                result = newTransaction

            }
        }

        return result
    }

    fun createPayment(terminalCode: String, username: String, transactionReq: RetailTransactionDto): RetailTransaction? {
        var result: RetailTransaction? = null

        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        if (terminal != null && userAccess != null) {
            val parkerType = parkerTypeService.getParkerType(transactionReq.parkerType)
            val discountType = discountTypeService.getDiscountType(transactionReq.discountType)
            val paymentType = paymentTypeService.getPaymentType(transactionReq.paymentType)
            if (parkerType != null && discountType != null) {
                var cashier: UserAccess? = null
                if (transactionReq.cashierId != null) {
                    cashier = userAccessService.getUserAccess(transactionReq.cashierId)
                }
                var previousTransaction: RetailTransaction? = null
                if (transactionReq.previousTransactionId != null) {
                    previousTransaction = retailTransactionService.getRetailTransaction(transactionReq.previousTransactionId)
                }

                val transNo = terminal.lastTransNo!! + 1
                val orDate = if (transactionReq.payUponEntry!!) transactionReq.timeOfEntry else transactionReq.timeOfExit
                val orNo = terminal.lastOrNo!! + 1
                val reprintNo = 0

                val transaction = RetailTransaction().apply {
                    entryTerminal = transactionReq.entryTerminal
                    paymentTerminal = terminal
                    exitTerminal = transactionReq.exitTerminal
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
                    status = RetailTransactionStatus.Exited
                    gracePeriod = transactionReq.gracePeriod
                    complimentary = transactionReq.complimentary
                    lostTicket = transactionReq.lostTicket
                    subtotal = transactionReq.subtotal
                    vatDiscount = transactionReq.vatDiscount
                    discount = transactionReq.discount
                    totalAmount = transactionReq.totalAmount
                    vatSales = transactionReq.vatSales
                    vat = transactionReq.vat
                    vatExempt = transactionReq.vatExempt
                    zeroRated = transactionReq.zeroRated
                    this.orDate = orDate
                    this.orNo = orNo
                    this.paymentType = paymentType
                    this.transNo = transNo
                    this.reprintNo = reprintNo
                    this.cashier = cashier
                    transactionDay = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
                    transactionShift = transactionShiftService.getTransactionShift(terminal.transactionShift!!.id!!)
                    previousTransaction = previousTransaction
                    snapshot = null
                }

                val newTransaction = retailTransactionService.save(transaction)
                result = newTransaction

                // update terminal
                terminal.lastTransNo = transNo
                terminal.lastOrNo = orNo
                terminalService.save(terminal)

                // update counters
                posTransactionService.updateCounters(newTransaction)

            }
        }

        return result
    }

    fun updatePayment(terminalCode: String, username: String, transaction: RetailTransaction) {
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
            transaction.transactionShift = terminal.transactionShift
            transaction.transactionDay = terminal.transactionDay

            // check if exit terminal
            if (terminal.terminalType == TerminalType.Exit) {
                transaction.exitTerminal = terminal
                transaction.timeOfExit = transaction.timeOfPayment
                transaction.status = RetailTransactionStatus.Exited
            }

            retailTransactionService.save(transaction)

            // update terminal
            terminal.lastTransNo = transNo
            terminal.lastOrNo = orNo
            terminalService.save(terminal)

            // update counters
            posTransactionService.updateCounters(transaction)

        }

    }

    fun updateGracePeriod(terminalCode: String, username: String, transaction: RetailTransaction) {
        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        if (terminal != null && userAccess != null) {
            // check if exit terminal
            if (terminal.terminalType == TerminalType.Exit) {
                transaction.exitTerminal = terminal
                transaction.timeOfExit = utilityService.getNow().withSecond(0).withNano(0)
                transaction.status = RetailTransactionStatus.Exited
            }

            retailTransactionService.save(transaction)
        }

    }

    fun updatePreviousTransaction(terminalCode: String, username: String, transaction: RetailTransaction) {
        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        if (terminal != null && userAccess != null) {
            // update previous transaction
            if (transaction.previousTransaction != null) {
                val prevTransaction = retailTransactionService.getRetailTransaction(transaction.previousTransaction!!.id!!)
                if (prevTransaction != null) {
                    prevTransaction.timeOfExit = transaction.timeOfPayment
                    prevTransaction.status = RetailTransactionStatus.Exited
                    prevTransaction.exitTerminal = terminal
                    retailTransactionService.save(prevTransaction)
                }
            }
        }
    }

    fun cancelTransaction(terminalCode: String, username: String, transaction: RetailTransaction) {
        transaction.status = RetailTransactionStatus.Canceled
        retailTransactionService.save(transaction)
    }

    fun updateTransaction(terminalCode: String, username: String, transaction: RetailTransaction) {
        retailTransactionService.save(transaction)
    }

//    fun getExitGracePeriod(transaction: RetailTransaction): Int {
//        var result = 0
//
//        val parkerType = parkerTypeService.getParkerType(transaction.parkerType!!.id)
//        if (parkerType != null) {
//            result = parkerType.gracePeriod!!
//        }
//
//        return result
//    }
}