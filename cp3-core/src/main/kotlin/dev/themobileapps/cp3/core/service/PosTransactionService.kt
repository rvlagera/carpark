package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.model.VoidTransaction
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class PosTransactionService @Autowired constructor(
    val terminalService: TerminalService,
    val transactionDayService: TransactionDayService,
    val discountTypeService: DiscountTypeService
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

                }


            }
        }
    }

    fun updateVoidCounters(voidTransaction: VoidTransaction) {

    }
}