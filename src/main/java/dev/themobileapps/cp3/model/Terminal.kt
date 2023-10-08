package dev.themobileapps.cp3.model

import dev.themobileapps.cp3.calculator.DefaultFieldValueCalculator
import dev.themobileapps.cp3.enums.TerminalStatus
import org.openxava.annotations.DefaultValueCalculator
import org.openxava.annotations.NoCreate
import org.openxava.annotations.NoModify
import org.openxava.annotations.PropertyValue
import org.openxava.annotations.ReadOnly
import org.openxava.annotations.Required
import org.openxava.annotations.Tab
import org.openxava.annotations.View
import org.openxava.calculators.StringCalculator
import org.openxava.calculators.TrueCalculator
import java.util.*
import javax.persistence.*

@Entity
@Table(name = "terminal")
@View(members = "#code, active; description, location; status; transactionDay; " +
        "transactionShift; ")
@View(name = "Standard", members = "#code, active; description, location; " +
        "status; transactionDay; lastTransactionDay; " +
        "transactionShift; lastTransactionShift; lastTransNo, lastOrNo; lastVoidNo; " +
        "machineNo, serialNo; accNo; accIssued, accUntil; " +
        "ptuNo; ptuIssued, ptuUntil; companyName, facilityName; " +
        "facilityAddress1, facilityAddress2; companyTin, vendorName; " +
        "vendorAddress1, vendorAddress2; vendorTin; " +
        "notes, tags; createdBy, dateCreated; updatedBy, dateUpdated; "
)
@Tab(properties = "code, active, description, location, status",
    defaultOrder = "\${code}")
class Terminal : IdentifiableWithNotesTagsUserLog() {

    @Column(length = 20, nullable = false, unique = true)
    @Required
    var code: String? = null

    @Column(nullable = false)
    @DefaultValueCalculator(TrueCalculator::class)
    var active: Boolean? = null

    @Column(nullable = false)
    var description: String? = null

    var location: String? = null

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
//    @DefaultValueCalculator(value = EnumCalculator::class,
//        properties = arrayOf(PropertyValue(name = "enumType", value = "dev.themobileapps.cp3.enums.TerminalStatus"),
//            PropertyValue(name = "value", value = "DayClose")))
    @DefaultValueCalculator(value = DefaultFieldValueCalculator::class,
        properties = arrayOf(PropertyValue(name = "fieldName", value = "Terminal.status"))
    )
    var status: TerminalStatus? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_day_id")
    @NoCreate @NoModify
    @ReadOnly
    var transactionDay: TransactionDay? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "last_transaction_day_id")
    @NoCreate @NoModify
    @ReadOnly
    var lastTransactionDay: TransactionDay? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_shift_id")
    @NoCreate @NoModify
    @ReadOnly
    var transactionShift: TransactionShift? = null

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "last_transaction_shift_id")
    @NoCreate @NoModify
    @ReadOnly
    var lastTransactionShift: TransactionShift? = null

    @Column(name = "last_trans_no", nullable = false)
    var lastTransNo: Int? = null

    @Column(name = "last_or_no", nullable = false)
    var lastOrNo: Int? = null

    @Column(name = "last_void_no", nullable = false)
    var lastVoidNo: Int? = null

    @Column(name = "machine_no", nullable = false)
    @Required
    var machineNo: String? = null

    @Column(name = "serial_no", nullable = false)
    @Required
    var serialNo: String? = null

    @Column(name = "acc_no", nullable = false)
    @Required
    var accNo: String? = null

    @Column(name = "acc_issued", nullable = false)
    @Required
    var accIssued: Date? = null

    @Column(name = "acc_until", nullable = false)
    @Required
    var accUntil: Date? = null

    @Column(name = "ptu_no", nullable = false)
    @Required
    var ptuNo: String? = null

    @Column(name = "ptu_issued", nullable = false)
    @Required
    var ptuIssued: Date? = null

    @Column(name = "ptu_until", nullable = false)
    @Required
    var ptuUntil: Date? = null

    @Column(name = "company_name", nullable = false)
    @Required
    var companyName: String? = null

    @Column(name = "facility_name", nullable = false)
    @Required
    var facilityName: String? = null

    @Column(name = "facility_address1", nullable = false)
    @Required
    var facilityAddress1: String? = null

    @Column(name = "facility_address2", nullable = false)
    @Required
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = arrayOf(PropertyValue(name = "string", value = "")))
    var facilityAddress2: String? = null

    @Column(name = "company_tin", nullable = false)
    @Required
    var companyTin: String? = null

    @Column(name = "vendor_name", nullable = false)
    @Required
    var vendorName: String? = null

    @Column(name = "vendor_address1", nullable = false)
    @Required
    var vendorAddress1: String? = null

    @Column(name = "vendor_address2", nullable = false)
    @Required
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = arrayOf(PropertyValue(name = "string", value = "")))
    var vendorAddress2: String? = null

    @Column(name = "vendor_tin", nullable = false)
    @Required
    var vendorTin: String? = null

}