package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.dto.PosReportDto
import dev.themobileapps.cp3.core.model.Terminal
import dev.themobileapps.cp3.core.service.PosReportService
import dev.themobileapps.cp3.core.service.QrCodeService
import dev.themobileapps.cp3.core.service.RetailTransactionService
import dev.themobileapps.cp3.core.service.TerminalService
import dev.themobileapps.cp3.core.service.UtilityService
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.CashierView
import dev.themobileapps.cp3.pos.view.ReprintOrView
import dev.themobileapps.cp3.pos.view.ReprintVoidView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.springframework.stereotype.Controller
import java.awt.Dialog
import javax.swing.JOptionPane

@Controller
class CashierController(
    private val properties: AppProperties,
    private val retailTransactionService: RetailTransactionService,
    private val posReportService: PosReportService,
    private val terminalService: TerminalService,
    private val qrCodeService: QrCodeService,
    private val utilityService: UtilityService
) {

    val initialPos: Byte = 0x03

    fun reprintOr(view: CashierView) {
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

    fun reprintVoid(view: CashierView) {
        val reprintVoidView = ReprintVoidView(view.frame, "${properties.appTitle} - Reprint Void")
        reprintVoidView.modalityType = Dialog.ModalityType.APPLICATION_MODAL
        val result = reprintVoidView.showDialog()
        if (result.proceed) {
            CoroutineScope(Dispatchers.Default).launch {
                println("Reprint Void...")
            }
        }
    }
}