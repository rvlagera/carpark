package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.enums.TerminalStatus
import dev.themobileapps.cp3.core.model.TransactionDay
import dev.themobileapps.cp3.core.model.TransactionShift
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class SupervisorService @Autowired constructor(
    val terminalService: TerminalService,
    val userAccessService: UserAccessService,
    val transactionDayService: TransactionDayService,
    val transactionShiftService: TransactionShiftService
) {

    @Transactional
    fun openDay(terminalCode: String, username: String) {
        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        if (terminal != null && userAccess != null) {
            val lastTransactionDay = transactionDayService.getLastTransactionDay(terminal)
            // prevent opening transaction day if same as last
            if (lastTransactionDay == null || lastTransactionDay.openedAt!!.toLocalDate() != LocalDate.now()) {
                println("OPENDAY")

                // run inside transaction
                var zcounter = 1
                var endGrandSales = BigDecimal.ZERO
                // check previous TransactionDay
                if (terminal.lastTransactionDay != null) {
                    val transactionDay = transactionDayService
                        .getTransactionDay(terminal.lastTransactionDay!!.id!!)
                    if (transactionDay != null) {
                        zcounter = transactionDay.zcounter!! + 1
                        endGrandSales = transactionDay.endGrandSales!!
                    }
                }

                // create TransactionDay
                val transactionDay = TransactionDay()
                transactionDay.terminal = terminal
                transactionDay.openedBy = userAccess
                transactionDay.openedAt = LocalDateTime.now()
                transactionDay.begOrNo = 0
                transactionDay.endOrNo = 0
                transactionDay.begTransNo = 0
                transactionDay.endTransNo = 0
                transactionDay.begGrandSales = endGrandSales
                transactionDay.endGrandSales = endGrandSales
                transactionDay.grossSales = BigDecimal.ZERO
                transactionDay.grossSalesCnt = 0
                transactionDay.vatSales = BigDecimal.ZERO
                transactionDay.vatSalesCnt = 0
                transactionDay.vat = BigDecimal.ZERO
                transactionDay.vatCnt = 0
                transactionDay.vatExempt = BigDecimal.ZERO
                transactionDay.vatExemptCnt = 0
                transactionDay.zeroRated = BigDecimal.ZERO
                transactionDay.zeroRatedCnt = 0
                transactionDay.deductSenior = BigDecimal.ZERO
                transactionDay.deductSeniorCnt = 0
                transactionDay.deductPwd = BigDecimal.ZERO
                transactionDay.deductPwdCnt = 0
                transactionDay.deductOthers = BigDecimal.ZERO
                transactionDay.deductOthersCnt = 0
                transactionDay.deductReturns = BigDecimal.ZERO
                transactionDay.deductReturnsCnt = 0
                transactionDay.deductVoids = BigDecimal.ZERO
                transactionDay.deductVoidsCnt = 0
                transactionDay.adjvatDsenior = BigDecimal.ZERO
                transactionDay.adjvatDseniorCnt = 0
                transactionDay.adjvatDpwd = BigDecimal.ZERO
                transactionDay.adjvatDpwdCnt = 0
                transactionDay.adjvatDothers = BigDecimal.ZERO
                transactionDay.adjvatDothersCnt = 0
                transactionDay.adjvatReturns = BigDecimal.ZERO
                transactionDay.adjvatReturnsCnt = 0
                transactionDay.adjvatOthers = BigDecimal.ZERO
                transactionDay.adjvatOthersCnt = 0
                transactionDay.vatPayable = BigDecimal.ZERO
                transactionDay.netSales = BigDecimal.ZERO
                transactionDay.zcounter = zcounter
                val newTransactionDay = transactionDayService.save(transactionDay)

                // update Terminal Status
                terminal.status = TerminalStatus.DayOpen
                terminal.transactionDay = newTransactionDay
                terminalService.save(terminal)

                // update header, display and button status

            }
        }
    }

    @Transactional
    fun openShift(terminalCode: String, username: String, cashier: String, cashFund: BigDecimal) {
        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        val cashierUser = userAccessService.getUserAccess(cashier)
        if (terminal != null && userAccess != null && cashierUser != null) {
            println("OPENSHIFT")

            if (terminal.lastTransactionShift != null) {
                val transactionShift = transactionShiftService.getTransactionShift(terminal.lastTransactionDay!!.id!!)
                if (transactionShift != null) {
                    // do nothing
                }
            }

            // create Transaction Shift
            val transactionShift = TransactionShift()
            transactionShift.terminal = terminal
            transactionShift.transactionDay = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
            transactionShift.openedBy = userAccess
            transactionShift.openedAt = LocalDateTime.now()
            transactionShift.cashier = cashierUser
            transactionShift.cashFund = cashFund
            transactionShift.begOrNo = 0
            transactionShift.endOrNo = 0
            transactionShift.begTransNo = 0
            transactionShift.endTransNo = 0
            transactionShift.grossSales = BigDecimal.ZERO
            transactionShift.grossSalesCnt = 0
            transactionShift.vatSales = BigDecimal.ZERO
            transactionShift.vatSalesCnt = 0
            transactionShift.vat = BigDecimal.ZERO
            transactionShift.vatCnt = 0
            transactionShift.vatExempt = BigDecimal.ZERO
            transactionShift.vatExemptCnt = 0
            transactionShift.zeroRated = BigDecimal.ZERO
            transactionShift.zeroRatedCnt = 0
            transactionShift.deductSenior = BigDecimal.ZERO
            transactionShift.deductSeniorCnt = 0
            transactionShift.deductPwd = BigDecimal.ZERO
            transactionShift.deductPwdCnt = 0
            transactionShift.deductOthers = BigDecimal.ZERO
            transactionShift.deductOthersCnt = 0
            transactionShift.deductReturns = BigDecimal.ZERO
            transactionShift.deductReturnsCnt = 0
            transactionShift.deductVoids = BigDecimal.ZERO
            transactionShift.deductVoidsCnt = 0
            transactionShift.adjvatDsenior = BigDecimal.ZERO
            transactionShift.adjvatDseniorCnt = 0
            transactionShift.adjvatDpwd = BigDecimal.ZERO
            transactionShift.adjvatDpwdCnt = 0
            transactionShift.adjvatDothers = BigDecimal.ZERO
            transactionShift.adjvatDothersCnt = 0
            transactionShift.adjvatReturns = BigDecimal.ZERO
            transactionShift.adjvatReturnsCnt = 0
            transactionShift.adjvatOthers = BigDecimal.ZERO
            transactionShift.adjvatOthersCnt = 0
            transactionShift.vatPayable = BigDecimal.ZERO
            transactionShift.netSales = BigDecimal.ZERO
            val newTransactionShift = transactionShiftService.save(transactionShift)

            // update Terminal Status
            terminal.status = TerminalStatus.ShiftOpen
            terminal.transactionShift = newTransactionShift
            terminalService.save(terminal)

            // update header, display and button status
        }

    }

    @Transactional
    fun closeShift(terminalCode: String, username: String, cashier: String) {
        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        val cashierUser = userAccessService.getUserAccess(cashier)
        if (terminal != null && userAccess != null && cashierUser != null) {
            println("CLOSESHIFT")

            val transactionShift = transactionShiftService.getTransactionShift(terminal.transactionShift!!.id!!)
            if (transactionShift != null) {
                transactionShift.closedBy = userAccess
                transactionShift.closedAt = LocalDateTime.now()
                transactionShiftService.save(transactionShift)

                // update Terminal Status
                terminal.status = TerminalStatus.DayOpen
                terminal.transactionShift = null
                terminal.lastTransactionShift = transactionShift
                terminalService.save(terminal)

                // update header, display and button status

            }
        }
    }

    @Transactional
    fun closeDay(terminalCode: String, username: String) {
        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        if (terminal != null && userAccess != null) {
            println("CLOSEDAY")

            val transactionDay = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
            if (transactionDay != null) {
                transactionDay.closedBy = userAccess
                transactionDay.closedAt = LocalDateTime.now()
                transactionDayService.save(transactionDay)

                // update Terminal Status
                terminal.status = TerminalStatus.DayClose
                terminal.transactionDay = null
                terminal.lastTransactionDay = transactionDay
                terminalService.save(terminal)

                // update header, display and button status

            }
        }
    }


}