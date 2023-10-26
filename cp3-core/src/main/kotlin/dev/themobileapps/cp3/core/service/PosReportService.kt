package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.repository.DiscountTypeRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.io.File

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
            var parsedLine = ""
            with (line) {
                parsedLine = when {
                    contains("%%REPRINT_NO%%") ->
                        line.replace("%%REPRINT_NO%%", transaction.reprintNo!!.toString() ?: "")
                    contains("%%OR_NO%%") ->
                        line.replace("%%OR_NO%%", transaction.orNo!!.toString() ?: "")
                    contains("%%CASHIER_NAME%%") ->
                        line.replace("%%CASHIER_NAME%%", userAccessService.getUserAccess(transaction.cashier!!.id!!)!!.username!! ?: "")
                    contains("%%TERMINAL_NAME%%") ->
                        line.replace("%%TERMINAL_NAME%%", terminalService.getTerminal(transaction.terminal!!.id!!)!!.code!! ?: "")
                    contains("%%PLATE_NO%%") ->
                        line.replace("%%PLATE_NO%%", transaction.plateNo!! ?: "")
                    contains("%%PARKER_TYPE_DISPLAY%%") ->
                        line.replace("%%PARKER_TYPE_DISPLAY%%", parkerTypeService.getParkerType(transaction.parkerType!!.id!!)!!.code!! ?: "")

                    else -> line
                }
            }
            parsedLines.add(parsedLine)
        }

        return parsedLines
    }

    private fun getTemplateFolder(): String {
        var result = ""
        val key = "Template Folder"
        val value = systemParameterService.getParameterValue(key, null)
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
        val value = systemParameterService.getParameterValue(key, null)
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