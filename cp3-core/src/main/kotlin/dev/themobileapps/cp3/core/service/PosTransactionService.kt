package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.model.UserAccess
import dev.themobileapps.cp3.core.model.VoidTransaction
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode

@Service
class PosTransactionService(
    private val terminalService: TerminalService,
    private val transactionDayService: TransactionDayService,
    private val transactionShiftService: TransactionShiftService,
    private val discountTypeService: DiscountTypeService,
    private val systemParameterService: SystemParameterService
) {

    fun updateCounters(transaction: RetailTransaction) {
        val terminal = terminalService.getTerminal(transaction.paymentTerminal!!.id!!)
        if (terminal != null) {
            val day = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
            if (day != null && day.endTransNo!! < transaction.transNo!!) {
                if (day.begOrNo == 0)
                    day.begOrNo = transaction.orNo
                day.endOrNo = transaction.orNo
                if (day.begTransNo == 0)
                    day.begTransNo = transaction.transNo
                day.endTransNo = transaction.transNo
                day.endGrandSales = (day.endGrandSales!! + transaction.subtotal!!)
                    .setScale(2, RoundingMode.HALF_UP)
                day.grossSales = (day.grossSales!! + transaction.subtotal!!)
                    .setScale(2, RoundingMode.HALF_UP)
                day.grossSalesCnt = day.grossSalesCnt!! + 1
                day.vat = (day.vat!! + transaction.vat!! + transaction.vatDiscount!!)
                    .setScale(2, RoundingMode.HALF_UP)
                day.vatCnt = day.vatCnt!! + 1
                day.vatSales = (day.vatSales!! + transaction.vatSales!!)
                    .setScale(2, RoundingMode.HALF_UP)
                if (transaction.vatSales!! > BigDecimal.ZERO)
                    day.vatSalesCnt = day.vatSalesCnt!! + 1
                day.vatExempt = (day.vatExempt!! + transaction.vatExempt!!)
                    .setScale(2, RoundingMode.HALF_UP)
                if (transaction.vatExempt!! > BigDecimal.ZERO)
                    day.vatExemptCnt = day.vatExemptCnt!! + 1
                // senior, pwd, other
                val discountType = discountTypeService.getDiscountType(transaction.discountType!!.id!!)
                if (discountType != null) {
                    val key = "Default Discount Type"
                    val defaultDiscountType = systemParameterService.getParameterValue(key)
                    if (defaultDiscountType != null && discountType.code == defaultDiscountType) {
                        // do nothing
                    } else {
                        when (discountType.code) {
                            "SC" -> {
                                day.deductSenior = (day.deductSenior!! + transaction.discount!!)
                                    .setScale(2, RoundingMode.HALF_UP)
                                day.deductSeniorCnt = day.deductSeniorCnt!! + 1
                                day.adjvatDsenior = (day.adjvatDsenior!! + transaction.vatDiscount!!)
                                    .setScale(2, RoundingMode.HALF_UP)
                                day.adjvatDseniorCnt = day.adjvatDseniorCnt!! + 1
                            }

                            "PWD" -> {
                                day.deductPwd = (day.deductPwd!! + transaction.discount!!)
                                    .setScale(2, RoundingMode.HALF_UP)
                                day.deductPwdCnt = day.deductPwdCnt!! + 1
                                day.adjvatDpwd = (day.adjvatDpwd!! + transaction.vatDiscount!!)
                                    .setScale(2, RoundingMode.HALF_UP)
                                day.adjvatDpwdCnt = day.adjvatDpwdCnt!! + 1
                            }

                            else -> {
                                day.deductOthers = (day.deductOthers!! + transaction.discount!!)
                                    .setScale(2, RoundingMode.HALF_UP)
                                day.deductOthersCnt = day.deductOthersCnt!! + 1
                                day.adjvatDothers = (day.adjvatDothers!! + transaction.vatDiscount!!)
                                    .setScale(2, RoundingMode.HALF_UP)
                                day.adjvatDothersCnt = day.adjvatDothersCnt!! + 1
                            }
                        }
                    }
                }
                day.netSales = (day.netSales!! + transaction.totalAmount!!)
                    .setScale(2, RoundingMode.HALF_UP)
                day.vatPayable = (day.vatPayable!! + transaction.vat!!)
                    .setScale(2, RoundingMode.HALF_UP)
                transactionDayService.save(day)
            }

            val shift = transactionShiftService.getTransactionShift(terminal.transactionShift!!.id!!)
            if (shift != null && shift.endTransNo!! < transaction.transNo!!) {
                if (shift.begOrNo == 0)
                    shift.begOrNo = transaction.orNo
                shift.endOrNo = transaction.orNo
                if (shift.begTransNo == 0)
                    shift.begTransNo = transaction.transNo
                shift.endTransNo = transaction.transNo
                shift.grossSales = (shift.grossSales!! + transaction.subtotal!!)
                    .setScale(2, RoundingMode.HALF_UP)
                shift.grossSalesCnt = shift.grossSalesCnt!! + 1
                shift.vat = (shift.vat!! + transaction.vat!! + transaction.vatDiscount!!)
                    .setScale(2, RoundingMode.HALF_UP)
                shift.vatCnt = shift.vatCnt!! + 1
                shift.vatSales = (shift.vatSales!! + transaction.vatSales!!)
                    .setScale(2, RoundingMode.HALF_UP)
                if (transaction.vatSales!! > BigDecimal.ZERO)
                    shift.vatSalesCnt = shift.vatSalesCnt!! + 1
                shift.vatExempt = (shift.vatExempt!! + transaction.vatExempt!!)
                    .setScale(2, RoundingMode.HALF_UP)
                if (transaction.vatExempt!! > BigDecimal.ZERO)
                    shift.vatExemptCnt = shift.vatExemptCnt!! + 1
                // senior, pwd, other
                val discountType = discountTypeService.getDiscountType(transaction.discountType!!.id!!)
                if (discountType != null) {
                    val key = "Default Discount Type"
                    val defaultDiscountType = systemParameterService.getParameterValue(key)
                    if (defaultDiscountType != null && discountType.code == defaultDiscountType) {
                        // do nothing
                    } else {
                        when (discountType.code) {
                            "SC" -> {
                                shift.deductSenior = (shift.deductSenior!! + transaction.discount!!)
                                    .setScale(2, RoundingMode.HALF_UP)
                                shift.deductSeniorCnt = shift.deductSeniorCnt!! + 1
                                shift.adjvatDsenior = (shift.adjvatDsenior!! + transaction.vatDiscount!!)
                                    .setScale(2, RoundingMode.HALF_UP)
                                shift.adjvatDseniorCnt = shift.adjvatDseniorCnt!! + 1
                            }

                            "PWD" -> {
                                shift.deductPwd = (shift.deductPwd!! + transaction.discount!!)
                                    .setScale(2, RoundingMode.HALF_UP)
                                shift.deductPwdCnt = shift.deductPwdCnt!! + 1
                                shift.adjvatDpwd = (shift.adjvatDpwd!! + transaction.vatDiscount!!)
                                    .setScale(2, RoundingMode.HALF_UP)
                                shift.adjvatDpwdCnt = shift.adjvatDpwdCnt!! + 1
                            }

                            else -> {
                                shift.deductOthers = (shift.deductOthers!! + transaction.discount!!)
                                    .setScale(2, RoundingMode.HALF_UP)
                                shift.deductOthersCnt = shift.deductOthersCnt!! + 1
                                shift.adjvatDothers = (shift.adjvatDothers!! + transaction.vatDiscount!!)
                                    .setScale(2, RoundingMode.HALF_UP)
                                shift.adjvatDothersCnt = shift.adjvatDothersCnt!! + 1
                            }
                        }
                    }
                }
                shift.netSales = (shift.netSales!! + transaction.totalAmount!!)
                    .setScale(2, RoundingMode.HALF_UP)
                shift.vatPayable = (shift.vatPayable!! + transaction.vat!!)
                    .setScale(2, RoundingMode.HALF_UP)
                transactionShiftService.save(shift)
            }

        }
    }

    fun updateVoidCounters(transaction: VoidTransaction) {
        val terminal = terminalService.getTerminal(transaction.terminal!!.id!!)
        if (terminal != null) {
            val day = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
            if (day != null) {
                if (day.begTransNo == 0)
                    day.begTransNo = transaction.transNo
                day.endTransNo = transaction.transNo

                day.deductVoids = (day.deductVoids!! + transaction.voidedAmount!!)
                    .setScale(2, RoundingMode.HALF_UP)
                day.deductVoidsCnt = day.deductVoidsCnt!! + 1
                day.adjvatOthers = (day.adjvatOthers!! + transaction.voidedVat!!)
                    .setScale(2, RoundingMode.HALF_UP)
                if (transaction.voidedVat!! > BigDecimal.ZERO)
                    day.adjvatOthersCnt = day.adjvatOthersCnt!! + 1
                day.vatPayable = (day.vatPayable!! - transaction.voidedVat!!).setScale(2, RoundingMode.HALF_UP)
                day.netSales = (day.netSales!! - transaction.voidedAmount!! - transaction.voidedVat!!)
                    .setScale(2, RoundingMode.HALF_UP)
                transactionDayService.save(day)
            }

            val shift = transactionShiftService.getTransactionShift(terminal.transactionShift!!.id!!)
            if (shift != null) {
                if (shift.begTransNo == 0)
                    shift.begTransNo = transaction.transNo
                shift.endTransNo = transaction.transNo

                shift.deductVoids = (shift.deductVoids!! + transaction.voidedAmount!!)
                    .setScale(2, RoundingMode.HALF_UP)
                shift.deductVoidsCnt = shift.deductVoidsCnt!! + 1
                shift.adjvatOthers = (shift.adjvatOthers!! + transaction.voidedVat!!)
                    .setScale(2, RoundingMode.HALF_UP)
                if (transaction.voidedVat!! > BigDecimal.ZERO)
                    shift.adjvatOthersCnt = shift.adjvatOthersCnt!! + 1
                shift.vatPayable = (shift.vatPayable!! - transaction.voidedVat!!)
                    .setScale(2, RoundingMode.HALF_UP)
                shift.netSales = (shift.netSales!! - transaction.voidedAmount!! - transaction.voidedVat!!)
                    .setScale(2, RoundingMode.HALF_UP)
                transactionShiftService.save(shift)
            }

        }
    }
}