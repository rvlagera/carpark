package dev.themobileapps.cp3.core.model

import dev.themobileapps.cp3.core.model.Terminal
import dev.themobileapps.cp3.core.model.TransactionShift
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "void_transaction")
class VoidTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "terminal_id")
    var terminal: Terminal? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_shift_id")
    var transactionShift: TransactionShift? = null

    @Column(name = "void_no", nullable = false)
    var voidNo: Int? = null

    @Column(name = "void_date", nullable = false)
    var voidDate: LocalDateTime? = null

    @Column(name = "ref_or_no", nullable = false)
    var refOrNo: Int? = null

    @Column(name = "trans_no")
    var transNo: Int? = null

    @Column(name = "voided_amount", nullable = false)
    var voidedAmount: BigDecimal? = null

    @Column(name = "voided_vat", nullable = false)
    var voidedVat: BigDecimal? = null

    var notes: String? = null

    @Column(name = "reprint_no", nullable = false)
    var reprintNo: Int? = null

}