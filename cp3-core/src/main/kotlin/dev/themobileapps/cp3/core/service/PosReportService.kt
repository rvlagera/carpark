package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.repository.DiscountTypeRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.io.File
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.time.format.DateTimeFormatter

@Service
class PosReportService @Autowired constructor(
    val discountTypeService: DiscountTypeService,
    val systemParameterService: SystemParameterService,
    val userAccessService: UserAccessService,
    val terminalService: TerminalService,
    val parkerTypeService: ParkerTypeService
) {

    fun printReceipt(transaction: RetailTransaction, reprint: Boolean) {
        val filename = getTemplateFilename(transaction, reprint)
        val templateFolder = getTemplateFolder()
        val (includeStart, includeEnd) = getIncludeLines(filename)
        val file = File(templateFolder, filename)
        val lines = file.readLines()

        val parsedLines: List<String> = parseReceipt(lines, transaction)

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
                    parsedLine.replace("%%REPRINT_NO%%", transaction.reprintNo!!.toString() ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%OR_NO%%"))
                    parsedLine.replace("%%OR_NO%%", transaction.orNo!!.toString().padStart(10, '0') ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%CASHIER_NAME%%"))
                    parsedLine.replace("%%CASHIER_NAME%%",
                        userAccessService.getUserAccess(transaction.cashier!!.id!!)!!.username!! ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TERMINAL_NAME%%"))
                    parsedLine.replace("%%TERMINAL_NAME%%",
                        terminalService.getTerminal(transaction.terminal!!.id!!)!!.code!! ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PLATE_NO%%"))
                    parsedLine.replace("%%PLATE_NO%%", transaction.plateNo!! ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PARKER_TYPE_DISPLAY%%"))
                    parsedLine.replace("%%PARKER_TYPE_DISPLAY%%",
                        parkerTypeService.getParkerType(transaction.parkerType!!.id!!)!!.code!! ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DATE_IN%%"))
                    parsedLine.replace("%%DATE_IN%%",
                        DateTimeFormatter.ofPattern("MM/dd/yyyy").format(transaction.timeOfEntry!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TIME_IN%%"))
                    parsedLine.replace("%%TIME_IN%%",
                        DateTimeFormatter.ofPattern("HH:mma").format(transaction.timeOfEntry!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DATE_OUT%%"))
                    parsedLine.replace("%%DATE_OUT%%",
                        DateTimeFormatter.ofPattern("MM/dd/yyyy").format(transaction.timeOfExit!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TIME_OUT%%"))
                    parsedLine.replace("%%TIME_OUT%%",
                        DateTimeFormatter.ofPattern("HH:mma").format(transaction.timeOfExit!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DURATION%%"))
                    parsedLine.replace("%%DURATION%%", formatDuration(transaction.parkingDuration))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TRANS_NO%%"))
                    parsedLine.replace("%%TRANS_NO%%", transaction.transNo!!.toString().padStart(10, '0') ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%SUBTOTAL%%"))
                    parsedLine.replace("%%SUBTOTAL%%", formatCurrency(transaction.subtotal!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DISCOUNT%%"))
                    parsedLine.replace("%%DISCOUNT%%", formatCurrency(transaction.discount!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TOTAL_AMOUNT%%"))
                    parsedLine.replace("%%TOTAL_AMOUNT%%", formatCurrency(transaction.totalAmount!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_SALES%%"))
                    parsedLine.replace("%%VAT_SALES%%", formatCurrency(transaction.vatSales!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_AMOUNT%%"))
                    parsedLine.replace("%%VAT_AMOUNT%%", formatCurrency(transaction.vat!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_EXEMPT%%"))
                    parsedLine.replace("%%VAT_EXEMPT%%", formatCurrency(transaction.vatExempt!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ZERO_RATED%%"))
                    parsedLine.replace("%%ZERO_RATED%%", formatCurrency(transaction.zeroRated!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DISCOUNT_NAME%%"))
                    parsedLine.replace("%%DISCOUNT_NAME%%", transaction.discountName!! ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DISCOUNT_NO%%"))
                    parsedLine.replace("%%DISCOUNT_NO%%", transaction.discountNo!! ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DISCOUNT_INFO%%"))
                    parsedLine.replace("%%DISCOUNT_INFO%%",
                        "${transaction.discountName!! ?: ""} ${transaction.discountNo!! ?: ""}")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%NAME%%"))
                    parsedLine.replace("%%NAME%%", getNameAddress(transaction.notes!! ?: "", "Name"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADDRESS%%"))
                    parsedLine.replace("%%ADDRESS%%", getNameAddress(transaction.notes!! ?: "", "Address"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TIN_NO%%"))
                    parsedLine.replace("%%TIN_NO%%", getNameAddress(transaction.notes!! ?: "", "TinNo"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%BUSINESS_STYLE%%"))
                    parsedLine.replace("%%BUSINESS_STYLE%%", getNameAddress(transaction.notes!! ?: "", "BusinessStyle"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%LOST_CARD%%"))
                    parsedLine.replace("%%LOST_CARD%%", getLostCardDisplay(transaction.lostCard!! ?: false))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%OR_COPY%%"))
                    parsedLine.replace("%%OR_COPY%%", if (customerCopy) "CUSTOMER'S COPY" else "CASHIER'S COPY")
                else parsedLine

            parsedLines.add(parsedLine)
        }

        // parse common templates before returning
        return parseCommon(parsedLines, transaction)
    }

    private fun parseCommon(lines: List<String>, transaction: RetailTransaction): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        // return original lines if no valid terminal
        val terminal = terminalService.getTerminal(transaction.terminal!!.id!!) ?: return lines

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

            parsedLines.add(parsedLine)
        }

        return parsedLines
    }

    private fun getLostCardDisplay(lostCard: Boolean): String {
        var result = ""

        if (lostCard) {
            val value = systemParameterService.getParameterValue("Lost Card Display")
            if (value != null) {
                result = value
            }
        }
        return result
    }

    private fun getNameAddress(notes: String, field: String): String {
        var result = ""

        val length = (systemParameterService.getParameterValue("Default Length of $field")!! ?: "10").toInt()
        val pattern = when (field) {
            "Name" -> """\[1:(.*?)\]"""
            "Address" -> """\[2:(.*?)\]"""
            "TinNo" -> """\[3:(.*?)\]"""
            "BusinessStyle" -> """\[4:(.*?)\]"""
            else -> "_".repeat(length)
        }
        val match = Regex(pattern).find(notes)
        if (match != null) {
            result = match.groupValues[1]
        }
        return result.ifBlank { "_".repeat(length) }
    }

    private fun formatCurrency(amount: BigDecimal): String {
        val symbols = DecimalFormatSymbols()
        val formatter = DecimalFormat("##,##0.00", symbols)
        return formatter.format(amount)
    }

    private fun formatDuration(duration: Int?): String {
        var result = ""
        if (duration == null) return result

        val hours = duration / 60
        val minutes = duration % 60
        if (hours > 0) {
            result += "$hours hr. "
        }
        result += "$minutes min."

        return  result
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

}