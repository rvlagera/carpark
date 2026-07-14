package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.ProcessDto
import dev.themobileapps.cp3.core.enums.TerminalStatus
import dev.themobileapps.cp3.core.enums.UserType
import dev.themobileapps.cp3.core.model.TransactionDay
import dev.themobileapps.cp3.core.model.TransactionShift
import dev.themobileapps.cp3.core.model.VoidTransaction
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class SupervisorService(
    private val terminalService: TerminalService,
    private val userAccessService: UserAccessService,
    private val retailTransactionService: RetailTransactionService,
    private val voidTransactionService: VoidTransactionService,
    private val transactionDayService: TransactionDayService,
    private val transactionShiftService: TransactionShiftService,
    private val posTransactionService: PosTransactionService,
    private val utilityService: UtilityService
) {

    @Transactional
    fun openDay(terminalCode: String, username: String): ProcessDto {
        val result = ProcessDto()

        println("Opening Transaction Day...")
        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        if (terminal != null && userAccess != null) {
            val lastTransactionDay = transactionDayService.getLastTransactionDay(terminal)
            // prevent opening transaction day if same as last
            if (lastTransactionDay == null || lastTransactionDay.openedAt!!.toLocalDate() != LocalDate.now()) {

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
                val transactionDay = TransactionDay().apply { 
                    this.terminal = terminal
                    openedBy = userAccess
                    openedAt = utilityService.getNow()
                    begOrNo = 0
                    endOrNo = 0
                    begTransNo = 0
                    endTransNo = 0
                    this.begGrandSales = endGrandSales
                    this.endGrandSales = endGrandSales
                    grossSales = BigDecimal.ZERO
                    grossSalesCnt = 0
                    vatSales = BigDecimal.ZERO
                    vatSalesCnt = 0
                    vat = BigDecimal.ZERO
                    vatCnt = 0
                    vatExempt = BigDecimal.ZERO
                    vatExemptCnt = 0
                    zeroRated = BigDecimal.ZERO
                    zeroRatedCnt = 0
                    deductSenior = BigDecimal.ZERO
                    deductSeniorCnt = 0
                    deductPwd = BigDecimal.ZERO
                    deductPwdCnt = 0
                    deductOthers = BigDecimal.ZERO
                    deductOthersCnt = 0
                    deductReturns = BigDecimal.ZERO
                    deductReturnsCnt = 0
                    deductVoids = BigDecimal.ZERO
                    deductVoidsCnt = 0
                    adjvatDsenior = BigDecimal.ZERO
                    adjvatDseniorCnt = 0
                    adjvatDpwd = BigDecimal.ZERO
                    adjvatDpwdCnt = 0
                    adjvatDothers = BigDecimal.ZERO
                    adjvatDothersCnt = 0
                    adjvatReturns = BigDecimal.ZERO
                    adjvatReturnsCnt = 0
                    adjvatOthers = BigDecimal.ZERO
                    adjvatOthersCnt = 0
                    vatPayable = BigDecimal.ZERO
                    netSales = BigDecimal.ZERO
                    this.zcounter = zcounter
                    
                }
                val newTransactionDay = transactionDayService.save(transactionDay)

                // update Terminal Status
                terminal.status = TerminalStatus.DayOpen
                terminal.transactionDay = newTransactionDay
                terminalService.save(terminal)
                println("Transaction Day opened...")
                result.processed = true
                result.errorMessage = ""

            } else {
                println("Transaction Day already exists...")
                result.processed = false
                result.errorMessage = "Transaction Day already exists."
            }

        } else {
            println("Error opening Transaction Day...")
            result.processed = false
            result.errorMessage = "Error opening Transaction Day."
        }

        return result
    }

    @Transactional
    fun openShift(terminalCode: String, username: String, cashier: String, cashFund: BigDecimal): ProcessDto {
        val result = ProcessDto()

        println("Opening Cashier Shift...")
        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        val cashierUser = userAccessService.getUserAccess(cashier)
        if (terminal != null && userAccess != null && cashierUser != null && cashierUser.userType!! == UserType.Cashier) {

            if (terminal.lastTransactionShift != null) {
                val transactionShift = transactionShiftService.getTransactionShift(terminal.lastTransactionShift!!.id!!)
                if (transactionShift != null) {
                    // do nothing
                }
            }

            // create Transaction Shift
            val transactionShift = TransactionShift().apply {
                this.terminal = terminal
                transactionDay = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
                openedBy = userAccess
                openedAt = utilityService.getNow()
                this.cashier = cashierUser
                this.cashFund = cashFund
                begOrNo = 0
                endOrNo = 0
                begTransNo = 0
                endTransNo = 0
                grossSales = BigDecimal.ZERO
                grossSalesCnt = 0
                vatSales = BigDecimal.ZERO
                vatSalesCnt = 0
                vat = BigDecimal.ZERO
                vatCnt = 0
                vatExempt = BigDecimal.ZERO
                vatExemptCnt = 0
                zeroRated = BigDecimal.ZERO
                zeroRatedCnt = 0
                deductSenior = BigDecimal.ZERO
                deductSeniorCnt = 0
                deductPwd = BigDecimal.ZERO
                deductPwdCnt = 0
                deductOthers = BigDecimal.ZERO
                deductOthersCnt = 0
                deductReturns = BigDecimal.ZERO
                deductReturnsCnt = 0
                deductVoids = BigDecimal.ZERO
                deductVoidsCnt = 0
                adjvatDsenior = BigDecimal.ZERO
                adjvatDseniorCnt = 0
                adjvatDpwd = BigDecimal.ZERO
                adjvatDpwdCnt = 0
                adjvatDothers = BigDecimal.ZERO
                adjvatDothersCnt = 0
                adjvatReturns = BigDecimal.ZERO
                adjvatReturnsCnt = 0
                adjvatOthers = BigDecimal.ZERO
                adjvatOthersCnt = 0
                vatPayable = BigDecimal.ZERO
                netSales = BigDecimal.ZERO
            }
            val newTransactionShift = transactionShiftService.save(transactionShift)

            // update Terminal Status
            terminal.status = TerminalStatus.ShiftOpen
            terminal.transactionShift = newTransactionShift
            terminalService.save(terminal)
            println("Cashier Shift opened...")
            result.processed = true
            result.errorMessage = ""

        } else {
            println("Error opening Cashier Shift...")
            result.processed = false
            result.errorMessage = "Error opening Cashier Shift."
        }

        return result
    }

    @Transactional
    fun closeShift(terminalCode: String, username: String): ProcessDto {
        val result = ProcessDto()

        println("Closing Cashier Shift...")
        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        val cashierUser = userAccessService.getUserAccess(terminal!!.transactionShift!!.cashier!!.id)
        if (terminal != null && userAccess != null && cashierUser != null) {

            val transactionShift = transactionShiftService.getTransactionShift(terminal.transactionShift!!.id!!)
            if (transactionShift != null) {
                transactionShift.closedBy = userAccess
                transactionShift.closedAt = utilityService.getNow()
                transactionShiftService.save(transactionShift)

                // update Terminal Status
                terminal.status = TerminalStatus.DayOpen
                terminal.transactionShift = null
                terminal.lastTransactionShift = transactionShift
                terminalService.save(terminal)
                result.processed = true
                result.errorMessage = ""

            }  else {
                println("Error closing Cashier Shift...")
                result.processed = false
                result.errorMessage = "Error closing Cashier Shift."
            }

        } else {
            println("Error closing Cashier Shift...")
            result.processed = false
            result.errorMessage = "Error closing Cashier Shift."
        }

        return result
    }

    @Transactional
    fun closeDay(terminalCode: String, username: String): ProcessDto {
        val result = ProcessDto()

        println("Closing Transaction Day...")
        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        if (terminal != null && userAccess != null) {

            val transactionDay = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
            if (transactionDay != null) {
                transactionDay.closedBy = userAccess
                transactionDay.closedAt = utilityService.getNow()
                transactionDayService.save(transactionDay)

                // update Terminal Status
                terminal.status = TerminalStatus.DayClose
                terminal.transactionDay = null
                terminal.lastTransactionDay = transactionDay
                terminalService.save(terminal)
                result.processed = true
                result.errorMessage = ""

            }  else {
                println("Error closing Transaction Day...")
                result.processed = false
                result.errorMessage = "Error closing Transaction Day."
            }

        }  else {
            println("Error closing Transaction Day...")
            result.processed = false
            result.errorMessage = "Error closing Transaction Day."
        }

        return  result
    }

    @Transactional
    fun reopenDay(terminalCode: String, username: String): ProcessDto {
        val result = ProcessDto()

        println("Reopening Transaction Day...")
        val terminal = terminalService.getTerminal(terminalCode)
        val userAccess = userAccessService.getUserAccess(username)
        if (terminal != null && userAccess != null) {

            // check if terminal status is DayClose and lastTransactionDay is not null
            if (terminal.status == TerminalStatus.DayClose && terminal.lastTransactionDay != null) {
                val transactionDay = transactionDayService.getTransactionDay(terminal.lastTransactionDay!!.id!!)

                if (transactionDay != null) {
                    transactionDay.closedBy = null
                    transactionDay.closedAt = null
                    transactionDayService.save(transactionDay)

                    // update Terminal Status
                    terminal.status = TerminalStatus.DayOpen
                    terminal.transactionDay = transactionDay
                    terminal.lastTransactionDay = transactionDayService.getPreviousTransactionDay(terminal, transactionDay)
                    terminalService.save(terminal)
                    result.processed = true
                    result.errorMessage = ""

                }  else {
                    println("Error reopening Transaction Day...")
                    result.processed = false
                    result.errorMessage = "Error reopening Transaction Day."
                }
            }

        }  else {
            println("Error closing Transaction Day...")
            result.processed = false
            result.errorMessage = "Error closing Transaction Day."
        }

        return  result
    }

    @Transactional
    fun voidOr(terminalCode: String, username: String, orNo: Int): VoidTransaction? {
        var result: VoidTransaction? = null

        val terminal = terminalService.getTerminal(terminalCode)
        val user = userAccessService.getUserAccess(username)
        if (terminal != null && user != null) {
            val shift = transactionShiftService.getTransactionShift(terminal.transactionShift!!.id!!)
            if (shift != null) {
                val transaction = retailTransactionService.getRetailTransactionByTerminalAndOrNo(terminal, orNo)
                if (transaction != null) {
                    val transNo = terminal.lastTransNo!! + 1
                    val voidNo = terminal.lastVoidNo!! + 1
                    val voidTransaction = VoidTransaction().apply {
                        this.terminal = terminal
                        transactionShift = shift
                        this.voidNo = voidNo
                        voidDate = utilityService.getNow()
                        voidedAmount = (transaction.totalAmount!! - transaction.vat!!)
                            .setScale(2, RoundingMode.HALF_UP)
                        voidedVat = transaction.vat
                        refOrNo = transaction.orNo
                        this.transNo = transNo
                        reprintNo = 0
                    }
                    val newVoidTransaction = voidTransactionService.save(voidTransaction)
                    result = newVoidTransaction

                    terminal.lastTransNo = transNo
                    terminal.lastVoidNo = voidNo
                    terminalService.save(terminal)

                    posTransactionService.updateVoidCounters(voidTransaction)
                }
            }
        }

        return result
    }

}