package dev.themobileapps.cp3.model

import dev.themobileapps.cp3.calculator.DefaultFieldValueCalculator
import dev.themobileapps.cp3.enums.TerminalStatus
import dev.themobileapps.cp3.enums.TerminalType
import org.openxava.annotations.DefaultValueCalculator
import org.openxava.annotations.DescriptionsList
import org.openxava.annotations.NoCreate
import org.openxava.annotations.NoModify
import org.openxava.annotations.OnChange
import org.openxava.annotations.PropertyValue
import org.openxava.annotations.ReadOnly
import org.openxava.annotations.Required
import org.openxava.annotations.Tab
import org.openxava.annotations.View
import org.openxava.calculators.*
import java.util.*
import javax.persistence.*

@Entity
@Table(name = "terminal")
@View(members = "#code, active; description, location; status; transactionDay; " +
        "transactionShift; ")
@View(name = "Standard", members = "#code, active; description, location; " +
        "terminalType, posOperation; status; transactionDay; lastTransactionDay; " +
        "transactionShift; lastTransactionShift; lastTransNo, lastOrNo; lastVoidNo; " +
        "machineNo, serialNo; accNo; accIssued, accUntil; " +
        "ptuNo; ptuIssued, ptuUntil; companyName, facilityName; " +
        "facilityAddress1, facilityAddress2; companyTin, vendorName; " +
        "vendorAddress1, vendorAddress2; vendorTin; " +
        "notes, tags; createdBy, dateCreated; updatedBy, dateUpdated; "
)
@Tab(properties = "code, active, description, location, terminalType, posOperation, status",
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

    @Column(name = "terminal_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @DefaultValueCalculator(value = DefaultFieldValueCalculator::class,
        properties = [PropertyValue(name = "fieldName", value = "Terminal.terminalType")])
    var terminalType: TerminalType? = null

    @Column(name = "pos_operation", nullable = false)
    @DefaultValueCalculator(FalseCalculator::class)
    var posOperation: Boolean? = null

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @DefaultValueCalculator(value = DefaultFieldValueCalculator::class,
        properties = [PropertyValue(name = "fieldName", value = "Terminal.status")])
    @ReadOnly
    var status: TerminalStatus? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_day_id")
    @DescriptionsList(descriptionProperties = "openedBy.username, openedAt, closedAt")
    @NoCreate @NoModify
    @ReadOnly
    var transactionDay: TransactionDay? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_transaction_day_id")
    @DescriptionsList(descriptionProperties = "openedBy.username, openedAt, closedAt")
    @NoCreate @NoModify
    @ReadOnly
    var lastTransactionDay: TransactionDay? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_shift_id")
    @DescriptionsList(descriptionProperties = "cashier.username, openedAt, closedAt")
    @NoCreate @NoModify
    @ReadOnly
    var transactionShift: TransactionShift? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_transaction_shift_id")
    @DescriptionsList(descriptionProperties = "cashier.username, openedAt, closedAt")
    @NoCreate @NoModify
    @ReadOnly
    var lastTransactionShift: TransactionShift? = null

    @Column(name = "last_trans_no", nullable = false)
    @DefaultValueCalculator(value = IntegerCalculator::class,
        properties = [PropertyValue(name = "value", value = "0")])
    var lastTransNo: Int? = null

    @Column(name = "last_or_no", nullable = false)
    @DefaultValueCalculator(value = IntegerCalculator::class,
        properties = [PropertyValue(name = "value", value = "0")])
    var lastOrNo: Int? = null

    @Column(name = "last_void_no", nullable = false)
    @DefaultValueCalculator(value = IntegerCalculator::class,
        properties = [PropertyValue(name = "value", value = "0")])
    var lastVoidNo: Int? = null

    @Column(name = "machine_no", nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = [PropertyValue(name = "string", value = "")])
    var machineNo: String? = null

    @Column(name = "serial_no", nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = [PropertyValue(name = "string", value = "")])
    var serialNo: String? = null

    @Column(name = "acc_no", nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = [PropertyValue(name = "string", value = "")])
    var accNo: String? = null

    @Column(name = "acc_issued", nullable = false)
    @DefaultValueCalculator(value = CurrentDateCalculator::class)
    var accIssued: Date? = null

    @Column(name = "acc_until", nullable = false)
    @DefaultValueCalculator(value = CurrentDateCalculator::class)
    var accUntil: Date? = null

    @Column(name = "ptu_no", nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = [PropertyValue(name = "string", value = "")])
    var ptuNo: String? = null

    @Column(name = "ptu_issued", nullable = false)
    @DefaultValueCalculator(value = CurrentDateCalculator::class)
    var ptuIssued: Date? = null

    @Column(name = "ptu_until", nullable = false)
    @DefaultValueCalculator(value = CurrentDateCalculator::class)
    var ptuUntil: Date? = null

    @Column(name = "company_name", nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = [PropertyValue(name = "string", value = "")])
    var companyName: String? = null

    @Column(name = "facility_name", nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = [PropertyValue(name = "string", value = "")])
    var facilityName: String? = null

    @Column(name = "facility_address1", nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = [PropertyValue(name = "string", value = "")])
    var facilityAddress1: String? = null

    @Column(name = "facility_address2", nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = [PropertyValue(name = "string", value = "")])
    var facilityAddress2: String? = null

    @Column(name = "company_tin", nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = [PropertyValue(name = "string", value = "")])
    var companyTin: String? = null

    @Column(name = "vendor_name", nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = [PropertyValue(name = "string", value = "")])
    var vendorName: String? = null

    @Column(name = "vendor_address1", nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = [PropertyValue(name = "string", value = "")])
    var vendorAddress1: String? = null

    @Column(name = "vendor_address2", nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = [PropertyValue(name = "string", value = "")])
    var vendorAddress2: String? = null

    @Column(name = "vendor_tin", nullable = false)
    @DefaultValueCalculator(value = StringCalculator::class,
        properties = [PropertyValue(name = "string", value = "")])
    var vendorTin: String? = null

}