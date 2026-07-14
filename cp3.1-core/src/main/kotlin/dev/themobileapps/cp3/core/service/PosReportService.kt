package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.PaymentTypeLineDto
import dev.themobileapps.cp3.core.dto.PosReportDto
import dev.themobileapps.cp3.core.dto.ProcessDto
import dev.themobileapps.cp3.core.dto.SalesSummaryLineDto
import dev.themobileapps.cp3.core.enums.TerminalStatus
import dev.themobileapps.cp3.core.model.*
import org.springframework.stereotype.Service
import java.io.File
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDateTime

@Service
class PosReportService(
    private val discountTypeService: DiscountTypeService,
    private val systemParameterService: SystemParameterService,
    private val userAccessService: UserAccessService,
    private val terminalService: TerminalService,
    private val retailTransactionService: RetailTransactionService,
    private val voidTransactionService: VoidTransactionService,
    private val parkerTypeService: ParkerTypeService,
    private val paymentTypeService: PaymentTypeService,
    private val transactionShiftService: TransactionShiftService,
    private val transactionDayService: TransactionDayService,
    private val printerService: PrinterService,
    private val eJournalService: EJournalService,
    private val utilityService: UtilityService
) {

    fun printReceipt(terminalCode: String, username: String, request: PosReportDto) {
        val terminal = terminalService.getTerminal(terminalCode)
        val user = userAccessService.getUserAccess(username)
        val transaction = retailTransactionService.getRetailTransaction(request.transactionId)
        if (terminal != null && user != null && transaction != null) {
            val filename = getTemplateFilename(transaction, request.reprint)
            val templateFolder = request.templateFolder
            var (includeStart, includeEnd) = getIncludeLines(filename)
            val file = File(templateFolder, filename)
            val lines = file.readLines()
            if (includeStart == 0 || includeEnd == 0) {
                includeStart = 1
                includeEnd = lines.size
            }

            val parsedLines: List<String> = parseReceipt(
                terminal = terminal,
                user = user,
                lines = lines,
                transaction = transaction,
                qrContent = request.qrContent,
                paymentGracePeriod = request.paymentGracePeriod
            )
            if (parsedLines.isNotEmpty()) {
                printerService.printReport(parsedLines, request.printerPort, request.openCashDrawer)

                if (!transaction.complimentary!!) {
                    // print 2 copies if SC or PWD
                    if (!request.reprint && isScOrPwd(transaction)) {
                        val reprintLines = parseReceipt(
                            terminal = terminal,
                            user = user,
                            lines = lines,
                            transaction = transaction,
                            qrContent = request.qrContent,
                            paymentGracePeriod = request.paymentGracePeriod,
                            customerCopy = false
                        )
                        printerService.printReport(reprintLines, request.printerPort)
                    }

                    eJournalService.saveReport(
                        terminal = terminal,
                        lines = parsedLines,
                        folder = request.eReportFolder,
                        filename = "official_receipt_${if (request.reprint) "_reprint" else ""}${transaction.orNo}.txt",
                        includeStart = includeStart,
                        includeEnd = includeEnd
                    )
                }

            }
        }


    }

    fun printVoid(terminalCode: String, username: String, request: PosReportDto) {
        val terminal = terminalService.getTerminal(terminalCode)
        val user = userAccessService.getUserAccess(username)
        val transaction = voidTransactionService.getVoidTransaction(request.transactionId)
        if (terminal != null && user != null && transaction != null) {
            val filename = getVoidTemplateFilename()
            val templateFolder = request.templateFolder
            var (includeStart, includeEnd) = getIncludeLines(filename)
            val file = File(templateFolder, filename)
            val lines = file.readLines()
            if (includeStart == 0 || includeEnd == 0) {
                includeStart = 1
                includeEnd = lines.size
            }

            val parsedLines: List<String> = parseVoid(lines, transaction, terminal, user)
            if (parsedLines.isNotEmpty()) {
                printerService.printReport(parsedLines)

                eJournalService.saveReport(
                    terminal = terminal,
                    lines = parsedLines,
                    folder = request.eReportFolder,
                    filename = "void_receipt_${transaction.voidNo}.txt",
                    includeStart = includeStart,
                    includeEnd = includeEnd
                )
            }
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

    private fun parseReceipt(terminal: Terminal, user: UserAccess, lines: List<String>,
                             transaction: RetailTransaction, qrContent: String,
                             paymentGracePeriod: Int, customerCopy: Boolean = true): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        for (line in lines) {
            var parsedLine = line
            parsedLine =
                if (parsedLine.contains("%%REPRINT_NO%%"))
                    parsedLine.replace("%%REPRINT_NO%%", transaction.reprintNo!!.toString())
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%CARD_UID%%"))
                    parsedLine.replace("%%CARD_UID%%", transaction.cardUid!!)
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
                        terminalService.getTerminal(transaction.paymentTerminal!!.id!!)!!.code!!)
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
                    parsedLine.replace("%%TIME_IN%%", utilityService.formatTime(transaction.timeOfEntry, "hh:mm a"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DATE_OUT%%"))
                    parsedLine.replace("%%DATE_OUT%%", utilityService.formatDate(transaction.timeOfExit))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TIME_OUT%%"))
                    parsedLine.replace("%%TIME_OUT%%", utilityService.formatTime(transaction.timeOfExit, "hh:mm a"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DATE_PAID%%"))
                    parsedLine.replace("%%DATE_PAID%%", utilityService.formatDate(transaction.timeOfPayment))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TIME_PAID%%"))
                    parsedLine.replace("%%TIME_PAID%%", utilityService.formatTime(transaction.timeOfPayment, "hh:mm a"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DATE_GRACE_PERIOD%%"))
                    parsedLine.replace("%%DATE_GRACE_PERIOD%%", utilityService.formatDate(transaction.timeOfPayment!!.plusMinutes(paymentGracePeriod.toLong())))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TIME_GRACE_PERIOD%%"))
                    parsedLine.replace("%%TIME_GRACE_PERIOD%%", utilityService.formatTime(transaction.timeOfPayment!!.plusMinutes(paymentGracePeriod.toLong()), "hh:mm a"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DURATION%%"))
                    parsedLine.replace("%%DURATION%%", utilityService.formatDuration(transaction.parkingDuration))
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
                if (parsedLine.contains("%%VAT_DISCOUNT%%"))
                    parsedLine.replace("%%VAT_DISCOUNT%%", utilityService.formatCurrency(transaction.vatDiscount))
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
                if (parsedLine.contains("%%AMOUNT_TENDERED%%"))
                    parsedLine.replace("%%AMOUNT_TENDERED%%", utilityService.formatCurrency(transaction.amountTendered))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%CHANGE_DUE%%"))
                    parsedLine.replace("%%CHANGE_DUE%%", utilityService.formatCurrency(transaction.changeDue))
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
                    parsedLine.replace("%%NAME%%", getNameAddress(transaction.customerName, "Name"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADDRESS%%"))
                    parsedLine.replace("%%ADDRESS%%", getNameAddress(transaction.customerAddress, "Address"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TIN_NO%%"))
                    parsedLine.replace("%%TIN_NO%%", getNameAddress(transaction.customerTin, "TinNo"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%BUSINESS_STYLE%%"))
                    parsedLine.replace("%%BUSINESS_STYLE%%", getNameAddress(transaction.customerBusiness, "BusinessStyle"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%LOST_TICKET%%"))
                    parsedLine.replace("%%LOST_TICKET%%", getLostTicketDisplay(transaction.lostTicket))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%OR_COPY%%"))
                    parsedLine.replace("%%OR_COPY%%", if (customerCopy) "CUSTOMER'S COPY" else "CASHIER'S COPY")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%COMPLIMENTARY_NO%%"))
                    parsedLine.replace("%%COMPLIMENTARY_NO%%", transaction.complimentaryNo ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PAYMENT_TYPE_INFO%%"))
                    parsedLine.replace("%%PAYMENT_TYPE_INFO%%",
                        paymentTypeService.getPaymentType(transaction.paymentType!!.id!!)!!.code!! + " " +
                                (transaction.paymentRefNo ?: ""))
                else parsedLine
            parsedLines.add(parsedLine)
        }

        // parse common templates before returning
        return parseCommon(terminal, user, parsedLines, qrContent)
    }

    private fun parseCommon(terminal: Terminal, user: UserAccess, lines: List<String>,
                            qrContent: String = ""): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        for (line in lines) {
            var parsedLine = line
            parsedLine =
                if (parsedLine.contains("%%QR_CODE%%"))
                    parsedLine.replace("%%QR_CODE%%", "<<qr:$qrContent>>")
                else parsedLine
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

    private fun parseVoid(lines: List<String>, transaction: VoidTransaction, terminal: Terminal, user: UserAccess): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        val shift = transactionShiftService.getTransactionShift(transaction.transactionShift!!.id!!)
        val cashier = userAccessService.getUserAccess(shift!!.cashier!!.id!!)

        for (line in lines) {
            var parsedLine = line
            parsedLine =
                if (parsedLine.contains("%%VOID_NO%%"))
                    parsedLine.replace("%%VOID_NO%%", transaction.voidNo!!.toString().padStart(10, '0'))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%CASHIER_NAME%%"))
                    parsedLine.replace("%%CASHIER_NAME%%", cashier!!.username!!)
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
                    parsedLine.replace("%%VOID_TIME%%", utilityService.formatTime(transaction.voidDate, "hh:mm a"))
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
                        (transaction.voidedAmount ?: BigDecimal.ZERO) +
                                (transaction.voidedVat ?: BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP)))
                else parsedLine

            parsedLines.add(parsedLine)
        }

        // parse common templates before returning
        return parseCommon(terminal, user, parsedLines, "")
    }

    private fun getPosName(): String {
        return systemParameterService.getParameterValue("POS Name") ?: ""
    }

    private fun getLostTicketDisplay(lostTicket: Boolean?): String {
        var result = ""

        if (lostTicket == true) {
            val value = systemParameterService.getParameterValue("Lost Ticket Display")
            if (value != null) {
                result = value
            }
        }
        return result
    }

    private fun getNameAddress(value: String?, field: String): String {
        var result = ""

        val length = (systemParameterService.getParameterValue("Default Length of $field") ?: "10").toInt()
        if (value.isNullOrBlank()) {
            result = "_".repeat(length)
        } else {
            result = value.take(length)
        }

        return result
    }

    private fun getTemplateFilename(transaction: RetailTransaction, reprint: Boolean): String {
        var filename = "official_receipt.txt"
        if (transaction.complimentary!!) {
            filename = "complimentary_ticket.txt"
        } else {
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
        }
        return filename
    }

    private fun getVoidTemplateFilename(): String {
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

    fun printXReading(terminalCode: String, username: String, request: PosReportDto): ProcessDto {
        val result = ProcessDto(
            processed = false,
            errorMessage = "Error processing report."
        )

        val terminal = terminalService.getTerminal(terminalCode)
        val user = userAccessService.getUserAccess(username)
        if (terminal != null && user != null) {
            // process if not DayClose
            if (terminal.status != TerminalStatus.DayClose) {
                var shift: TransactionShift? = null
                if (terminal.transactionShift != null) {
                    shift = transactionShiftService.getTransactionShift(terminal.transactionShift!!.id!!)
                } else {
                    shift = transactionShiftService.getTransactionShift(terminal.lastTransactionShift!!.id!!)
                }
                if (shift != null) {
                    val day = transactionDayService.getTransactionDay(shift.transactionDay!!.id!!)
                    if (day != null) {
                        val filename = "x_reading.txt"
                        var (includeStart, includeEnd) = getIncludeLines(filename)
                        val file = File(request.templateFolder, filename)
                        val lines = file.readLines()
                        if (includeStart == 0 || includeEnd == 0) {
                            includeStart = 1
                            includeEnd = lines.size
                        }

                        val parsedLines: List<String> = parseXReading(lines, shift, day, terminal, user)
                        if (parsedLines.isNotEmpty()) {
                            printerService.printReport(parsedLines, request.printerPort)

                            eJournalService.saveReport(
                                terminal = terminal,
                                lines = parsedLines,
                                folder = request.eReportFolder,
                                filename = "x_reading_${utilityService.formatDate(day.openedAt, "yyyyMMddHHmm")}_${user.username}.txt",
                                includeStart = includeStart,
                                includeEnd = includeEnd
                            )

                            result.processed = true
                            result.errorMessage = ""
                        }
                    }
                }

            } else {
                result.processed = false
                result.errorMessage = "Transaction Day is closed."
            }
        }

        return result
    }

    private fun parseXReading(lines: List<String>, shift: TransactionShift, day: TransactionDay, terminal: Terminal, user: UserAccess): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        val cashier = userAccessService.getUserAccess(shift.cashier!!.id!!)

        for (line in lines) {
            var parsedLine = line
            parsedLine =
                if (parsedLine.contains("%%PRINT_DATE%%"))
                    parsedLine.replace("%%PRINT_DATE%%", utilityService.formatDate(utilityService.getNow()))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PRINT_TIME%%"))
                    parsedLine.replace("%%PRINT_TIME%%", utilityService.formatTime(utilityService.getNow(), "hh:mm a"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TERMINAL_NAME%%"))
                    parsedLine.replace("%%TERMINAL_NAME%%", terminal.code!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%CASHIER_NAME%%"))
                    parsedLine.replace("%%CASHIER_NAME%%", cashier!!.username!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TRANSACTION_DATE%%"))
                    parsedLine.replace("%%TRANSACTION_DATE%%", utilityService.formatDate(day.openedAt))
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
            parsedLine =
                if (parsedLine.contains("%%VAT_SALES_CNT%%"))
                    parsedLine.replace("%%VAT_SALES_CNT%%", utilityService.formatNumber(shift.vatSalesCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_GROSS%%"))
                    parsedLine.replace("%%VAT_GROSS%%", utilityService.formatCurrency(shift.vat))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_GROSS_CNT%%"))
                    parsedLine.replace("%%VAT_GROSS_CNT%%", utilityService.formatNumber(shift.vatCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_EXEMPT%%"))
                    parsedLine.replace("%%VAT_EXEMPT%%", utilityService.formatCurrency(shift.vatExempt))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_EXEMPT_CNT%%"))
                    parsedLine.replace("%%VAT_EXEMPT_CNT%%", utilityService.formatNumber(shift.vatExemptCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_SENIOR%%"))
                    parsedLine.replace("%%DEDUCT_SENIOR%%", utilityService.formatCurrency(shift.deductSenior))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_SENIOR_CNT%%"))
                    parsedLine.replace("%%DEDUCT_SENIOR_CNT%%", utilityService.formatNumber(shift.deductSeniorCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_PWD%%"))
                    parsedLine.replace("%%DEDUCT_PWD%%", utilityService.formatCurrency(shift.deductPwd))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_PWD_CNT%%"))
                    parsedLine.replace("%%DEDUCT_PWD_CNT%%", utilityService.formatNumber(shift.deductPwdCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_OTHERS%%"))
                    parsedLine.replace("%%DEDUCT_OTHERS%%", utilityService.formatCurrency(shift.deductOthers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_OTHERS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_PWD_CNT%%", utilityService.formatNumber(shift.deductOthersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_RETURNS%%"))
                    parsedLine.replace("%%DEDUCT_RETURNS%%", utilityService.formatCurrency(shift.deductReturns))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_RETURNS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_RETURNS_CNT%%", utilityService.formatNumber(shift.deductReturnsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_VOIDS%%"))
                    parsedLine.replace("%%DEDUCT_VOIDS%%", utilityService.formatCurrency(shift.deductVoids))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_VOIDS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_VOIDS_CNT%%", utilityService.formatNumber(shift.deductVoidsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DSENIOR%%"))
                    parsedLine.replace("%%ADJVAT_DSENIOR%%", utilityService.formatCurrency(shift.adjvatDsenior))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DSENIOR_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DSENIOR_CNT%%", utilityService.formatNumber(shift.adjvatDseniorCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DPWD%%"))
                    parsedLine.replace("%%ADJVAT_DPWD%%", utilityService.formatCurrency(shift.adjvatDpwd))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DPWD_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DPWD_CNT%%", utilityService.formatNumber(shift.adjvatDpwdCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DOTHERS%%"))
                    parsedLine.replace("%%ADJVAT_DOTHERS%%", utilityService.formatCurrency(shift.adjvatDothers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DOTHERS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DOTHERS_CNT%%", utilityService.formatNumber(shift.adjvatDothersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_RETURNS%%"))
                    parsedLine.replace("%%ADJVAT_RETURNS%%", utilityService.formatCurrency(shift.adjvatReturns))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_RETURNS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_RETURNS_CNT%%", utilityService.formatNumber(shift.adjvatReturnsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_OTHERS%%"))
                    parsedLine.replace("%%ADJVAT_OTHERS%%", utilityService.formatCurrency(shift.adjvatOthers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_OTHERS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_OTHERS_CNT%%", utilityService.formatNumber(shift.adjvatOthersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_AMOUNT%%"))
                    parsedLine.replace("%%VAT_AMOUNT%%", utilityService.formatCurrency(shift.vatPayable))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%NET_SALES%%"))
                    parsedLine.replace("%%NET_SALES%%", utilityService.formatCurrency(shift.netSales))
                else parsedLine
            // payment type lines
            if (parsedLine.contains("%%PAYMENT_TYPE_LINES")) {
                val spaces = parsedLine.indexOf("%%PAYMENT_TYPE_LINES")
                val summaryLines = getXReadingPaymentTypeLines(shift)
                for (summaryLine in summaryLines) {
                    val newLine =
                        buildString {
                            append(" ".repeat(spaces))
                            append("${summaryLine.description}: ")
                            append(utilityService.formatCurrency(summaryLine.amount))
                        }
                    parsedLines.add(newLine)
                }
                // skip the rest of parsing
                continue
            }
            parsedLine =
                if (parsedLine.contains("%%PREPARED_BY%%"))
                    parsedLine.replace("%%PREPARED_BY%%", user.username ?: "")
                else parsedLine

            parsedLines.add(parsedLine)
        }

        // parse common templates before returning
        return parseCommon(terminal, user, parsedLines)
    }

    private fun getXReadingPaymentTypeLines(shift: TransactionShift): List<PaymentTypeLineDto> {
        val result = mutableListOf<PaymentTypeLineDto>()

        val descLen = 15

        val transactions = retailTransactionService.getAllRetailTransactionByShift(shift)
        for (transaction in transactions) {
            val paymentType = paymentTypeService.getPaymentType(transaction.paymentType!!.id!!)

            var exists = false
            for (line in result) {
                if (line.paymentType != null) {
                    if (line.paymentType!!.id!! == paymentType!!.id!!) {
                        line.amount = (line.amount + transaction.totalAmount!!)
                            .setScale(2, RoundingMode.HALF_UP)
                        exists = true
                        break
                    }
                }
            }
            if (!exists) {
                var description = ""
                if (paymentType != null) {
                    description = (paymentType.code + " ".repeat(descLen)).take(descLen)
                } else {
                    description = ("UNKNOWN" + " ".repeat(descLen)).take(descLen)
                }
                result.add(PaymentTypeLineDto(
                    paymentType = paymentType,
                    description = description,
                    amount = transaction.totalAmount!!
                ))
            }

        }

        // sort by PaymentType displayOrder
        result.sortBy { it.paymentType?.displayOrder }

        return result
    }

    fun printZReading(terminalCode: String, username: String, request: PosReportDto): ProcessDto {
        val result = ProcessDto(
            processed = false,
            errorMessage = "Error processing report."
        )

        val terminal = terminalService.getTerminal(terminalCode)
        val user = userAccessService.getUserAccess(username)
        if (terminal != null && user != null) {
            // process if not DayClose
            if (terminal.status == TerminalStatus.DayClose) {
                var day: TransactionDay? = null
                if (terminal.transactionDay != null) {
                    day = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
                } else {
                    day = transactionDayService.getTransactionDay(terminal.lastTransactionDay!!.id!!)
                }
                if (day != null) {
                    val filename = "z_reading.txt"
                    var (includeStart, includeEnd) = getIncludeLines(filename)
                    val file = File(request.templateFolder, filename)
                    val lines = file.readLines()
                    if (includeStart == 0 || includeEnd == 0) {
                        includeStart = 1
                        includeEnd = lines.size
                    }

                    val parsedLines: List<String> = parseZReading(lines, day, terminal, user)
                    if (parsedLines.isNotEmpty()) {
                        printerService.printReport(parsedLines, request.printerPort)

                        eJournalService.saveReport(
                            terminal = terminal,
                            lines = parsedLines,
                            folder = request.eReportFolder,
                            filename = "z_reading_${utilityService.formatDate(day.openedAt, "yyyyMMddHHmm")}.txt",
                            includeStart = includeStart,
                            includeEnd = includeEnd
                        )

                        result.processed = true
                        result.errorMessage = ""
                    }
                }

            } else {
                result.processed = false
                result.errorMessage = "Transaction Day is not closed."
            }
        }

        return result
    }

    private fun parseZReading(lines: List<String>, day: TransactionDay, terminal: Terminal, user: UserAccess): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        for (line in lines) {
            var parsedLine = line
            parsedLine =
                if (parsedLine.contains("%%PRINT_DATE%%"))
                    parsedLine.replace("%%PRINT_DATE%%", utilityService.formatDate(utilityService.getNow()))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PRINT_TIME%%"))
                    parsedLine.replace("%%PRINT_TIME%%", utilityService.formatTime(utilityService.getNow()))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TERMINAL_NAME%%"))
                    parsedLine.replace("%%TERMINAL_NAME%%", terminal.code!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TRANSACTION_DATE%%"))
                    parsedLine.replace("%%TRANSACTION_DATE%%", utilityService.formatDate(day.openedAt))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%START_SALES_DATE%%"))
                    parsedLine.replace("%%START_SALES_DATE%%", utilityService.formatDate(day.openedAt))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%START_SALES_TIME%%"))
                    parsedLine.replace("%%START_SALES_TIME%%", utilityService.formatTime(day.openedAt))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%END_SALES_DATE%%"))
                    parsedLine.replace("%%END_SALES_DATE%%", utilityService.formatDate(day.closedAt))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%END_SALES_TIME%%"))
                    parsedLine.replace("%%END_SALES_TIME%%", utilityService.formatTime(day.closedAt))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%BEG_TRANS_NO%%"))
                    parsedLine.replace("%%BEG_TRANS_NO%%", utilityService.formatNumber(day.begTransNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%END_TRANS_NO%%"))
                    parsedLine.replace("%%END_TRANS_NO%%", utilityService.formatNumber(day.endTransNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%BEG_OR_NO%%"))
                    parsedLine.replace("%%BEG_OR_NO%%", utilityService.formatNumber(day.begOrNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%END_OR_NO%%"))
                    parsedLine.replace("%%END_OR_NO%%", utilityService.formatNumber(day.endOrNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%GRAND_SALES_BEG%%"))
                    parsedLine.replace("%%GRAND_SALES_BEG%%", utilityService.formatCurrency(day.begGrandSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%GRAND_SALES_END%%"))
                    parsedLine.replace("%%GRAND_SALES_END%%", utilityService.formatCurrency(day.endGrandSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%GROSS_SALES%%"))
                    parsedLine.replace("%%GROSS_SALES%%", utilityService.formatCurrency(day.grossSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%GROSS_SALES_CNT%%"))
                    parsedLine.replace("%%GROSS_SALES_CNT%%", utilityService.formatNumber(day.grossSalesCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_SALES%%"))
                    parsedLine.replace("%%VAT_SALES%%", utilityService.formatCurrency(day.vatSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_SALES_CNT%%"))
                    parsedLine.replace("%%VAT_SALES_CNT%%", utilityService.formatNumber(day.vatSalesCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_GROSS%%"))
                    parsedLine.replace("%%VAT_GROSS%%", utilityService.formatCurrency(day.vat))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_GROSS_CNT%%"))
                    parsedLine.replace("%%VAT_GROSS_CNT%%", utilityService.formatNumber(day.vatCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_EXEMPT%%"))
                    parsedLine.replace("%%VAT_EXEMPT%%", utilityService.formatCurrency(day.vatExempt))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_EXEMPT_CNT%%"))
                    parsedLine.replace("%%VAT_EXEMPT_CNT%%", utilityService.formatNumber(day.vatExemptCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_SENIOR%%"))
                    parsedLine.replace("%%DEDUCT_SENIOR%%", utilityService.formatCurrency(day.deductSenior))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_SENIOR_CNT%%"))
                    parsedLine.replace("%%DEDUCT_SENIOR_CNT%%", utilityService.formatNumber(day.deductSeniorCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_PWD%%"))
                    parsedLine.replace("%%DEDUCT_PWD%%", utilityService.formatCurrency(day.deductPwd))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_PWD_CNT%%"))
                    parsedLine.replace("%%DEDUCT_PWD_CNT%%", utilityService.formatNumber(day.deductPwdCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_OTHERS%%"))
                    parsedLine.replace("%%DEDUCT_OTHERS%%", utilityService.formatCurrency(day.deductOthers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_OTHERS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_PWD_CNT%%", utilityService.formatNumber(day.deductOthersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_RETURNS%%"))
                    parsedLine.replace("%%DEDUCT_RETURNS%%", utilityService.formatCurrency(day.deductReturns))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_RETURNS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_RETURNS_CNT%%", utilityService.formatNumber(day.deductReturnsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_VOIDS%%"))
                    parsedLine.replace("%%DEDUCT_VOIDS%%", utilityService.formatCurrency(day.deductVoids))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_VOIDS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_VOIDS_CNT%%", utilityService.formatNumber(day.deductVoidsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DSENIOR%%"))
                    parsedLine.replace("%%ADJVAT_DSENIOR%%", utilityService.formatCurrency(day.adjvatDsenior))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DSENIOR_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DSENIOR_CNT%%", utilityService.formatNumber(day.adjvatDseniorCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DPWD%%"))
                    parsedLine.replace("%%ADJVAT_DPWD%%", utilityService.formatCurrency(day.adjvatDpwd))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DPWD_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DPWD_CNT%%", utilityService.formatNumber(day.adjvatDpwdCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DOTHERS%%"))
                    parsedLine.replace("%%ADJVAT_DOTHERS%%", utilityService.formatCurrency(day.adjvatDothers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DOTHERS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DOTHERS_CNT%%", utilityService.formatNumber(day.adjvatDothersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_RETURNS%%"))
                    parsedLine.replace("%%ADJVAT_RETURNS%%", utilityService.formatCurrency(day.adjvatReturns))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_RETURNS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_RETURNS_CNT%%", utilityService.formatNumber(day.adjvatReturnsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_OTHERS%%"))
                    parsedLine.replace("%%ADJVAT_OTHERS%%", utilityService.formatCurrency(day.adjvatOthers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_OTHERS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_OTHERS_CNT%%", utilityService.formatNumber(day.adjvatOthersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_AMOUNT%%"))
                    parsedLine.replace("%%VAT_AMOUNT%%", utilityService.formatCurrency(day.vatPayable))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%NET_SALES%%"))
                    parsedLine.replace("%%NET_SALES%%", utilityService.formatCurrency(day.netSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%Z_COUNTER%%"))
                    parsedLine.replace("%%Z_COUNTER%%", utilityService.formatNumber(day.zcounter, 5))
                else parsedLine
            // payment type lines
            if (parsedLine.contains("%%PAYMENT_TYPE_LINES")) {
                val spaces = parsedLine.indexOf("%%PAYMENT_TYPE_LINES")
                val summaryLines = getZReadingPaymentTypeLines(day)
                for (summaryLine in summaryLines) {
                    val newLine =
                        buildString {
                            append(" ".repeat(spaces))
                            append("${summaryLine.description}: ")
                            append(utilityService.formatCurrency(summaryLine.amount))
                        }
                    parsedLines.add(newLine)
                }
                // skip the rest of parsing
                continue
            }
            parsedLine =
                if (parsedLine.contains("%%PREPARED_BY%%"))
                    parsedLine.replace("%%PREPARED_BY%%", user.username ?: "")
                else parsedLine

            parsedLines.add(parsedLine)
        }

        // parse common templates before returning
        return parseCommon(terminal, user, parsedLines)
    }

    private fun getZReadingPaymentTypeLines(day: TransactionDay): List<PaymentTypeLineDto> {
        val result = mutableListOf<PaymentTypeLineDto>()

        val descLen = 15

        val transactions = retailTransactionService.getAllRetailTransactionByDay(day)
        for (transaction in transactions) {
            val paymentType = paymentTypeService.getPaymentType(transaction.paymentType!!.id!!)

            var exists = false
            for (line in result) {
                if (line.paymentType != null) {
                    if (line.paymentType!!.id!! == paymentType!!.id!!) {
                        line.amount = (line.amount + transaction.totalAmount!!)
                            .setScale(2, RoundingMode.HALF_UP)
                        exists = true
                        break
                    }
                }
            }
            if (!exists) {
                var description = ""
                if (paymentType != null) {
                    description = (paymentType.code + " ".repeat(descLen)).take(descLen)
                } else {
                    description = ("UNKNOWN" + " ".repeat(descLen)).take(descLen)
                }
                result.add(PaymentTypeLineDto(
                    paymentType = paymentType,
                    description = description,
                    amount = transaction.totalAmount!!
                ))
            }

        }

        // sort by PaymentType displayOrder
        result.sortBy { it.paymentType?.displayOrder }

        return result
    }

    fun printSalesSummary(terminalCode: String, username: String, request: PosReportDto): ProcessDto {
        val result = ProcessDto(
            processed = false,
            errorMessage = "Error processing report."
        )

        val terminal = terminalService.getTerminal(terminalCode)
        val user = userAccessService.getUserAccess(username)
        if (terminal != null && user != null) {
            // process if not DayClose
            if (terminal.status != TerminalStatus.DayClose) {
                var shift: TransactionShift? = null
                if (terminal.transactionShift != null) {
                    shift = transactionShiftService.getTransactionShift(terminal.transactionShift!!.id!!)
                } else {
                    shift = transactionShiftService.getTransactionShift(terminal.lastTransactionShift!!.id!!)
                }
                if (shift != null) {
                    val day = transactionDayService.getTransactionDay(shift.transactionDay!!.id!!)
                    if (day != null) {
                        val filename = "sales_summary.txt"
                        var (includeStart, includeEnd) = getIncludeLines(filename)
                        val file = File(request.templateFolder, filename)
                        val lines = file.readLines()
                        if (includeStart == 0 || includeEnd == 0) {
                            includeStart = 1
                            includeEnd = lines.size
                        }

                        val parsedLines: List<String> = parseSalesSummary(lines, shift, day, terminal, user)
                        if (parsedLines.isNotEmpty()) {
                            printerService.printReport(parsedLines, request.printerPort)

                            eJournalService.saveReport(
                                terminal = terminal,
                                lines = parsedLines,
                                folder = request.eReportFolder,
                                filename = "x_reading_${utilityService.formatDate(day.openedAt, "yyyyMMddHHmm")}_${user.username}.txt",
                                includeStart = includeStart,
                                includeEnd = includeEnd
                            )

                            result.processed = true
                            result.errorMessage = ""
                        }
                    }
                }

            } else {
                result.processed = false
                result.errorMessage = "Transaction Day is closed."
            }
        }

        return result
    }

    private fun parseSalesSummary(lines: List<String>, shift: TransactionShift, day: TransactionDay, terminal: Terminal, user: UserAccess): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        val cashier = userAccessService.getUserAccess(shift.cashier!!.id!!)
        var totalCount = 0
        var totalAmount = BigDecimal.ZERO

        for (line in lines) {
            var parsedLine = line
            parsedLine =
                if (parsedLine.contains("%%PRINT_DATE%%"))
                    parsedLine.replace("%%PRINT_DATE%%", utilityService.formatDate(utilityService.getNow()))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PRINT_TIME%%"))
                    parsedLine.replace("%%PRINT_TIME%%", utilityService.formatTime(utilityService.getNow()))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TERMINAL_NAME%%"))
                    parsedLine.replace("%%TERMINAL_NAME%%", terminal.code!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%CASHIER_NAME%%"))
                    parsedLine.replace("%%CASHIER_NAME%%", cashier!!.username!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TRANSACTION_DATE%%"))
                    parsedLine.replace("%%TRANSACTION_DATE%%", utilityService.formatDate(day.openedAt))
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
            parsedLine =
                if (parsedLine.contains("%%VAT_SALES_CNT%%"))
                    parsedLine.replace("%%VAT_SALES_CNT%%", utilityService.formatNumber(shift.vatSalesCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_GROSS%%"))
                    parsedLine.replace("%%VAT_GROSS%%", utilityService.formatCurrency(shift.vat))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_GROSS_CNT%%"))
                    parsedLine.replace("%%VAT_GROSS_CNT%%", utilityService.formatNumber(shift.vatCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_EXEMPT%%"))
                    parsedLine.replace("%%VAT_EXEMPT%%", utilityService.formatCurrency(shift.vatExempt))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_EXEMPT_CNT%%"))
                    parsedLine.replace("%%VAT_EXEMPT_CNT%%", utilityService.formatNumber(shift.vatExemptCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_SENIOR%%"))
                    parsedLine.replace("%%DEDUCT_SENIOR%%", utilityService.formatCurrency(shift.deductSenior))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_SENIOR_CNT%%"))
                    parsedLine.replace("%%DEDUCT_SENIOR_CNT%%", utilityService.formatNumber(shift.deductSeniorCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_PWD%%"))
                    parsedLine.replace("%%DEDUCT_PWD%%", utilityService.formatCurrency(shift.deductPwd))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_PWD_CNT%%"))
                    parsedLine.replace("%%DEDUCT_PWD_CNT%%", utilityService.formatNumber(shift.deductPwdCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_OTHERS%%"))
                    parsedLine.replace("%%DEDUCT_OTHERS%%", utilityService.formatCurrency(shift.deductOthers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_OTHERS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_PWD_CNT%%", utilityService.formatNumber(shift.deductOthersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_RETURNS%%"))
                    parsedLine.replace("%%DEDUCT_RETURNS%%", utilityService.formatCurrency(shift.deductReturns))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_RETURNS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_RETURNS_CNT%%", utilityService.formatNumber(shift.deductReturnsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_VOIDS%%"))
                    parsedLine.replace("%%DEDUCT_VOIDS%%", utilityService.formatCurrency(shift.deductVoids))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_VOIDS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_VOIDS_CNT%%", utilityService.formatNumber(shift.deductVoidsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DSENIOR%%"))
                    parsedLine.replace("%%ADJVAT_DSENIOR%%", utilityService.formatCurrency(shift.adjvatDsenior))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DSENIOR_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DSENIOR_CNT%%", utilityService.formatNumber(shift.adjvatDseniorCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DPWD%%"))
                    parsedLine.replace("%%ADJVAT_DPWD%%", utilityService.formatCurrency(shift.adjvatDpwd))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DPWD_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DPWD_CNT%%", utilityService.formatNumber(shift.adjvatDpwdCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DOTHERS%%"))
                    parsedLine.replace("%%ADJVAT_DOTHERS%%", utilityService.formatCurrency(shift.adjvatDothers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DOTHERS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DOTHERS_CNT%%", utilityService.formatNumber(shift.adjvatDothersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_RETURNS%%"))
                    parsedLine.replace("%%ADJVAT_RETURNS%%", utilityService.formatCurrency(shift.adjvatReturns))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_RETURNS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_RETURNS_CNT%%", utilityService.formatNumber(shift.adjvatReturnsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_OTHERS%%"))
                    parsedLine.replace("%%ADJVAT_OTHERS%%", utilityService.formatCurrency(shift.adjvatOthers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_OTHERS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_OTHERS_CNT%%", utilityService.formatNumber(shift.adjvatOthersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_AMOUNT%%"))
                    parsedLine.replace("%%VAT_AMOUNT%%", utilityService.formatCurrency(shift.vatPayable))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%NET_SALES%%"))
                    parsedLine.replace("%%NET_SALES%%", utilityService.formatCurrency(shift.netSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PREPARED_BY%%"))
                    parsedLine.replace("%%PREPARED_BY%%", user.username ?: "")
                else parsedLine

            // sales summary specific
            parsedLine =
                if (parsedLine.contains("%%CASH_FUND%%"))
                    parsedLine.replace("%%CASH_FUND%%", utilityService.formatCurrency(shift.cashFund))
                else parsedLine
            if (parsedLine.contains("%%DETAIL_LINES")) {
                val spaces = parsedLine.indexOf("%%DETAIL_LINES")
                val summaryLines = getSalesSummaryLines(shift)
                for (summaryLine in summaryLines) {
                    val newLine =
                        buildString {
                            append(" ".repeat(spaces))
                            append("${summaryLine.description}: ")
                            append("${utilityService.formatNumber(summaryLine.count, 4)} - ")
                            append(utilityService.formatCurrency(summaryLine.amount))
                        }
                    parsedLines.add(newLine)
                    totalCount += summaryLine.count
                    totalAmount += summaryLine.amount
                }
                // skip the rest of parsing
                continue
            }
            parsedLine =
                if (parsedLine.contains("%%TOTAL_COUNT%%"))
                    parsedLine.replace("%%TOTAL_COUNT%%", utilityService.formatNumber(totalCount, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TOTAL_AMOUNT%%"))
                    parsedLine.replace("%%TOTAL_AMOUNT%%", utilityService.formatCurrency(totalAmount))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%CASH_IN_DRAWER%%"))
                    parsedLine.replace("%%CASH_IN_DRAWER%%",
                        utilityService.formatCurrency((shift.cashFund!! + shift.netSales!!)
                            .setScale(2, RoundingMode.HALF_UP)))
                else parsedLine
            if (parsedLine.contains("%%NON_CASH_LINES")) {
                val spaces = parsedLine.indexOf("%%NON_CASH_LINES")
                val summaryLines = getSalesSummaryNonCashLines(shift)
                for (summaryLine in summaryLines) {
                    val newLine =
                        buildString {
                            append(" ".repeat(spaces))
                            append("${summaryLine.description}: ")
                            append(utilityService.formatCurrency(summaryLine.amount))
                        }
                    parsedLines.add(newLine)
                }
                // skip the rest of parsing
                continue
            }

            parsedLines.add(parsedLine)
        }

        // parse common templates before returning
        return parseCommon(terminal, user, parsedLines)
    }

    private fun getSalesSummaryLines(shift: TransactionShift): List<SalesSummaryLineDto> {
        val result = mutableListOf<SalesSummaryLineDto>()

        val descLen = 17

//        result.add(SalesSummaryLineDto(description = ("GRACE PERIOD" + " ".repeat(descLen)).take(descLen)))
        result.add(SalesSummaryLineDto(description = ("COMPLIMENTARY" + " ".repeat(descLen)).take(descLen)))
        result.add(SalesSummaryLineDto(description = ("SENIOR CITIZEN" + " ".repeat(descLen)).take(descLen)))
        result.add(SalesSummaryLineDto(description = ("PWD" + " ".repeat(descLen)).take(descLen)))

        val transactions = retailTransactionService.getAllRetailTransactionByShift(shift)
        for (transaction in transactions) {
            val discountType = discountTypeService.getDiscountType(transaction.discountType!!.id!!)
            val parkerType = parkerTypeService.getParkerType(transaction.parkerType!!.id!!)

//            if (transaction.gracePeriod!!) {
//                for (line in result) {
//                    if (line.description == ("GRACE PERIOD" + " ".repeat(descLen)).take(descLen)) {
//                        line.count += 1
//                        break
//                    }
//                }
//
//            } else

            if (transaction.complimentary!!) {
                for (line in result) {
                    if (line.description == ("COMPLIMENTARY" + " ".repeat(descLen)).take(descLen)) {
                        line.count += 1
                        break
                    }
                }

            } else if (discountType!!.code == "SC") {
                for (line in result) {
                    if (line.description == ("SENIOR CITIZEN" + " ".repeat(descLen)).take(descLen)) {
                        line.count += 1
                        line.amount = (line.amount + transaction.totalAmount!!)
                            .setScale(2, RoundingMode.HALF_UP)
                        break
                    }
                }

            } else if (discountType!!.code == "PWD") {
                for (line in result) {
                    if (line.description == ("PWD" + " ".repeat(descLen)).take(descLen)) {
                        line.count += 1
                        line.amount = (line.amount + transaction.totalAmount!!)
                            .setScale(2, RoundingMode.HALF_UP)
                        break
                    }
                }

            } else {
                var exists = false
                for (line in result) {
                    if (line.parkerType != null) {
                        if (line.parkerType!!.id!! == parkerType!!.id!!) {
                            line.count += 1
                            line.amount = (line.amount + transaction.totalAmount!!)
                                .setScale(2, RoundingMode.HALF_UP)
                            exists = true
                            break
                        }
                    }
                }
                if (!exists) {
                    var description = " ".repeat(17)
                    if (parkerType != null) {
                        description = (parkerType.code + " ".repeat(descLen)).take(descLen)
                    } else {
                        description = ("UNKNOWN" + " ".repeat(descLen)).take(descLen)
                    }
                    result.add(SalesSummaryLineDto(
                        parkerType = parkerType,
                        description = description,
                        count = 1,
                        amount = transaction.totalAmount!!
                    ))
                }
            }
        }

        val voidTransactions = voidTransactionService.getAllByTransactionShift(shift)
        if (voidTransactions.isNotEmpty()) {
            result.add(SalesSummaryLineDto(description = ("**VOID" + " ".repeat(descLen)).take(descLen)))
            for (voidTransaction in voidTransactions) {
                for (line in result) {
                    if (line.description == ("**VOID" + " ".repeat(descLen)).take(descLen)) {
                        line.count += 1
                        line.amount = (line.amount + voidTransaction.voidedVat!!)
                            .setScale(2, RoundingMode.HALF_UP)
                        line.amount = (line.amount +voidTransaction.voidedAmount!!)
                            .setScale(2, RoundingMode.HALF_UP)
                        break
                    }
                }
            }

        }

        return result
    }

    private fun getSalesSummaryNonCashLines(shift: TransactionShift): List<PaymentTypeLineDto> {
        val result = mutableListOf<PaymentTypeLineDto>()

        val descLen = 17

        val transactions = retailTransactionService.getAllRetailTransactionByShift(shift)
        for (transaction in transactions) {
            val paymentType = paymentTypeService.getPaymentType(transaction.paymentType!!.id!!)

            // skip cash payment type
            if (paymentType!!.code == "CASH") {
                continue
            }

            var exists = false
            for (line in result) {
                if (line.paymentType != null) {
                    if (line.paymentType!!.id!! == paymentType!!.id!!) {
                        line.amount = (line.amount + transaction.totalAmount!!)
                            .setScale(2, RoundingMode.HALF_UP)
                        exists = true
                        break
                    }
                }
            }
            if (!exists) {
                var description = ""
                if (paymentType != null) {
                    description = (paymentType.code + " ".repeat(descLen)).take(descLen)
                } else {
                    description = ("UNKNOWN" + " ".repeat(descLen)).take(descLen)
                }
                result.add(PaymentTypeLineDto(
                    paymentType = paymentType,
                    description = description,
                    amount = transaction.totalAmount!!
                ))
            }

        }

        // sort by PaymentType displayOrder
        result.sortBy { it.paymentType?.displayOrder }

        return result
    }

    fun printEJournal(terminalCode: String, username: String, request: PosReportDto): ProcessDto {
        val result = ProcessDto(
            processed = false,
            errorMessage = "Error processing report."
        )

        val terminal = terminalService.getTerminal(terminalCode)
        val user = userAccessService.getUserAccess(username)
        if (terminal != null && user != null) {
            // process if not DayClose
            if (terminal.status == TerminalStatus.DayClose) {
                var day: TransactionDay? = null
                if (terminal.transactionDay != null) {
                    day = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
                } else {
                    day = transactionDayService.getTransactionDay(terminal.lastTransactionDay!!.id!!)
                }
                if (day != null) {
                    val filename = "ejournal_${utilityService.formatDate(day.openedAt, "yyyyMMdd")}.txt"

                    val file = File(request.eReportFolder, filename)
                    val lines = file.readLines()

                    if (lines.isNotEmpty()) {
                        printerService.printReport(lines, request.printerPort)

                        result.processed = true
                        result.errorMessage = ""
                    }
                }

            } else {
                result.processed = false
                result.errorMessage = "Transaction Day is not closed."
            }
        }

        return result
    }

}