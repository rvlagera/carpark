package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.RetailTransactionDto
import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.repository.RetailTransactionRepository
import org.springframework.stereotype.Service
import java.security.MessageDigest

@Service
class DispenserService(
    private val terminalService: TerminalService,
    private val parkerTypeService: ParkerTypeService,
    private val discountTypeService: DiscountTypeService,
    private val transactionDayService: TransactionDayService,
    private val transactionShiftService: TransactionShiftService,
    private val retailTransactionService: RetailTransactionService,
    private val systemParameterService: SystemParameterService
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
                    lostCard = transactionReq.lostCard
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
                    transNo = transactionReq.transNo
                    reprintNo = transactionReq.reprintNo
                    cashier = null
                    transactionDay = null //transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
                    transactionShift = null //transactionShiftService.getTransactionShift(terminal.transactionShift!!.id!!)
                    previousTransaction = null
                    snapshot = null
                }
                val newTransaction = retailTransactionService.save(transaction)

                // update card uid
                newTransaction.cardUid = ("0".repeat(8) + newTransaction.id!!.toString(16)).takeLast(8)
                retailTransactionService.save(newTransaction)
                result = transactionReq.copy(
                    id = newTransaction.id,
                    cardUid = newTransaction.cardUid
                )

            }
        }

        return result
    }

    fun getQrValidationCode(baseSeed: String, initial: Byte, content: String?): String {
        var result = ""
        if (content != null) {
            // get parity
            val parity = content.toByteArray().map { byte -> byte.toUByte().toInt() }
                .fold(initial.toUByte().toInt()) { acc, element -> acc xor element }
            // parity to base seed
            val seed = baseSeed + ("00" + parity.toString(16).uppercase()).takeLast(2)
            val md = MessageDigest.getInstance("MD5")
            md.update(seed.toByteArray())
            val digest = md.digest()
            for (b in digest) {
                result += String.format("%02X", b)
            }
            result = result.uppercase()
        }
        return result
    }

    fun isValidQrCode( initial: Byte, content: String?): Boolean {
        var result = false
        if (content != null) {
            // get validation code
            val lastPos = content.lastIndexOf("|")
            val validationCode = content.substring(lastPos + 1)
            val toValidate = content.substring(0, lastPos)
            val firstPos = toValidate.indexOf("|")
            val baseSeed = toValidate.substring(0, firstPos)

            // get parity
            val parity = toValidate.toByteArray().map { byte -> byte.toUByte().toInt() }
                .fold(initial.toUByte().toInt()) { acc, element -> acc xor element }
            // parity to base seed
            val seed = baseSeed + ("00" + parity.toString(16).uppercase()).takeLast(2)
            val md = MessageDigest.getInstance("MD5")
            md.update(seed.toByteArray())
            val digest = md.digest()
            var digestHex = ""
            for (b in digest) {
                digestHex += String.format("%02X", b)
            }
            if (validationCode == digestHex.takeLast(validationCode.length)) {
                result = true
            }
        }
        return result
    }

}