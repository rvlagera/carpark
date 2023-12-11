package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.dto.PosReportDto
import dev.themobileapps.cp3.core.enums.RetailTransactionStatus
import dev.themobileapps.cp3.core.service.*
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.service.CustomerDisplayService
import dev.themobileapps.cp3.pos.view.CashierView
import dev.themobileapps.cp3.pos.view.LostTicketView
import dev.themobileapps.cp3.pos.view.ScanTicketView
import dev.themobileapps.cp3.pos.view.OffsitePosView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.springframework.stereotype.Controller
import java.math.BigDecimal
import java.time.Duration
import java.time.LocalDateTime
import javax.swing.JOptionPane

@Controller
class OffsitePosController(
    private val properties: AppProperties,
    private val qrCodeService: QrCodeService,
    private val retailTransactionService: RetailTransactionService,
    private val parkerTypeService: ParkerTypeService,
    private val computationService: ComputationService,
    private val terminalService: TerminalService,
    private val userAccessService: UserAccessService,
    private val transactionDayService: TransactionDayService,
    private val posService: PosService,
    private val posReportService: PosReportService,
    private val utilityService: UtilityService,
    private val customerDisplayService: CustomerDisplayService
) {

    var processing = false
    val initialDispenser: Byte = 0x02
    val initialPos: Byte = 0x03

    fun clearCustomerDisplay() {
        customerDisplayService.clearDisplay()
    }

    fun newTransaction(view: OffsitePosView) {
        val terminal = terminalService.getTerminal(properties.terminal)
        if (terminal != null) {
            val day = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
            if (day != null) {
                val duration = Duration.between(day.openedAt!!, utilityService.getNow())
                if (duration.toHours() <= properties.transactionDayMaxHours.toLong()) {
                    clearDisplay(view)
                    ScanTicketView(view)

                } else {
                    JOptionPane.showConfirmDialog(view.frame, "Exceeded maximum hours per Transaction Day.\n" +
                            "Opened since ${utilityService.formatDate(day.openedAt!!, "MM/dd/yyyy HH:mm a")}.\n\n" +
                            "Create a new Transaction Day.", "New Transaction", JOptionPane.DEFAULT_OPTION)
                }


            }
        }
    }

    fun lostTicket(view: OffsitePosView) {
        LostTicketView(view)
    }

    fun updateDisplay(view: OffsitePosView) {
        if (view.posInfo.processed) {
            val transaction = view.posInfo.transaction
            if (transaction != null) {
                view.txtTimeOfEntry.text = utilityService.formatDate(transaction.timeOfEntry,
                    "MM/dd/yyyy hh:mm a")
                view.txtPlateNo.text = transaction.plateNo
                view.txtTotalAmount.value = transaction.totalAmount
                view.txtAmountTendered.value = transaction.amountTendered
                view.txtChangeDue.value = transaction.changeDue

            }
        }
    }

    fun saveAndPrint(view: OffsitePosView) {
        CoroutineScope(Dispatchers.Default).launch {
            // retrieve transaction record
            val transaction = view.transaction
            if (transaction != null) {
                val cashier = userAccessService.getUserAccess(properties.user)
                // update values
                transaction.plateNo = view.txtPlateNo.text
                transaction.amountTendered = BigDecimal(view.txtAmountTendered.value.toString())
                transaction.changeDue = BigDecimal(view.txtChangeDue.value.toString())
                transaction.status = RetailTransactionStatus.Paid
                transaction.cashier = cashier
                posService.updatePayment(properties.terminal, properties.user, transaction)

                // print receipt
                // compute qr code content
                var qrCodeContent = "${transaction.cardUid!!}|${properties.terminal}|" +
                        utilityService.formatDate(transaction.timeOfEntry, "MM/dd/yyyy HH:mm")
                qrCodeContent += "|" + qrCodeService.getQrValidationCode(
                    baseSeed = transaction.cardUid!!,
                    initial = initialPos,
                    content = qrCodeContent
                ).takeLast(properties.validationCodeLen)
                qrCodeContent = ">>>$qrCodeContent"

                // print qr
                println("Printing QR Code...")
                posReportService.printReceipt(
                    terminalCode = properties.terminal,
                    username = properties.user,
                    request = PosReportDto(
                        transactionId = transaction.id!!,
                        templateFolder = properties.templateFolder,
                        eReportFolder = properties.eReportFolder,
                        qrContent = qrCodeContent,
                        printerPort = properties.printerPort,
                        reprint = false,
                        paymentGracePeriod = properties.paymentGracePeriod,
                        openCashDrawer = properties.openCashDrawer
                    )
                )

                // clear display
                view.transaction = null
                view.txtTimeOfEntry.text = ""
                view.txtPlateNo.text = ""
                view.txtTotalAmount.value = BigDecimal.ZERO
                view.txtAmountTendered.value = BigDecimal.ZERO
                view.txtChangeDue.value = BigDecimal.ZERO
            }

        }
    }

    fun reprintOr(view: OffsitePosView) {
        if (view.posInfo.processed) {
            val transaction = view.posInfo.transaction
            if (transaction != null) {
                val confirm = JOptionPane.showConfirmDialog(
                    view.frame, "Reprint O.R. (${transaction.orNo})?",
                    "Reprint O.R.", JOptionPane.YES_NO_OPTION
                )
                if (confirm == JOptionPane.YES_OPTION) {
                    transaction.reprintNo = transaction.reprintNo!! + 1
                    retailTransactionService.save(transaction)

                    // compute qr code content
                    var qrCodeContent = "${transaction.cardUid!!}|${properties.terminal}|" +
                            utilityService.formatDate(transaction.timeOfEntry, "MM/dd/yyyy HH:mm")
                    qrCodeContent += "|" + qrCodeService.getQrValidationCode(
                        baseSeed = transaction.cardUid!!,
                        initial = initialPos,
                        content = qrCodeContent
                    ).takeLast(properties.validationCodeLen)
                    qrCodeContent = ">>>$qrCodeContent"

                    // print qr
                    println("Printing O.R...")
                    posReportService.printReceipt(terminalCode = properties.terminal,
                        username = properties.user,
                        request = PosReportDto(
                            transactionId = transaction.id!!,
                            eReportFolder = properties.eReportFolder,
                            templateFolder = properties.templateFolder,
                            qrContent = qrCodeContent,
                            printerPort = properties.printerPort,
                            reprint = true,
                            paymentGracePeriod = properties.paymentGracePeriod,
                            openCashDrawer = ""
                        )
                    )

                }

            }

        } else {
            JOptionPane.showConfirmDialog(
                view.frame, "No payment transaction.",
                "Reprint O.R.", JOptionPane.DEFAULT_OPTION
            )
        }
    }

    fun recomputeChangeDue(view: OffsitePosView) {
        println(BigDecimal(view.txtTotalAmount.value.toString()))
        println(BigDecimal(view.txtAmountTendered.value.toString()))
        view.txtChangeDue.value = BigDecimal(view.txtAmountTendered.value.toString()) -
                BigDecimal(view.txtTotalAmount.value.toString())

    }

    fun closeView(view: OffsitePosView) {
        CashierView()
        view.frame.isVisible = false
        view.frame.dispose()

        customerDisplayService.clearDisplay()
    }

    fun clearDisplay(view: OffsitePosView) {
        view.txtTimeOfEntry.text = ""
        view.txtPlateNo.text = ""
        view.txtTotalAmount.value = 0.0
        view.txtAmountTendered.value = 0.0
        view.txtChangeDue.value = 0.0
    }

}