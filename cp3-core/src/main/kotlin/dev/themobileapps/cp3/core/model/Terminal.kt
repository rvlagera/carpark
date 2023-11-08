package dev.themobileapps.cp3.core.model

import dev.themobileapps.cp3.core.enums.TerminalStatus
import dev.themobileapps.cp3.core.enums.TerminalType
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "terminal")
class Terminal : IdentifiableWithNotesTagsUserLog() {

    @Column(length = 20, nullable = false, unique = true)
    var code: String? = null

    @Column(nullable = false)
    var active: Boolean? = null

    @Column(nullable = false)
    var description: String? = null

    @Column(name = "terminal_type", nullable = false)
    @Enumerated(EnumType.STRING)
    var terminalType: TerminalType? = null

    @Column(name = "pos_operation", nullable = false)
    var posOperation: Boolean? = null

    var location: String? = null

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var status: TerminalStatus? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_day_id")
    var transactionDay: TransactionDay? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "last_transaction_day_id")
    var lastTransactionDay: TransactionDay? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_shift_id")
    var transactionShift: TransactionShift? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "last_transaction_shift_id")
    var lastTransactionShift: TransactionShift? = null

    @Column(name = "last_trans_no", nullable = false)
    var lastTransNo: Int? = null

    @Column(name = "last_or_no", nullable = false)
    var lastOrNo: Int? = null

    @Column(name = "last_void_no", nullable = false)
    var lastVoidNo: Int? = null

    @Column(name = "machine_no", nullable = false)
    var machineNo: String? = null

    @Column(name = "serial_no", nullable = false)
    var serialNo: String? = null

    @Column(name = "acc_no", nullable = false)
    var accNo: String? = null

    @Column(name = "acc_issued", nullable = false)
    var accIssued: LocalDateTime? = null

    @Column(name = "acc_until", nullable = false)
    var accUntil: LocalDateTime? = null

    @Column(name = "ptu_no", nullable = false)
    var ptuNo: String? = null

    @Column(name = "ptu_issued", nullable = false)
    var ptuIssued: LocalDateTime? = null

    @Column(name = "ptu_until", nullable = false)
    var ptuUntil: LocalDateTime? = null

    @Column(name = "company_name", nullable = false)
    var companyName: String? = null

    @Column(name = "facility_name", nullable = false)
    var facilityName: String? = null

    @Column(name = "facility_address1", nullable = false)
    var facilityAddress1: String? = null

    @Column(name = "facility_address2", nullable = false)
    var facilityAddress2: String? = null

    @Column(name = "company_tin", nullable = false)
    var companyTin: String? = null

    @Column(name = "vendor_name", nullable = false)
    var vendorName: String? = null

    @Column(name = "vendor_address1", nullable = false)
    var vendorAddress1: String? = null

    @Column(name = "vendor_address2", nullable = false)
    var vendorAddress2: String? = null

    @Column(name = "vendor_tin", nullable = false)
    var vendorTin: String? = null

}