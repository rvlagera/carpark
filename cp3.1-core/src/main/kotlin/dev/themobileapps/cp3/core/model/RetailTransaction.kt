package dev.themobileapps.cp3.core.model

import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "retail_transaction")
class RetailTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "entry_terminal_id")
    var entryTerminal: Terminal? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "payment_terminal_id")
    var paymentTerminal: Terminal? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "exit_terminal_id")
    var exitTerminal: Terminal? = null

    @Column(name = "pay_upon_entry", nullable = false)
    var payUponEntry: Boolean? = null

    @Column(name = "card_uid", length = 20)
    var cardUid: String? = null

    @Column(name = "time_of_entry", nullable = false)
    var timeOfEntry: LocalDateTime? = null

    @Column(name = "time_of_exit")
    var timeOfExit: LocalDateTime? = null

    @Column(name = "time_of_payment")
    var timeOfPayment: LocalDateTime? = null

    @Column(name = "parking_duration", nullable = false)
    var parkingDuration: Int? = null

    @Column(name = "plate_no", length = 20)
    var plateNo: String? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parker_type_id")
    var parkerType: ParkerType? = null

    @Column(name = "compute_parameter")
    var computeParameter: String? = null

    var notes: String? = null

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var status: RetailTransactionStatus? = null

    @Column(name = "grace_period", nullable = false)
    var gracePeriod: Boolean? = null

    @Column(nullable = false)
    var complimentary: Boolean? = null

    @Column(name = "complimentary_no", length = 50)
    var complimentaryNo: String? = null

    @Column(name = "lost_ticket", nullable = false)
    var lostTicket: Boolean? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "discount_type_id")
    var discountType: DiscountType? = null

    @Column(name = "discount_name", length = 50)
    var discountName: String? = null

    @Column(name = "discount_no", length = 50)
    var discountNo: String? = null

    @Column(name = "customer_name", length = 50)
    var customerName: String? = null

    @Column(name = "customer_address", length = 50)
    var customerAddress: String? = null

    @Column(name = "customer_tin", length = 50)
    var customerTin: String? = null

    @Column(name = "customer_business", length = 50)
    var customerBusiness: String? = null

    @Column(nullable = false)
    var subtotal: BigDecimal? = null

    @Column(name = "vat_discount", nullable = false)
    var vatDiscount: BigDecimal? = null

    @Column(nullable = false)
    var discount: BigDecimal? = null

    @Column(name = "total_amount", nullable = false)
    var totalAmount: BigDecimal? = null

    @Column(name = "amount_tendered", nullable = false)
    var amountTendered: BigDecimal? = null

    @Column(name = "change_due", nullable = false)
    var changeDue: BigDecimal? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_type_id")
    var paymentType: PaymentType? = null

    @Column(name = "payment_ref_no", length = 50)
    var paymentRefNo: String? = null

    @Column(name = "trans_no", nullable = false)
    var transNo: Int? = null

    @Column(name = "or_date")
    var orDate: LocalDateTime? = null

    @Column(name = "or_no")
    var orNo: Int? = null

    @Column(name = "reprint_no", nullable = false)
    var reprintNo: Int? = null

    @Column(name = "vat_sales", nullable = false)
    var vatSales: BigDecimal? = null

    @Column(nullable = false)
    var vat: BigDecimal? = null

    @Column(name = "vat_exempt", nullable = false)
    var vatExempt: BigDecimal? = null

    @Column(name = "zero_rated", nullable = false)
    var zeroRated: BigDecimal? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "user_access_id")
    var cashier: UserAccess? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "transaction_day_id")
    var transactionDay: TransactionDay? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "transaction_shift_id")
    var transactionShift: TransactionShift? = null

    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "previous_transaction_id")
    var previousTransaction: RetailTransaction? = null

    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "snapshot_id")
    var snapshot: RetailSnapshot? = null
}