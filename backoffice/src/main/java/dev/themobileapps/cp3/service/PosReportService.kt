package dev.themobileapps.cp3.service

import dev.themobileapps.cp3.action.ParkerTypeLineDto
import dev.themobileapps.cp3.action.PaymentTypeLineDto
import dev.themobileapps.cp3.model.*
import dev.themobileapps.cp3.utility.Common
import dev.themobileapps.cp3.utility.EntityUtil
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDateTime

object PosReportService {

    private fun parseCommon(terminal: Terminal, lines: List<String>): List<String> {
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
                    parsedLine.replace("%%ACC_ISSUED%%", Common.formatDate(terminal.accIssued!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PTU_NO%%"))
                    parsedLine.replace("%%PTU_NO%%", terminal.ptuNo ?: "")
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PTU_ISSUED%%"))
                    parsedLine.replace("%%PTU_ISSUED%%", Common.formatDate(terminal.ptuIssued!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%POS_NAME%%"))
                    parsedLine.replace("%%POS_NAME%%", getPosName())
                else parsedLine

            parsedLines.add(parsedLine)
        }

        return parsedLines
    }

    fun parseXReading(lines: List<String>, shift: TransactionShift, day: TransactionDay, terminal: Terminal): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        val cashier = EntityUtil.find(UserAccess::class.java, shift.cashier!!.id!!)

        for (line in lines) {
            var parsedLine = line
            parsedLine =
                if (parsedLine.contains("%%PRINT_DATE%%"))
                    parsedLine.replace("%%PRINT_DATE%%", Common.formatDate(LocalDateTime.now()))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PRINT_TIME%%"))
                    parsedLine.replace("%%PRINT_TIME%%", Common.formatDate(LocalDateTime.now(), "HH:mm"))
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
                    parsedLine.replace("%%TRANSACTION_DATE%%", Common.formatDate(day.openedAt!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%BEG_TRANS_NO%%"))
                    parsedLine.replace("%%BEG_TRANS_NO%%", Common.formatNumber(shift.begTransNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%END_TRANS_NO%%"))
                    parsedLine.replace("%%END_TRANS_NO%%", Common.formatNumber(shift.endTransNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%BEG_OR_NO%%"))
                    parsedLine.replace("%%BEG_OR_NO%%", Common.formatNumber(shift.begOrNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%END_OR_NO%%"))
                    parsedLine.replace("%%END_OR_NO%%", Common.formatNumber(shift.endOrNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%GROSS_SALES%%"))
                    parsedLine.replace("%%GROSS_SALES%%", Common.formatCurrency(shift.grossSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%GROSS_SALES_CNT%%"))
                    parsedLine.replace("%%GROSS_SALES_CNT%%", Common.formatNumber(shift.grossSalesCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_SALES%%"))
                    parsedLine.replace("%%VAT_SALES%%", Common.formatCurrency(shift.vatSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_SALES_CNT%%"))
                    parsedLine.replace("%%VAT_SALES_CNT%%", Common.formatNumber(shift.vatSalesCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_GROSS%%"))
                    parsedLine.replace("%%VAT_GROSS%%", Common.formatCurrency(shift.vat))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_GROSS_CNT%%"))
                    parsedLine.replace("%%VAT_GROSS_CNT%%", Common.formatNumber(shift.vatCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_EXEMPT%%"))
                    parsedLine.replace("%%VAT_EXEMPT%%", Common.formatCurrency(shift.vatExempt))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_EXEMPT_CNT%%"))
                    parsedLine.replace("%%VAT_EXEMPT_CNT%%", Common.formatNumber(shift.vatExemptCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_SENIOR%%"))
                    parsedLine.replace("%%DEDUCT_SENIOR%%", Common.formatCurrency(shift.deductSenior))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_SENIOR_CNT%%"))
                    parsedLine.replace("%%DEDUCT_SENIOR_CNT%%", Common.formatNumber(shift.deductSeniorCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_PWD%%"))
                    parsedLine.replace("%%DEDUCT_PWD%%", Common.formatCurrency(shift.deductPwd))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_PWD_CNT%%"))
                    parsedLine.replace("%%DEDUCT_PWD_CNT%%", Common.formatNumber(shift.deductPwdCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_OTHERS%%"))
                    parsedLine.replace("%%DEDUCT_OTHERS%%", Common.formatCurrency(shift.deductOthers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_OTHERS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_PWD_CNT%%", Common.formatNumber(shift.deductOthersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_RETURNS%%"))
                    parsedLine.replace("%%DEDUCT_RETURNS%%", Common.formatCurrency(shift.deductReturns))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_RETURNS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_RETURNS_CNT%%", Common.formatNumber(shift.deductReturnsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_VOIDS%%"))
                    parsedLine.replace("%%DEDUCT_VOIDS%%", Common.formatCurrency(shift.deductVoids))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_VOIDS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_VOIDS_CNT%%", Common.formatNumber(shift.deductVoidsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DSENIOR%%"))
                    parsedLine.replace("%%ADJVAT_DSENIOR%%", Common.formatCurrency(shift.adjvatDsenior))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DSENIOR_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DSENIOR_CNT%%", Common.formatNumber(shift.adjvatDseniorCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DPWD%%"))
                    parsedLine.replace("%%ADJVAT_DPWD%%", Common.formatCurrency(shift.adjvatDpwd))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DPWD_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DPWD_CNT%%", Common.formatNumber(shift.adjvatDpwdCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DOTHERS%%"))
                    parsedLine.replace("%%ADJVAT_DOTHERS%%", Common.formatCurrency(shift.adjvatDothers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DOTHERS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DOTHERS_CNT%%", Common.formatNumber(shift.adjvatDothersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_RETURNS%%"))
                    parsedLine.replace("%%ADJVAT_RETURNS%%", Common.formatCurrency(shift.adjvatReturns))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_RETURNS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_RETURNS_CNT%%", Common.formatNumber(shift.adjvatReturnsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_OTHERS%%"))
                    parsedLine.replace("%%ADJVAT_OTHERS%%", Common.formatCurrency(shift.adjvatOthers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_OTHERS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_OTHERS_CNT%%", Common.formatNumber(shift.adjvatOthersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_AMOUNT%%"))
                    parsedLine.replace("%%VAT_AMOUNT%%", Common.formatCurrency(shift.vatPayable))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%NET_SALES%%"))
                    parsedLine.replace("%%NET_SALES%%", Common.formatCurrency(shift.netSales))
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
                            append(Common.formatCurrency(summaryLine.amount))
                        }
                    parsedLines.add(newLine)
                }
                // skip the rest of parsing
                continue
            }
            // parker type lines
            if (parsedLine.contains("%%PARKER_TYPE_LINES")) {
                val spaces = parsedLine.indexOf("%%PARKER_TYPE_LINES")
                val summaryLines = getXReadingParkerTypeLines(shift)
                for (summaryLine in summaryLines) {
                    val newLine =
                        buildString {
                            append(" ".repeat(spaces))
                            append("${summaryLine.description}: ")
                            append("${Common.formatNumber(summaryLine.count, 5)}-")
                            append(Common.formatCurrency(summaryLine.amount))
                        }
                    parsedLines.add(newLine)
                }
                // skip the rest of parsing
                continue
            }
            parsedLine =
                if (parsedLine.contains("%%PREPARED_BY%%"))
                    parsedLine.replace("%%PREPARED_BY%%", Common.getCurrentUser())
                else parsedLine

            parsedLines.add(parsedLine)
        }

        // parse common templates before returning
        return parseCommon(terminal, parsedLines)
    }
    
    private fun getXReadingPaymentTypeLines(shift: TransactionShift): List<PaymentTypeLineDto> {
        val result = mutableListOf<PaymentTypeLineDto>()

        val descLen = 15

        val transactions = RetailTransactionService.getAllRetailTransactionByShift(shift)
        for (transaction in transactions) {
            val paymentType = EntityUtil.find(PaymentType::class.java, transaction.paymentType!!.id!!)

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
                val description = (paymentType!!.code + " ".repeat(descLen)).take(descLen)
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

    private fun getXReadingParkerTypeLines(shift: TransactionShift): List<ParkerTypeLineDto> {
        val result = mutableListOf<ParkerTypeLineDto>()

        val descLen = 15

        // add grace period, complimentary, lost ticket
        result.add(ParkerTypeLineDto(
            code = "*GRACE PERIOD",
            description = ("GRACE PERIOD" + " ".repeat(descLen)).take(descLen),
            count = 0,
            amount = BigDecimal.ZERO
        ))
        result.add(ParkerTypeLineDto(
            code = "*COMPLIMENTARY",
            description = ("COMPLIMENTARY" + " ".repeat(descLen)).take(descLen),
            count = 0,
            amount = BigDecimal.ZERO
        ))
        result.add(ParkerTypeLineDto(
            code = "*LOST TICKET",
            description = ("LOST TICKET" + " ".repeat(descLen)).take(descLen),
            count = 0,
            amount = BigDecimal.ZERO
        ))

        val transactions = RetailTransactionService.getAllRetailTransactionByShift(shift)
        for (transaction in transactions) {
            val parkerType = EntityUtil.find(ParkerType::class.java, transaction.parkerType!!.id!!)

            if (transaction.gracePeriod == true) {
                result.find { it.code == "*GRACE PERIOD" }?.let { it.count++ }
                continue
            } else if (transaction.complimentary == true) {
                result.find { it.code == "*COMPLIMENTARY" }?.let { it.count++ }
                continue
            } else if (transaction.lostTicket == true) {
                result.find { it.code == "*LOST TICKET" }?.let {
                    it.count++
                    it.amount = (it.amount + transaction.totalAmount!!)
                        .setScale(2, RoundingMode.HALF_UP)
                }
                continue
            }

            var exists = false
            for (line in result) {
                if (line.code == parkerType!!.code) {
                    line.count++
                    line.amount = (line.amount + transaction.totalAmount!!)
                        .setScale(2, RoundingMode.HALF_UP)
                    exists = true
                    break
                }
            }
            if (!exists) {
                val description = (parkerType!!.code + " ".repeat(descLen)).take(descLen)
                result.add(ParkerTypeLineDto(
                    code = parkerType.code!!,
                    description = description,
                    count = 1,
                    amount = transaction.totalAmount!!
                ))
            }

        }

        // remove zero count entries
        result.removeIf { it.count == 0 }
        // sort by PaymentType displayOrder
        result.sortByDescending { it.count }

        return result
    }

    fun parseZReading(lines: List<String>, day: TransactionDay, terminal: Terminal): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        for (line in lines) {
            var parsedLine = line
            parsedLine =
                if (parsedLine.contains("%%PRINT_DATE%%"))
                    parsedLine.replace("%%PRINT_DATE%%", Common.formatDate(LocalDateTime.now()))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%PRINT_TIME%%"))
                    parsedLine.replace("%%PRINT_TIME%%", Common.formatDate(LocalDateTime.now(), "HH:mm"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TERMINAL_NAME%%"))
                    parsedLine.replace("%%TERMINAL_NAME%%", terminal.code!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TRANSACTION_DATE%%"))
                    parsedLine.replace("%%TRANSACTION_DATE%%", Common.formatDate(day.openedAt!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%START_SALES_DATE%%"))
                    parsedLine.replace("%%START_SALES_DATE%%", Common.formatDate(day.openedAt!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%START_SALES_TIME%%"))
                    parsedLine.replace("%%START_SALES_TIME%%", Common.formatDate(day.openedAt!!, "HH:mm"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%END_SALES_DATE%%"))
                    parsedLine.replace("%%END_SALES_DATE%%", Common.formatDate(day.closedAt!!))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%END_SALES_TIME%%"))
                    parsedLine.replace("%%END_SALES_TIME%%", Common.formatDate(day.closedAt!!, "HH:mm"))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%BEG_TRANS_NO%%"))
                    parsedLine.replace("%%BEG_TRANS_NO%%", Common.formatNumber(day.begTransNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%END_TRANS_NO%%"))
                    parsedLine.replace("%%END_TRANS_NO%%", Common.formatNumber(day.endTransNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%BEG_OR_NO%%"))
                    parsedLine.replace("%%BEG_OR_NO%%", Common.formatNumber(day.begOrNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%END_OR_NO%%"))
                    parsedLine.replace("%%END_OR_NO%%", Common.formatNumber(day.endOrNo, 10))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%GRAND_SALES_BEG%%"))
                    parsedLine.replace("%%GRAND_SALES_BEG%%", Common.formatCurrency(day.begGrandSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%GRAND_SALES_END%%"))
                    parsedLine.replace("%%GRAND_SALES_END%%", Common.formatCurrency(day.endGrandSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%GROSS_SALES%%"))
                    parsedLine.replace("%%GROSS_SALES%%", Common.formatCurrency(day.grossSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%GROSS_SALES_CNT%%"))
                    parsedLine.replace("%%GROSS_SALES_CNT%%", Common.formatNumber(day.grossSalesCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_SALES%%"))
                    parsedLine.replace("%%VAT_SALES%%", Common.formatCurrency(day.vatSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_SALES_CNT%%"))
                    parsedLine.replace("%%VAT_SALES_CNT%%", Common.formatNumber(day.vatSalesCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_GROSS%%"))
                    parsedLine.replace("%%VAT_GROSS%%", Common.formatCurrency(day.vat))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_GROSS_CNT%%"))
                    parsedLine.replace("%%VAT_GROSS_CNT%%", Common.formatNumber(day.vatCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_EXEMPT%%"))
                    parsedLine.replace("%%VAT_EXEMPT%%", Common.formatCurrency(day.vatExempt))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_EXEMPT_CNT%%"))
                    parsedLine.replace("%%VAT_EXEMPT_CNT%%", Common.formatNumber(day.vatExemptCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_SENIOR%%"))
                    parsedLine.replace("%%DEDUCT_SENIOR%%", Common.formatCurrency(day.deductSenior))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_SENIOR_CNT%%"))
                    parsedLine.replace("%%DEDUCT_SENIOR_CNT%%", Common.formatNumber(day.deductSeniorCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_PWD%%"))
                    parsedLine.replace("%%DEDUCT_PWD%%", Common.formatCurrency(day.deductPwd))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_PWD_CNT%%"))
                    parsedLine.replace("%%DEDUCT_PWD_CNT%%", Common.formatNumber(day.deductPwdCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_OTHERS%%"))
                    parsedLine.replace("%%DEDUCT_OTHERS%%", Common.formatCurrency(day.deductOthers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_OTHERS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_PWD_CNT%%", Common.formatNumber(day.deductOthersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_RETURNS%%"))
                    parsedLine.replace("%%DEDUCT_RETURNS%%", Common.formatCurrency(day.deductReturns))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_RETURNS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_RETURNS_CNT%%", Common.formatNumber(day.deductReturnsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_VOIDS%%"))
                    parsedLine.replace("%%DEDUCT_VOIDS%%", Common.formatCurrency(day.deductVoids))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%DEDUCT_VOIDS_CNT%%"))
                    parsedLine.replace("%%DEDUCT_VOIDS_CNT%%", Common.formatNumber(day.deductVoidsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DSENIOR%%"))
                    parsedLine.replace("%%ADJVAT_DSENIOR%%", Common.formatCurrency(day.adjvatDsenior))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DSENIOR_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DSENIOR_CNT%%", Common.formatNumber(day.adjvatDseniorCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DPWD%%"))
                    parsedLine.replace("%%ADJVAT_DPWD%%", Common.formatCurrency(day.adjvatDpwd))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DPWD_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DPWD_CNT%%", Common.formatNumber(day.adjvatDpwdCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DOTHERS%%"))
                    parsedLine.replace("%%ADJVAT_DOTHERS%%", Common.formatCurrency(day.adjvatDothers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_DOTHERS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_DOTHERS_CNT%%", Common.formatNumber(day.adjvatDothersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_RETURNS%%"))
                    parsedLine.replace("%%ADJVAT_RETURNS%%", Common.formatCurrency(day.adjvatReturns))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_RETURNS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_RETURNS_CNT%%", Common.formatNumber(day.adjvatReturnsCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_OTHERS%%"))
                    parsedLine.replace("%%ADJVAT_OTHERS%%", Common.formatCurrency(day.adjvatOthers))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%ADJVAT_OTHERS_CNT%%"))
                    parsedLine.replace("%%ADJVAT_OTHERS_CNT%%", Common.formatNumber(day.adjvatOthersCnt, 4))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%VAT_AMOUNT%%"))
                    parsedLine.replace("%%VAT_AMOUNT%%", Common.formatCurrency(day.vatPayable))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%NET_SALES%%"))
                    parsedLine.replace("%%NET_SALES%%", Common.formatCurrency(day.netSales))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%Z_COUNTER%%"))
                    parsedLine.replace("%%Z_COUNTER%%", Common.formatNumber(day.zcounter, 5))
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
                            append(Common.formatCurrency(summaryLine.amount))
                        }
                    parsedLines.add(newLine)
                }
                // skip the rest of parsing
                continue
            }
            // parker type lines
            if (parsedLine.contains("%%PARKER_TYPE_LINES")) {
                val spaces = parsedLine.indexOf("%%PARKER_TYPE_LINES")
                val summaryLines = getZReadingParkerTypeLines(day)
                for (summaryLine in summaryLines) {
                    val newLine =
                        buildString {
                            append(" ".repeat(spaces))
                            append("${summaryLine.description}: ")
                            append("${Common.formatNumber(summaryLine.count, 5)}-")
                            append(Common.formatCurrency(summaryLine.amount))
                        }
                    parsedLines.add(newLine)
                }
                // skip the rest of parsing
                continue
            }
            parsedLine =
                if (parsedLine.contains("%%PREPARED_BY%%"))
                    parsedLine.replace("%%PREPARED_BY%%", Common.getCurrentUser())
                else parsedLine

            parsedLines.add(parsedLine)
        }

        // parse common templates before returning
        return parseCommon(terminal, parsedLines)
    }

    private fun getZReadingPaymentTypeLines(day: TransactionDay): List<PaymentTypeLineDto> {
        val result = mutableListOf<PaymentTypeLineDto>()

        val descLen = 15

        val transactions = RetailTransactionService.getAllRetailTransactionByDay(day)
        for (transaction in transactions) {
            val paymentType = EntityUtil.find(PaymentType::class.java, transaction.paymentType!!.id!!)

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
                val description = (paymentType!!.code + " ".repeat(descLen)).take(descLen)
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

    private fun getZReadingParkerTypeLines(day: TransactionDay): List<ParkerTypeLineDto> {
        val result = mutableListOf<ParkerTypeLineDto>()

        val descLen = 15

        // add grace period, complimentary, lost ticket
        result.add(ParkerTypeLineDto(
            code = "*GRACE PERIOD",
            description = ("GRACE PERIOD" + " ".repeat(descLen)).take(descLen),
            count = 0,
            amount = BigDecimal.ZERO
        ))
        result.add(ParkerTypeLineDto(
            code = "*COMPLIMENTARY",
            description = ("COMPLIMENTARY" + " ".repeat(descLen)).take(descLen),
            count = 0,
            amount = BigDecimal.ZERO
        ))
        result.add(ParkerTypeLineDto(
            code = "*LOST TICKET",
            description = ("LOST TICKET" + " ".repeat(descLen)).take(descLen),
            count = 0,
            amount = BigDecimal.ZERO
        ))

        val transactions = RetailTransactionService.getAllRetailTransactionByDay(day)
        for (transaction in transactions) {
            val parkerType = EntityUtil.find(ParkerType::class.java, transaction.parkerType!!.id!!)

            if (transaction.gracePeriod == true) {
                result.find { it.code == "*GRACE PERIOD" }?.let { it.count++ }
                continue
            } else if (transaction.complimentary == true) {
                result.find { it.code == "*COMPLIMENTARY" }?.let { it.count++ }
                continue
            } else if (transaction.lostTicket == true) {
                result.find { it.code == "*LOST TICKET" }?.let {
                    it.count++
                    it.amount = (it.amount + transaction.totalAmount!!)
                        .setScale(2, RoundingMode.HALF_UP)
                }
                continue
            }

            var exists = false
            for (line in result) {
                if (line.code == parkerType!!.code) {
                    line.count++
                    line.amount = (line.amount + transaction.totalAmount!!)
                        .setScale(2, RoundingMode.HALF_UP)
                    exists = true
                    break
                }
            }
            if (!exists) {
                val description = (parkerType!!.code + " ".repeat(descLen)).take(descLen)
                result.add(ParkerTypeLineDto(
                    code = parkerType.code!!,
                    description = description,
                    count = 1,
                    amount = transaction.totalAmount!!
                ))
            }

        }

        // remove zero count entries
        result.removeIf { it.count == 0 }
        // sort by PaymentType displayOrder
        result.sortByDescending { it.count }

        return result
    }

    private fun getPosName(): String {
        return SystemParameterService.getParameterValue("POS Name") ?: ""
    }

}