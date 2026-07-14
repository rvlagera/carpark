package dev.themobileapps.cp3.model

import dev.themobileapps.cp3.enums.RetailTransactionStatus
import org.openxava.annotations.DescriptionsList
import org.openxava.annotations.ReadOnly
import org.openxava.annotations.Stereotype
import org.openxava.annotations.Tab
import org.openxava.annotations.View
import java.math.BigDecimal
import java.util.Date
import javax.persistence.*

@Entity
@Table(name = "retail_transaction")
@View(name = "Standard", members = "#id, entryTerminal; paymentTerminal, exitTerminal; " +
        "payUponEntry, cardUid; " +
        "timeOfEntry, timeOfExit; timeOfPayment; parkingDuration, plateNo; " +
        "parkerType, notes; status; gracePeriod, lostTicket; complimentary, complimentaryNo;" +
        "discountType, computeParameter; discountName, discountNo; customer_name, customer_address; " +
        "customer_tin, customer_business; subtotal; vatDiscount, discount; " +
        "totalAmount; amountTendered, changeDue; paymentType, paymentRefNo; transNo, reprintNo; " +
        "orDate, orNo; vatSales, vat; vatExempt, zeroRated; cashier; transactionDay, transactionShift; " +
        "previousTransaction; " +
        "snapshot { snapshot; } "
)
@View(name = "PlateNo", members = "#cardUid, status; entryTerminal, timeOfEntry; " +
        "parkerType; plateNo, notes; snapshot { snapshot; }")
@Tab(properties = "cardUid, timeOfEntry, timeOfExit, plateNo, parkerType.code, " +
        "complimentary, complimentaryNo, computeParameter, notes, status, totalAmount, orNo",
    defaultOrder = "\${id} desc")
@Tab(name = "PlateNoUpdate", properties = "cardUid, status, entryTerminal.code, timeOfEntry, " +
        "parkerType.code, plateNo, notes",
    baseCondition = "\${status} = 'Parked'",
    defaultOrder = "\${timeOfEntry}")
@Tab(name = "ExitTransaction", properties = "cardUid, status, entryTerminal.code, timeOfEntry, " +
        "parkerType.code, plateNo, notes",
    baseCondition = "\${status} = 'Paid' OR \${status} = 'Complimentary'",
    defaultOrder = "\${timeOfEntry}")
class RetailTransaction {

