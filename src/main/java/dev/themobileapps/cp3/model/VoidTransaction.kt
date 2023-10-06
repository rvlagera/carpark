package dev.themobileapps.cp3.model

import org.openxava.annotations.DescriptionsList
import org.openxava.annotations.ReadOnly
import org.openxava.annotations.Stereotype
import org.openxava.annotations.Tab
import org.openxava.annotations.View
import java.math.BigDecimal
import java.util.Date
import javax.persistence.*

@Entity
@Table(name = "void_transaction")
@View(members = "#id; terminal; transactionShift; voidNo, voidDate; " +
        "refOrNo, transNo; voidedAmount, voidedVat; notes; reprintNo; ")
@Tab(properties = "id; terminal.code, transactionShift.cashier.username, " +
        "voidNo, voidDate, refOrNo, transNo, voidedAmount, voidedVat, " +
        "notes, reprintNo",
    defaultOrder = "\${id DESC}")
class VoidTransaction {

    @Id
    @ReadOnly
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "terminal_id")
    @DescriptionsList(descriptionProperties = "code, description")
    @ReadOnly
    var terminal: Terminal? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_shift_id")
    @DescriptionsList(descriptionProperties = "openedAt, closedAt")
    @ReadOnly
    var transactionShift: TransactionShift? = null

    @Column(name = "void_no", nullable = false)
    @ReadOnly
    var voidNo: Int? = null

    @Column(name = "void_date", nullable = false)
    @ReadOnly
    @Stereotype("DATETIME")
    var voidDate: Date? = null

    @Column(name = "ref_or_no", nullable = false)
    @ReadOnly
    var refOrNo: Int? = null

    @Column(name = "trans_no")
    @ReadOnly
    var transNo: Int? = null

    @Column(name = "voided_amount", nullable = false)
    @ReadOnly
    @Stereotype("MONEY")
    var voidedAmount: BigDecimal? = null

    @Column(name = "voided_vat", nullable = false)
    @ReadOnly
    @Stereotype("MONEY")
    var voidedVat: BigDecimal? = null

    @ReadOnly
    var notes: String? = null

    @Column(name = "reprint_no", nullable = false)
    @ReadOnly
    var reprintNo: Int? = null
}