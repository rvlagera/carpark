package dev.themobileapps.cp3.core.dto

import dev.themobileapps.cp3.core.model.Terminal
import java.math.BigDecimal
import java.time.LocalDateTime

data class RetailTransactionDto(
    var id: Int? = null,
    val entryTerminal: Terminal? = null,
    val paymentTerminal: Terminal? = null,
    val exitTerminal: Terminal? = null,
    var payUponEntry: Boolean? = null,
    var cardUid: String? = null,
    var timeOfEntry: LocalDateTime? = null,
    var timeOfExit: LocalDateTime? = null,
    var timeOfPayment: LocalDateTime? = null,
    var parkingDuration: Int? = null,
    var plateNo: String? = null,
    var parkerType: String? = null,
    var notes: String? = null,
    var status: String? = null,
    var gracePeriod: Boolean? = null,
    var complimentary: Boolean? = null,
    var lostTicket: Boolean? = null,
    var discountType: String? = null,
    var discountName: String? = null,
    var discountNo: String? = null,
    var subtotal: BigDecimal? = null,
    var vatDiscount: BigDecimal? = null,
    var discount: BigDecimal? = null,
    var totalAmount: BigDecimal? = null,
    var amountTendered: BigDecimal? = null,
    var changeDue: BigDecimal? = null,
    var paymentType: String? = null,
    var transNo: Int? = null,
    var orDate: LocalDateTime? = null,
    var orNo: Int? = null,
    var reprintNo: Int? = null,
    var vatSales: BigDecimal? = null,
    var vat: BigDecimal? = null,
    var vatExempt: BigDecimal? = null,
    var zeroRated: BigDecimal? = null,
    var cashierId: Int? = null,
    var previousTransactionId: Int? = null,
    var retailSnapshotId: Int? = null
)