    @Id
    @ReadOnly
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "entry_terminal_id")
    @DescriptionsList(descriptionProperties = "code, description")
    @ReadOnly
    var entryTerminal: Terminal? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "payment_terminal_id")
    @DescriptionsList(descriptionProperties = "code, description")
    @ReadOnly
    var paymentTerminal: Terminal? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "exit_terminal_id")
    @DescriptionsList(descriptionProperties = "code, description")
    @ReadOnly
    var exitTerminal: Terminal? = null

    @Column(name = "pay_upon_entry", nullable = false)
    @ReadOnly
    var payUponEntry: Boolean? = null

    @Column(name = "card_uid", length = 20)
    @ReadOnly
    var cardUid: String? = null

    @Column(name = "time_of_entry", nullable = false)
    @ReadOnly
    @Stereotype("DATETIME")
    var timeOfEntry: Date? = null

    @Column(name = "time_of_exit")
    @ReadOnly
    @Stereotype("DATETIME")
    var timeOfExit: Date? = null

    @Column(name = "time_of_payment")
    @ReadOnly
    @Stereotype("DATETIME")
    var timeOfPayment: Date? = null

    @Column(name = "parking_duration", nullable = false)
    @ReadOnly
    var parkingDuration: Int? = null

    @Column(name = "plate_no", length = 20)
    var plateNo: String? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parker_type_id")
    @DescriptionsList(descriptionProperties = "code, description")
    var parkerType: ParkerType? = null

    @Column(name = "compute_parameter")
    var computeParameter: String? = null

    var notes: String? = null

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @ReadOnly
    var status: RetailTransactionStatus? = null

    @Column(name = "grace_period", nullable = false)
    @ReadOnly
    var gracePeriod: Boolean? = null

    @Column(nullable = false)
    @ReadOnly
    var complimentary: Boolean? = null

    @Column(name = "complimentary_no", length = 50)
    @ReadOnly
    var complimentaryNo: String? = null

    @Column(name = "lost_ticket", nullable = false)
    @ReadOnly
    var lostTicket: Boolean? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "discount_type_id")
    @DescriptionsList(descriptionProperties = "code, description")
    @ReadOnly
    var discountType: DiscountType? = null

    @Column(name = "discount_name", length = 50)
    @ReadOnly
    var discountName: String? = null

    @Column(name = "discount_no", length = 50)
    @ReadOnly
    var discountNo: String? = null

    @Column(name = "customer_name", length = 50)
    @ReadOnly
    var customerName: String? = null

    @Column(name = "customer_address", length = 50)
    @ReadOnly
    var customerAddress: String? = null

    @Column(name = "customer_tin", length = 50)
    @ReadOnly
    var customerTin: String? = null

    @Column(name = "customer_business", length = 50)
    @ReadOnly
    var customerBusiness: String? = null

    @Column(nullable = false)
    @ReadOnly
    @Stereotype("MONEY")
    var subtotal: BigDecimal? = null

    @Column(name = "vat_discount", nullable = false)
    @ReadOnly
    @Stereotype("MONEY")
    var vatDiscount: BigDecimal? = null

    @Column(nullable = false)
    @ReadOnly
    @Stereotype("MONEY")
    var discount: BigDecimal? = null

    @Column(name = "total_amount", nullable = false)
    @ReadOnly
    @Stereotype("MONEY")
    var totalAmount: BigDecimal? = null

    @Column(name = "amount_tendered", nullable = false)
    @ReadOnly
    @Stereotype("MONEY")
    var amountTendered: BigDecimal? = null

    @Column(name = "change_due", nullable = false)
    @ReadOnly
    @Stereotype("MONEY")
    var changeDue: BigDecimal? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_type_id")
    @DescriptionsList(descriptionProperties = "code, description")
    @ReadOnly
    var paymentType: PaymentType? = null

    @Column(name = "payment_ref_no", length = 50)
    @ReadOnly
    var paymentRefNo: String? = null

    @Column(name = "trans_no", nullable = false)
    @ReadOnly
    var transNo: Int? = null

    @Column(name = "or_date")
    @ReadOnly
    @Stereotype("DATETIME")
    var orDate: Date? = null

    @Column(name = "or_no")
    @ReadOnly
    var orNo: Int? = null

    @Column(name = "reprint_no", nullable = false)
    @ReadOnly
    var reprintNo: Int? = null

    @Column(name = "vat_sales", nullable = false)
    @ReadOnly
    @Stereotype("MONEY")
    var vatSales: BigDecimal? = null

    @Column(nullable = false)
    @ReadOnly
    @Stereotype("MONEY")
    var vat: BigDecimal? = null

    @Column(name = "vat_exempt", nullable = false)
    @ReadOnly
    @Stereotype("MONEY")
    var vatExempt: BigDecimal? = null

    @Column(name = "zero_rated", nullable = false)
    @ReadOnly
    @Stereotype("MONEY")
    var zeroRated: BigDecimal? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "user_access_id")
    @DescriptionsList(descriptionProperties = "username, firstName, lastName")
    @ReadOnly
    var cashier: UserAccess? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "transaction_day_id")
    @DescriptionsList(descriptionProperties = "openedBy.username, openedAt, closedAt")
    @ReadOnly
    var transactionDay: TransactionDay? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "transaction_shift_id")
    @DescriptionsList(descriptionProperties = "cashier.username, openedAt, closedAt")
    @ReadOnly
    var transactionShift: TransactionShift? = null

    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "previous_transaction_id")
    @DescriptionsList(descriptionProperties = "timeOfEntry, timeOfPayment")
    @ReadOnly
    var previousTransaction: RetailTransaction? = null

    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "snapshot_id")
    @ReadOnly
    var snapshot: RetailSnapshot? = null

}