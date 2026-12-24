package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.dto.PosReportDto
import dev.themobileapps.cp3.core.enums.TerminalStatus
import dev.themobileapps.cp3.core.service.*
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.service.DatabaseBackupService
import dev.themobileapps.cp3.pos.view.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import org.springframework.stereotype.Controller
import java.awt.Dialog
import java.io.File
import java.text.DecimalFormat
import javax.swing.JOptionPane

@Controller
class SupervisorController(
    private val properties: AppProperties,
    private val databaseBackupService: DatabaseBackupService,
    private val supervisorService: SupervisorService,
    private val terminalService: TerminalService,
    private val retailTransactionService: RetailTransactionService,
    private val voidTransactionService: VoidTransactionService,
    private val posReportService: PosReportService,
    private val qrCodeService: QrCodeService,
    private val utilityService: UtilityService,
    private val rateVerificationService: RateVerificationService
) {

    val initialPos: Byte = 0x03

    fun openDay(view: SupervisorView) {
        val confirm = JOptionPane.showConfirmDialog(view.frame, "Open Transaction Day?",
            "Open Transaction Day", JOptionPane.YES_NO_OPTION)
        if (confirm == JOptionPane.YES_OPTION) {
            CoroutineScope(Dispatchers.Default).launch {
                val processResult = supervisorService.openDay(
                    terminalCode = properties.terminal,
                    username = properties.user
                )
                if (processResult.processed) {
                    setHeaderDisplayAndButtonStatus(view)
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame, "Transaction Day opened.",
                            "Open Transaction Day", JOptionPane.DEFAULT_OPTION)
                    }
                } else {
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame, processResult.errorMessage,
                            "Open Transaction Day", JOptionPane.ERROR_MESSAGE)
                    }
                }
            }
        }
    }

    fun openShift(view: SupervisorView) {
        val openShiftView = OpenShiftView(view.frame, "${properties.appTitle} - Open Cashier Shift")
        openShiftView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
        val result = openShiftView.showDialog()
        if (result.proceed) {
            val confirm = JOptionPane.showConfirmDialog(view.frame, "Open Cashier Shift (${result.cashier} - ${result.cashFund})?",
                "Open Cashier Shift", JOptionPane.YES_NO_OPTION)
            if (confirm == JOptionPane.YES_OPTION) {
                CoroutineScope(Dispatchers.Default).launch {
                    val processResult = supervisorService.openShift(
                        terminalCode = properties.terminal,
                        username = properties.user,
                        cashier = result.cashier,
                        cashFund = result.cashFund
                    )
                    if (processResult.processed) {
                        setHeaderDisplayAndButtonStatus(view)
                        CoroutineScope(Dispatchers.Swing).launch {
                            JOptionPane.showConfirmDialog(view.frame, "Cashier Shift opened.",
                                "Open Cashier Shift", JOptionPane.DEFAULT_OPTION)
                        }
                    } else {
                        CoroutineScope(Dispatchers.Swing).launch {
                            JOptionPane.showConfirmDialog(view.frame, processResult.errorMessage,
                                "Open Cashier Shift", JOptionPane.ERROR_MESSAGE)
                        }
                    }
                }
            }
        }
    }

    fun closeShift(view: SupervisorView) {
        val confirm = JOptionPane.showConfirmDialog(view.frame, "Close Cashier Shift (${properties.user})?",
            "Close Cashier Shift", JOptionPane.YES_NO_OPTION)
        if (confirm == JOptionPane.YES_OPTION) {
            CoroutineScope(Dispatchers.Default).launch {
                val processResult = supervisorService.closeShift(
                    terminalCode = properties.terminal,
                    username = properties.user
                )
                if (processResult.processed) {
                    setHeaderDisplayAndButtonStatus(view)
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame, "Cashier Shift closed.",
                            "Close Cashier Shift", JOptionPane.ERROR_MESSAGE)
                    }
                } else {
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame, processResult.errorMessage,
                            "Close Cashier Shift", JOptionPane.ERROR_MESSAGE)
                    }
                }
            }
        }
    }

    fun closeDay(view: SupervisorView) {
        val confirm = JOptionPane.showConfirmDialog(view.frame, "Close Transaction Day?",
            "Close Transaction Day", JOptionPane.YES_NO_OPTION)
        if (confirm == JOptionPane.YES_OPTION) {
            CoroutineScope(Dispatchers.Default).launch {
                val processResult = supervisorService.closeDay(properties.terminal, properties.user)
                if (processResult.processed) {
                    setHeaderDisplayAndButtonStatus(view)
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame, "Transaction Day closed.",
                            "Close Transaction Day", JOptionPane.DEFAULT_OPTION)
                    }
                } else {
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame, processResult.errorMessage,
                            "Close Transaction Day", JOptionPane.ERROR_MESSAGE)
                    }
                }
            }
        }
    }

    fun reopenDay(view: SupervisorView) {
        val confirm = JOptionPane.showConfirmDialog(view.frame, "Reopen Transaction Day?",
            "Reopen Transaction Day", JOptionPane.YES_NO_OPTION)
        if (confirm == JOptionPane.YES_OPTION) {
            CoroutineScope(Dispatchers.Default).launch {
                val processResult = supervisorService.reopenDay(properties.terminal, properties.user)
                if (processResult.processed) {
                    setHeaderDisplayAndButtonStatus(view)
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame, "Transaction Day reopened.",
                            "Reopen Transaction Day", JOptionPane.DEFAULT_OPTION)
                    }
                } else {
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame, processResult.errorMessage,
                            "Reopen Transaction Day", JOptionPane.ERROR_MESSAGE)
                    }
                }
            }
        }
    }

    fun reports(view: SupervisorView) {
        SupervisorReportView()
        view.frame.dispose()
    }

    fun reprintOr(view: SupervisorView) {
        val reprintOrView = ReprintOrView(view.frame, "${properties.appTitle} - Reprint O.R.")
        reprintOrView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
        val result = reprintOrView.showDialog()
        if (result.proceed) {
            val terminal = terminalService.getTerminal(properties.terminal)
            val transaction = retailTransactionService.getRetailTransactionByTerminalAndOrNo(terminal, result.orNo.toInt())

            if (transaction != null) {
                val confirm = JOptionPane.showConfirmDialog(
                    view.frame, "Reprint O.R. (${result.orNo})?",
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
                            templateFolder = properties.templateFolder,
                            eReportFolder = properties.eReportFolder,
                            qrContent = qrCodeContent,
                            printerPort = properties.printerPort,
                            reprint = true,
                            paymentGracePeriod = properties.paymentGracePeriod,
                            openCashDrawer = ""
                        )
                    )

                }

            }
        }
    }

    fun voidOr(view: SupervisorView) {
        val voidOrView = VoidOrView(view.frame, "${properties.appTitle} - Void O.R.")
        voidOrView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
        val result = voidOrView.showDialog()
        if (result.proceed) {
            val terminal = terminalService.getTerminal(properties.terminal)
            val transaction = retailTransactionService.getRetailTransactionByTerminalAndOrNo(terminal, result.orNo.toInt())
            if (transaction != null) {
                val dupVoidTransaction = voidTransactionService.getVoidTransactionByRefOrNo(transaction.orNo)
                if (dupVoidTransaction == null) {
                    val confirm = JOptionPane.showConfirmDialog(
                        view.frame, "Void O.R. (O.R. No. ${transaction.orNo} - " +
                                "Amount ${DecimalFormat("##,##0.00").format(transaction.totalAmount)})?",
                        "Void O.R.", JOptionPane.YES_NO_OPTION
                    )
                    if (confirm == JOptionPane.YES_OPTION) {
                        val voidTransaction = supervisorService.voidOr(properties.terminal, properties.user, transaction.orNo!!)

                        if (voidTransaction != null) {
                            // print void
                            println("Printing Void...")
                            posReportService.printVoid(
                                terminalCode = properties.terminal,
                                username = properties.user,
                                request = PosReportDto(
                                    transactionId = voidTransaction.id!!,
                                    templateFolder = properties.templateFolder,
                                    eReportFolder = properties.eReportFolder,
                                    qrContent = "",
                                    printerPort = properties.printerPort,
                                    reprint = false,
                                    paymentGracePeriod = 0,
                                    openCashDrawer = ""
                                )
                            )
                        }
                    }
                } else {
                    JOptionPane.showConfirmDialog(view.frame, "O.R. No. ${transaction.orNo} already voided.",
                        "Void O.R.", JOptionPane.DEFAULT_OPTION)
                }
            }
        }
    }

    fun reprintVoid(view: SupervisorView) {
        val reprintVoidView = ReprintOrView(view.frame, "${properties.appTitle} - Reprint Void")
        reprintVoidView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
        val result = reprintVoidView.showDialog()
        if (result.proceed) {
            val voidTransaction = voidTransactionService.getVoidTransactionByRefOrNo(result.orNo.toInt())

            if (voidTransaction != null) {
                val confirm = JOptionPane.showConfirmDialog(
                    view.frame, "Reprint Void (${voidTransaction.refOrNo})?",
                    "Reprint Void", JOptionPane.YES_NO_OPTION
                )
                if (confirm == JOptionPane.YES_OPTION) {
                    voidTransaction.reprintNo = voidTransaction.reprintNo!! + 1
                    voidTransactionService.save(voidTransaction)

                    // print qr
                    println("Printing Void...")
                    posReportService.printVoid(terminalCode = properties.terminal,
                        username = properties.user,
                        request = PosReportDto(
                            transactionId = voidTransaction.id!!,
                            templateFolder = properties.templateFolder,
                            eReportFolder = properties.eReportFolder,
                            qrContent = "",
                            printerPort = properties.printerPort,
                            reprint = true,
                            paymentGracePeriod = 0,
                            openCashDrawer = ""
                        )
                    )

                }

            }
        }
    }

    fun backupDatabase(view: SupervisorView) {
        val confirm = JOptionPane.showConfirmDialog(view.frame, "Backup database in local drive?",
            "Backup Database", JOptionPane.YES_NO_OPTION)
        if (confirm == JOptionPane.YES_OPTION) {
            view.frame.isEnabled = false
            CoroutineScope(Dispatchers.IO).launch {
                val result = databaseBackupService.backup()
                CoroutineScope(Dispatchers.Swing).launch {
                    if (result.completed) {
                        JOptionPane.showMessageDialog(view.frame,
                            "Database backup completed.\n\n${result.message}",
                            "Backup Database", JOptionPane.INFORMATION_MESSAGE)
                    } else {
                        JOptionPane.showMessageDialog(view.frame,
                            "Database backup FAILED.\n\n${result.message}",
                            "Backup Database", JOptionPane.ERROR_MESSAGE)
                    }
                    view.frame.isEnabled = true
                }
            }
        }
    }

    fun testParkingRate(view: SupervisorView) {
        val testParkingRateView = TestParkingRateView(
            view.frame,
            "${properties.appTitle} - Test Parking Rate"
        )
        testParkingRateView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
        testParkingRateView.showDialog()
    }

    fun verifyParkingRate(view: SupervisorView) {
        val confirm = JOptionPane.showConfirmDialog(view.frame,
            "Verify parking rate configuration and save a status report?",
            "Verify Parking Rate", JOptionPane.YES_NO_OPTION)
        if (confirm == JOptionPane.YES_OPTION) {
            view.frame.isEnabled = false
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val now = utilityService.getNow()
                    val statuses = rateVerificationService.verify()
                    val report = rateVerificationService.buildReport(
                        statuses = statuses,
                        generatedAt = utilityService.formatDate(now, "MM/dd/yyyy hh:mm a"),
                        terminal = properties.terminal
                    )
                    val filename = "parking_rate_status_${utilityService.formatDate(now, "yyyyMMddHHmm")}.txt"
                    val file = File(filename)
                    file.writeText(report)

                    val totalIssues = statuses.sumOf { it.issueCount }
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame,
                            "Parking rate status saved to:\n${file.absolutePath}\n\n$totalIssues issue(s) found.",
                            "Verify Parking Rate", JOptionPane.DEFAULT_OPTION)
                        view.frame.isEnabled = true
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    CoroutineScope(Dispatchers.Swing).launch {
                        JOptionPane.showConfirmDialog(view.frame,
                            "Error verifying parking rate: ${e.message}",
                            "Verify Parking Rate", JOptionPane.ERROR_MESSAGE)
                        view.frame.isEnabled = true
                    }
                }
            }
        }
    }

    fun setHeaderDisplayAndButtonStatus(view: SupervisorView) {
        CoroutineScope(Dispatchers.Default).launch {
            val terminal = terminalService.getTerminal(properties.terminal)
            if (terminal != null) {
                CoroutineScope(Dispatchers.Swing).launch {
                    when (terminal.status!!) {
                        TerminalStatus.DayClose -> {
                            view.lblHeader.text = "Transaction Day Close"
                            view.btnOpenDay.isEnabled = true
                            view.btnOpenShift.isEnabled = false
                            view.btnCloseShift.isEnabled = false
                            view.btnCloseDay.isEnabled = false
                            view.btnReopen.isEnabled = true
                        }
                        TerminalStatus.DayOpen -> {
                            view.lblHeader.text = "Transaction Day Open"
                            view.btnOpenDay.isEnabled = false
                            view.btnOpenShift.isEnabled = true
                            view.btnCloseShift.isEnabled = false
                            view.btnCloseDay.isEnabled = true
                            view.btnReopen.isEnabled = false
                        }
                        TerminalStatus.ShiftOpen -> {
                            view.lblHeader.text = "Transaction Shift Open"
                            view.btnOpenDay.isEnabled = false
                            view.btnOpenShift.isEnabled = false
                            view.btnCloseShift.isEnabled = true
                            view.btnCloseDay.isEnabled = false
                            view.btnReopen.isEnabled = false
                        }
                    }
                }
            }
        }
    }
}
