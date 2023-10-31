package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.enums.TerminalStatus
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.model.Terminal
import dev.themobileapps.cp3.core.model.TransactionShift
import dev.themobileapps.cp3.core.model.VoidTransaction
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.io.File
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class PosReportService @Autowired constructor(
    val discountTypeService: DiscountTypeService,
    val systemParameterService: SystemParameterService,
    val userAccessService: UserAccessService,
    val terminalService: TerminalService,
    val parkerTypeService: ParkerTypeService,
    val transactionShiftService: TransactionShiftService,
    val transactionDayService: TransactionDayService,
    val printerService: PrinterService,
    val eJournalService: EJournalService,
    val utilityService: UtilityService
) {

    fun printReceipt(transaction: RetailTransaction, reprint: Boolean) {
        val filename = getTemplateFilename(transaction, reprint)
        val templateFolder = getTemplateFolder()
        val (includeStart, includeEnd) = getIncludeLines(filename)
        val file = File(templateFolder, filename)
        val lines = file.readLines()

        val parsedLines: List<String> = parseReceipt(lines, transaction)
        if (parsedLines.isNotEmpty()) {
            printerService.printReport(parsedLines)

            // print 2 copies if SC or PWD
            if (!reprint && isScOrPwd(transaction)) {
                val reprintLines = parseReceipt(lines, transaction, false)
                printerService.printReport(reprintLines)
            }
            val terminal = terminalService.getTerminal(transaction.terminal!!.id!!)
            eJournalService.saveReport(
                terminal = terminal!!,
                lines = parsedLines,
                filename = "official_receipt_${if (reprint) "_reprint" else ""}${transaction.orNo}.txt",
                includeStart = includeStart,
                includeEnd = includeEnd
            )

        }

    }

    fun printVoid(transaction: VoidTransaction, reprint: Boolean) {
        val filename = getVoidTemplateFilename(transaction, reprint)
        val templateFolder = getTemplateFolder()
        val (includeStart, includeEnd) = getIncludeLines(filename)
        val file = File(templateFolder, filename)
        val lines = file.readLines()

        val parsedLines: List<String> = parseVoid(lines, transaction)
        if (parsedLines.isNotEmpty()) {
            printerService.printReport(parsedLines)

            val terminal = terminalService.getTerminal(transaction.terminal!!.id!!)
            eJournalService.saveReport(
                terminal = terminal!!,
                lines = parsedLines,
                filename = "void_receipt_${transaction.voidNo}.txt",
                includeStart = includeStart,
                includeEnd = includeEnd
            )
        }
    }

    private fun isScOrPwd(transaction: RetailTransaction): Boolean {
        var result = false

        val discountType = discountTypeService.getDiscountType(transaction.discountType!!.id!!)
        if (discountType != null) {
            if (discountType.code in listOf("SC", "PWD")) {
                result = true
            }
        }

        return result
    }

    private fun parseReceipt(lines: List<String>, transaction: RetailTransaction): List<String> {
        return parseReceipt(lines, transaction, true)
    }

    private fun parseReceipt(lines: List<String>, transaction: RetailTransaction, customerCopy: Boolean): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        for (line in lines) {
            var parsedLine = line
            parsedLine =
                if (parsedLine.contains("%%REPRINT_NO%%"))
                    parsedLine.replace("%%REPRINT_NO%%", transaction.reprintNo!!.toString())
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%OR_NO%%"))
                    parsedLine.replace("%%OR_NO%%", transaction.orNo!!.toString().padStart(10, '0'))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%CASHIER_NAME%%"))
                    parsedLine.replace("%%CASHIER_NAME%%",
                        userAccessService.getUserAccess(transaction.cashier!!.id!!)!!.username!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TERMINAL_NAME%%"))
                    parsedLine.replace("%%TERMINAL_NAME%%",
                        terminalService.getTerminal(transaction.terminal!!.id!!)!!.code!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PLATE_NO%%"))
                    parsedLine.replace("%%PLATE_NO%%", transaction.plateNo ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PARKER_TYPE_DISPLAY%%"))
                    parsedLine.replace("%%PARKER_TYPE_DISPLAY%%",
                        parkerTypeService.getParkerType(transaction.parkerType!!.id!!)!!.code!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DATE_IN%%"))
                    parsedLine.replace("%%DATE_IN%%", utilityService.formatDate(transaction.timeOfEntry))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TIME_IN%%"))
                    parsedLine.replace("%%TIME_IN%%", utilityService.formatTime(transaction.timeOfEntry))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DATE_OUT%%"))
                    parsedLine.replace("%%DATE_OUT%%", utilityService.formatDate(transaction.timeOfExit))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TIME_OUT%%"))
                    parsedLine.replace("%%TIME_OUT%%", utilityService.formatTime(transaction.timeOfExit))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DURATION%%"))
                    parsedLine.replace("%%DURATION%%", formatDuration(transaction.parkingDuration))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TRANS_NO%%"))
                    parsedLine.replace("%%TRANS_NO%%", utilityService.formatNumber(transaction.transNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%SUBTOTAL%%"))
                    parsedLine.replace("%%SUBTOTAL%%", utilityService.formatCurrency(transaction.subtotal))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DISCOUNT%%"))
                    parsedLine.replace("%%DISCOUNT%%", utilityService.formatCurrency(transaction.discount))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TOTAL_AMOUNT%%"))
                    parsedLine.replace("%%TOTAL_AMOUNT%%", utilityService.formatCurrency(transaction.totalAmount))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_SALES%%"))
                    parsedLine.replace("%%VAT_SALES%%", utilityService.formatCurrency(transaction.vatSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_AMOUNT%%"))
                    parsedLine.replace("%%VAT_AMOUNT%%", utilityService.formatCurrency(transaction.vat))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_EXEMPT%%"))
                    parsedLine.replace("%%VAT_EXEMPT%%", utilityService.formatCurrency(transaction.vatExempt))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ZERO_RATED%%"))
                    parsedLine.replace("%%ZERO_RATED%%", utilityService.formatCurrency(transaction.zeroRated))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DISCOUNT_NAME%%"))
                    parsedLine.replace("%%DISCOUNT_NAME%%", transaction.discountName ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DISCOUNT_NO%%"))
                    parsedLine.replace("%%DISCOUNT_NO%%", transaction.discountNo ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DISCOUNT_INFO%%"))
                    parsedLine.replace("%%DISCOUNT_INFO%%",
                        "${transaction.discountName ?: ""} ${transaction.discountNo ?: ""}")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%NAME%%"))
                    parsedLine.replace("%%NAME%%", getNameAddress(transaction.notes, "Name"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADDRESS%%"))
                    parsedLine.replace("%%ADDRESS%%", getNameAddress(transaction.notes, "Address"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TIN_NO%%"))
                    parsedLine.replace("%%TIN_NO%%", getNameAddress(transaction.notes, "TinNo"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%BUSINESS_STYLE%%"))
                    parsedLine.replace("%%BUSINESS_STYLE%%", getNameAddress(transaction.notes, "BusinessStyle"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%LOST_CARD%%"))
                    parsedLine.replace("%%LOST_CARD%%", getLostCardDisplay(transaction.lostCard))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%OR_COPY%%"))
                    parsedLine.replace("%%OR_COPY%%", if (customerCopy) "CUSTOMER'S COPY" else "CASHIER'S COPY")
                else parsedLine

            parsedLines.add(parsedLine)
        }

        val terminal = terminalService.getTerminal(transaction.terminal!!.id!!)
        // parse common templates before returning
        return if (terminal != null) parseCommon(parsedLines, terminal) else parsedLines
    }

    private fun parseCommon(lines: List<String>, terminal: Terminal): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        for (line in lines) {
            var parsedLine = line
            parsedLine =
                if (parsedLine.contains("%%COMPANY_NAME%%"))
                    parsedLine.replace("%%COMPANY_NAME%%", terminal.companyName ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%FACILITY_NAME%%"))
                    parsedLine.replace("%%FACILITY_NAME%%", terminal.facilityName ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%FACILITY_ADDRESS1%%"))
                    parsedLine.replace("%%FACILITY_ADDRESS1%%", terminal.facilityAddress1 ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%FACILITY_ADDRESS2%%"))
                    parsedLine.replace("%%FACILITY_ADDRESS2%%", terminal.facilityAddress2 ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%COMPANY_TIN%%"))
                    parsedLine.replace("%%COMPANY_TIN%%", terminal.companyTin ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VENDOR_NAME%%"))
                    parsedLine.replace("%%VENDOR_NAME%%", terminal.vendorName ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VENDOR_ADDRESS1%%"))
                    parsedLine.replace("%%VENDOR_ADDRESS1%%", terminal.vendorAddress1 ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VENDOR_ADDRESS2%%"))
                    parsedLine.replace("%%VENDOR_ADDRESS2%%", terminal.vendorAddress2 ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VENDOR_TIN%%"))
                    parsedLine.replace("%%VENDOR_TIN%%", terminal.vendorTin ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%MACHINE_NO%%"))
                    parsedLine.replace("%%MACHINE_NO%%", terminal.machineNo ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%SERIAL_NO%%"))
                    parsedLine.replace("%%SERIAL_NO%%", terminal.serialNo ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ACC_NO%%"))
                    parsedLine.replace("%%ACC_NO%%", terminal.accNo ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ACC_ISSUED%%"))
                    parsedLine.replace("%%ACC_ISSUED%%", utilityService.formatDate(terminal.accIssued))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PTU_NO%%"))
                    parsedLine.replace("%%PTU_NO%%", terminal.ptuNo ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PTU_ISSUED%%"))
                    parsedLine.replace("%%PTU_ISSUED%%", utilityService.formatDate(terminal.ptuIssued))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%POS_NAME%%"))
                    parsedLine.replace("%%POS_NAME%%", getPosName())
                else parsedLine

            parsedLines.add(parsedLine)
        }

        return parsedLines
    }

    private fun parseVoid(lines: List<String>, transaction: VoidTransaction): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        val shift = transactionShiftService.getTransactionShift(transaction.transactionShift!!.id!!)
        val userAccess = userAccessService.getUserAccess(shift!!.cashier!!.id!!)

        for (line in lines) {
            var parsedLine = line
            parsedLine =
                if (parsedLine.contains("%%VOID_NO%%"))
                    parsedLine.replace("%%VOID_NO%%", transaction.voidNo!!.toString().padStart(10, '0'))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%CASHIER_NAME%%"))
                    parsedLine.replace("%%CASHIER_NAME%%", userAccess!!.username!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TERMINAL_NAME%%"))
                    parsedLine.replace("%%TERMINAL_NAME%%",
                        terminalService.getTerminal(transaction.terminal!!.id!!)!!.code!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VOID_DATE%%"))
                    parsedLine.replace("%%VOID_DATE%%", utilityService.formatDate(transaction.voidDate))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VOID_TIME%%"))
                    parsedLine.replace("%%VOID_TIME%%", utilityService.formatTime(transaction.voidDate))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TRANS_NO%%"))
                    parsedLine.replace("%%TRANS_NO%%", utilityService.formatNumber(transaction.transNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VOIDED_AMOUNT%%"))
                    parsedLine.replace("%%VOIDED_AMOUNT%%", utilityService.formatCurrency(transaction.voidedAmount))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VOIDED_VAT%%"))
                    parsedLine.replace("%%VOIDED_VAT%%", utilityService.formatCurrency(transaction.voidedVat))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TOTAL_VOIDED%%"))
                    parsedLine.replace("%%TOTAL_VOIDED%%", utilityService.formatCurrency(
                        (transaction.voidedAmount ?: BigDecimal.ZERO) + (transaction.voidedVat ?: BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP)))
                else parsedLine

            parsedLines.add(parsedLine)
        }

        val terminal = terminalService.getTerminal(transaction.terminal!!.id!!)
        // parse common templates before returning
        return if (terminal != null) parseCommon(parsedLines, terminal) else parsedLines
    }

    private fun getPosName(): String {
        return systemParameterService.getParameterValue("POS Name") ?: ""
    }

    private fun getLostCardDisplay(lostCard: Boolean?): String {
        var result = ""

        if (lostCard == true) {
            val value = systemParameterService.getParameterValue("Lost Card Display")
            if (value != null) {
                result = value
            }
        }
        return result
    }

    private fun getNameAddress(notes: String?, field: String): String {
        var result = ""

        val length = (systemParameterService.getParameterValue("Default Length of $field")!! ?: "10").toInt()
        val pattern = when (field) {
            "Name" -> """\[1:(.*?)\]"""
            "Address" -> """\[2:(.*?)\]"""
            "TinNo" -> """\[3:(.*?)\]"""
            "BusinessStyle" -> """\[4:(.*?)\]"""
            else -> "_".repeat(length)
        }
        val match = Regex(pattern).find(notes ?: "")
        if (match != null) {
            result = match.groupValues[1]
        }
        return result.ifBlank { "_".repeat(length) }
    }


    private fun formatDuration(duration: Int?): String {
        if (duration == null) return ""

        val hours = duration / 60
        val minutes = duration % 60

        return if (hours > 0) "$hours hr. $minutes min." else "$minutes min."
    }

    private fun getTemplateFolder(): String {
        var result = ""
        val key = "Template Folder"
        val value = systemParameterService.getParameterValue(key)
        if (value != null) {
            result = value
        }

        return result
    }

    private fun getTemplateFilename(transaction: RetailTransaction, reprint: Boolean): String {
        var filename = "official_receipt.txt"
        val discountType = discountTypeService.getDiscountType(transaction.discountType!!.id!!)
        if (discountType != null) {
            when (discountType.code!!) {
                "SC" -> {
                    filename =
                        "official_receipt${if (transaction.payUponEntry!!) "_entry" else ""}${if (reprint) "_reprint" else ""}_senior.txt"
                }

                "PWD" -> {
                    filename =
                        "official_receipt${if (transaction.payUponEntry!!) "_entry" else ""}${if (reprint) "_reprint" else ""}_pwd.txt"
                }

                else -> {
                    filename =
                        "official_receipt${if (transaction.payUponEntry!!) "_entry" else ""}${if (reprint) "_reprint" else ""}.txt"
                }
            }
        }
        return filename
    }

    private fun getVoidTemplateFilename(transaction: VoidTransaction, reprint: Boolean): String {
        return "void_receipt.txt"
    }

    private fun getIncludeLines(filename: String): List<Int> {
        var includeStart = 0
        var includeEnd = 0
        val key = "Included Lines $filename"
        val value = systemParameterService.getParameterValue(key)
        if (value != null) {
            val match = Regex("(\\d+)-(\\d+)").find(value)
            if (match != null) {
                includeStart = match.groupValues[1].toInt()
                includeEnd = match.groupValues[2].toInt()
            }
        }
        return listOf(includeStart, includeEnd)
    }

    fun printXReading(terminal: Terminal?) {
        if (terminal == null) return

        // process if not DayClose
        if (terminal.status != TerminalStatus.DayClose) {
            var shift: TransactionShift? = null
            if (terminal.transactionShift != null) {
                shift = transactionShiftService.getTransactionShift(terminal.transactionShift!!.id!!)
            } else {
                shift = transactionShiftService.getTransactionShift(terminal.lastTransactionShift!!.id!!)
            }
            if (shift != null) {
                val filename = "x_reading.txt"
                val templateFolder = getTemplateFolder()
                val (includeStart, includeEnd) = getIncludeLines(filename)
                val file = File(templateFolder, filename)
                val lines = file.readLines()

            }
        }
    }

    private fun parseXReading(lines: List<String>, shift: TransactionShift): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        val day = transactionDayService.getTransactionDay(shift.transactionDay!!.id!!)
        val terminal = terminalService.getTerminal(shift.terminal!!.id!!)
        val cashier = userAccessService.getUserAccess(shift.cashier!!.id!!)

        for (line in lines) {
            var parsedLine = line
            parsedLine =
                if (parsedLine.contains("%%PRINT_DATE%%"))
                    parsedLine.replace("%%PRINT_DATE%%", utilityService.formatDate(LocalDateTime.now()))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PRINT_TIME%%"))
                    parsedLine.replace("%%PRINT_TIME%%", utilityService.formatTime(LocalDateTime.now()))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TERMINAL_NAME%%"))
                    parsedLine.replace("%%TERMINAL_NAME%%", terminal!!.code!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%CASHIER_NAME%%"))
                    parsedLine.replace("%%CASHIER_NAME%%", cashier!!.username!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TRANSACTION_DATE%%"))
                    parsedLine.replace("%%TRANSACTION_DATE%%", utilityService.formatDate(day!!.openedAt))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%BEG_TRANS_NO%%"))
                    parsedLine.replace("%%BEG_TRANS_NO%%", utilityService.formatNumber(shift.begTransNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%END_TRANS_NO%%"))
                    parsedLine.replace("%%END_TRANS_NO%%", utilityService.formatNumber(shift.endTransNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%BEG_OR_NO%%"))
                    parsedLine.replace("%%BEG_OR_NO%%", utilityService.formatNumber(shift.begOrNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%END_OR_NO%%"))
                    parsedLine.replace("%%END_OR_NO%%", utilityService.formatNumber(shift.endOrNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%GROSS_SALES%%"))
                    parsedLine.replace("%%GROSS_SALES%%", utilityService.formatCurrency(shift.grossSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%GROSS_SALES_CNT%%"))
                    parsedLine.replace("%%GROSS_SALES_CNT%%", utilityService.formatNumber(shift.grossSalesCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_SALES%%"))
                    parsedLine.replace("%%VAT_SALES%%", utilityService.formatCurrency(shift.vatSales))
                else parsedLine

            parsedLines.add(parsedLine)
        }

        // parse common templates before returning
        return if (terminal != null) parseCommon(parsedLines, terminal) else parsedLines
    }

}