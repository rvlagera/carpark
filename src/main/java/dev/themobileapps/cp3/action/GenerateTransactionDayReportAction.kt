package dev.themobileapps.cp3.action

import dev.themobileapps.cp3.model.ParkerType
import dev.themobileapps.cp3.model.Terminal
import dev.themobileapps.cp3.model.TransactionDay
import dev.themobileapps.cp3.service.PosReportService
import dev.themobileapps.cp3.utility.Common
import dev.themobileapps.cp3.utility.EntityUtil
import org.openxava.actions.IForwardAction
import org.openxava.actions.ViewBaseAction
import java.io.File
import java.util.*

class GenerateTransactionDayReportAction : ViewBaseAction(), IForwardAction {

    private var terminal: Terminal? = null
    private var transactionDay: TransactionDay? = null
    private var dateGenerated = Date()

    override fun execute() {
        val terminalId = view.getValue("terminal.id") as? Int ?: 0
        terminal = EntityUtil.find(Terminal::class.java, terminalId)
        val transactionDayId = view.getValue("transactionDay.id") as? Int ?: 0
        transactionDay = EntityUtil.find(TransactionDay::class.java, transactionDayId)

        if (terminal == null) {
            addError("terminal_required", "Terminal is required")
            return
        }
        if (transactionDay == null) {
            addError("transaction_day_required", "Transaction Day is required")
            return
        }

        if (process()) {
            addMessage("report_success", "Transaction Day Report")
        } else {
            addError("report_error", "Transaction Day Report")
        }
    }

    private fun process(): Boolean {
        var result = false

        // read content of reports/z_reading.txt
        var lines = this::class.java.classLoader.getResource("reports/z_reading.txt")?.readText()?.lines() ?: emptyList()
        lines = PosReportService.parseZReading(lines, transactionDay!!, terminal!!)

        // create result file
        val file = File(Common.getReportSavePath(), getFilename())
        file.writeText(lines.joinToString(System.lineSeparator()))

        result = true

        return result
    }

    private fun getFilename(): String {
        val filename =
            "Transaction_Day_Report_${Common.formatDate(dateGenerated, "yyyyMMdd_HHmmss")}"
        return filename.replace("([^a-zA-Z0-9]|\\s)+".toRegex(), "_") + ".txt"
    }

    override fun getForwardURI(): String {
        return ("/DownloadGeneratedFile" +
                "?path=" + Common.getReportSavePath() +
                "&filename=" + getFilename()).replace("\\", "/")
    }

    override fun inNewWindow(): Boolean {
        return false
    }

}