package dev.themobileapps.cp3.pos.controller

import dev.themobileapps.cp3.core.dto.PosReportDto
import dev.themobileapps.cp3.core.service.PosReportService
import dev.themobileapps.cp3.pos.config.AppProperties
import dev.themobileapps.cp3.pos.view.SupervisorReportView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.springframework.stereotype.Controller
import javax.swing.JOptionPane

@Controller
class SupervisorReportController(
    private val properties: AppProperties,
    private val posReportService: PosReportService
) {

    fun shiftSummary(view: SupervisorReportView) {
        view.frame.isEnabled = false
        CoroutineScope(Dispatchers.Default).launch {
            val result = posReportService.printSalesSummary(
                terminalCode = properties.terminal,
                username = properties.user,
                request = PosReportDto(
                    transactionId = 0,
                    templateFolder = properties.templateFolder,
                    eReportFolder = properties.eReportFolder,
                    qrContent = "",
                    printerPort = properties.printerPort,
                    reprint = false,
                    paymentGracePeriod = 0,
                    openCashDrawer = ""
                )
            )
            if (result.processed) {
                JOptionPane.showConfirmDialog(view.frame, "Report processed.",
                    "Supervisor Report", JOptionPane.DEFAULT_OPTION)
            } else {
                JOptionPane.showConfirmDialog(view.frame, "ERROR: ${result.errorMessage}",
                    "Supervisor Report", JOptionPane.DEFAULT_OPTION)
            }
            view.frame.isEnabled = true
        }
    }

    fun xReading(view: SupervisorReportView) {
        view.frame.isEnabled = false
        CoroutineScope(Dispatchers.Default).launch {
            val result = posReportService.printXReading(
                terminalCode = properties.terminal,
                username = properties.user,
                request = PosReportDto(
                    transactionId = 0,
                    templateFolder = properties.templateFolder,
                    eReportFolder = properties.eReportFolder,
                    qrContent = "",
                    printerPort = properties.printerPort,
                    reprint = false,
                    paymentGracePeriod = 0,
                    openCashDrawer = ""
                )
            )
            if (result.processed) {
                JOptionPane.showConfirmDialog(view.frame, "Report processed.",
                    "Supervisor Report", JOptionPane.DEFAULT_OPTION)
            } else {
                JOptionPane.showConfirmDialog(view.frame, "ERROR: ${result.errorMessage}",
                    "Supervisor Report", JOptionPane.DEFAULT_OPTION)
            }
            view.frame.isEnabled = true
        }
    }

    fun zReading(view: SupervisorReportView) {
        view.frame.isEnabled = false
        CoroutineScope(Dispatchers.Default).launch {
            val result = posReportService.printZReading(
                terminalCode = properties.terminal,
                username = properties.user,
                request = PosReportDto(
                    transactionId = 0,
                    templateFolder = properties.templateFolder,
                    eReportFolder = properties.eReportFolder,
                    qrContent = "",
                    printerPort = properties.printerPort,
                    reprint = false,
                    paymentGracePeriod = 0,
                    openCashDrawer = ""
                )
            )
            if (result.processed) {
                JOptionPane.showConfirmDialog(view.frame, "Report processed.",
                    "Supervisor Report", JOptionPane.DEFAULT_OPTION)
            } else {
                JOptionPane.showConfirmDialog(view.frame, "ERROR: ${result.errorMessage}",
                    "Supervisor Report", JOptionPane.DEFAULT_OPTION)
            }
            view.frame.isEnabled = true
        }
    }

    fun eJournal(view: SupervisorReportView) {
        view.frame.isEnabled = false
        CoroutineScope(Dispatchers.Default).launch {
            val result = posReportService.printEJournal(
                terminalCode = properties.terminal,
                username = properties.user,
                request = PosReportDto(
                    transactionId = 0,
                    templateFolder = properties.templateFolder,
                    eReportFolder = properties.eReportFolder,
                    qrContent = "",
                    printerPort = properties.printerPort,
                    reprint = false,
                    paymentGracePeriod = 0,
                    openCashDrawer = ""
                )
            )
            if (result.processed) {
                JOptionPane.showConfirmDialog(view.frame, "Report processed.",
                    "Supervisor Report", JOptionPane.DEFAULT_OPTION)
            } else {
                JOptionPane.showConfirmDialog(view.frame, "ERROR: ${result.errorMessage}",
                    "Supervisor Report", JOptionPane.DEFAULT_OPTION)
            }
            view.frame.isEnabled = true
        }
    }
}