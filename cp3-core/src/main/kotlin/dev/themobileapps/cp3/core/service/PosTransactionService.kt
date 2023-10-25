package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.model.UserAccess
import dev.themobileapps.cp3.core.model.VoidTransaction
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode

@Service
class PosTransactionService @Autowired constructor(
    val terminalService: TerminalService,
    val transactionDayService: TransactionDayService,
    val discountTypeService: DiscountTypeService,
    val systemParameterService: SystemParameterService
) {

    fun updateCounters(transaction: RetailTransaction) {
        val terminal = terminalService.getTerminal(transaction.terminal!!.id!!)
        if (terminal != null) {
            val day = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
            if (day != null) {
                if (day.begOrNo == 0)
                    day.begOrNo = transaction.orNo
                day.endOrNo = transaction.orNo
                if (day.begTransNo == 0)
                    day.begTransNo = transaction.transNo
                day.endTransNo = transaction.transNo
                day.endGrandSales = day.endGrandSales!! + transaction.subtotal!!
                day.grossSales = day.grossSales!! + transaction.subtotal!!
                day.grossSalesCnt = day.grossSalesCnt!! + 1
                day.vat = day.vat!! + transaction.vat!! + transaction.vatDiscount!!
                day.vatCnt = day.vatCnt!! + 1
                day.vatSales = day.vatSales!! + transaction.vatSales!!
                if (transaction.vatSales!! > BigDecimal.ZERO)
                    day.vatSalesCnt = day.vatSalesCnt!! + 1
                day.vatExempt = day.vatExempt!! + transaction.vatExempt!!
                if (transaction.vatExempt!! > BigDecimal.ZERO)
                    day.vatExemptCnt = day.vatExemptCnt!! + 1
                // senior, pwd, other
                val discountType = discountTypeService.getDiscountType(transaction.discountType!!.id!!)
                if (discountType != null) {
                    val key = "Default Discount Type"
                    val defaultDiscountType = systemParameterService.getParameterValue(key, null)
                    if (defaultDiscountType != null && discountType.code == defaultDiscountType) {
                        // do nothing
                    } else {
                        when (discountType.code) {
                            "SC" -> {
                                day.deductSenior = day.deductSenior!! +
                                        transaction.discount!!.setScale(2, RoundingMode.HALF_UP)
                                day.deductSeniorCnt = day.deductSeniorCnt!! + 1
                                day.adjvatDsenior = day.adjvatDsenior!! +
                                        transaction.vatDiscount!!.setScale(2, RoundingMode.HALF_UP)
                                day.adjvatDseniorCnt = day.adjvatDseniorCnt!! + 1
                            }
                            "PWD" -> {
                                day.deductPwd = day.deductPwd!! +
                                        transaction.discount!!.setScale(2, RoundingMode.HALF_UP)
                                day.deductPwdCnt = day.deductPwdCnt!! + 1
                                day.adjvatDpwd = day.adjvatDpwd!! +
                                        transaction.vatDiscount!!.setScale(2, RoundingMode.HALF_UP)
                                day.adjvatDpwdCnt = day.adjvatDpwdCnt!! + 1
                            }
                            else -> {
                                day.deductOthers = day.deductOthers!! +
                                        transaction.discount!!.setScale(2, RoundingMode.HALF_UP)
                                day.deductOthersCnt = day.deductOthersCnt!! + 1
                                day.adjvatDothers = day.adjvatDothers!! +
                                        transaction.vatDiscount!!.setScale(2, RoundingMode.HALF_UP)
                                day.adjvatDothersCnt = day.adjvatDothersCnt!! + 1
                            }
                        }
                    }


                }


            }
        }
    }

    fun updateVoidCounters(voidTransaction: VoidTransaction) {

    }
}