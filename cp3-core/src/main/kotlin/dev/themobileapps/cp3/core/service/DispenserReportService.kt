package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.Terminal
import org.springframework.stereotype.Service
import java.io.File

@Service
class DispenserReportService(
    val terminalService: TerminalService,
    val retailTransactionService: RetailTransactionService,
    val printerService: PrinterService
) {

    fun printQrCode(terminalCode: String, transactionId: Int, dispenserTemplate: String, qrContent: String,
                    printerPort: String) {
        val terminal = terminalService.getTerminal(terminalCode)
        val transaction = retailTransactionService.getRetailTransaction(transactionId)
        if (terminal != null && transaction != null) {
            val file = File(dispenserTemplate)
            val lines = file.readLines()

            val parsedLines: List<String> = parseDispenserTemplate(lines, terminal, qrContent)
            if (parsedLines.isNotEmpty()) {
                printerService.printReport(parsedLines, printerPort)
            }
        }
    }

    fun parseDispenserTemplate(lines: List<String>, terminal: Terminal, qrContent: String): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        for (line in lines) {
            var parsedLine = line
            parsedLine =
                if (parsedLine.contains("%%TERMINAL_NAME%%"))
                    parsedLine.replace("%%TERMINAL_NAME%%", terminal.code!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%QR_CODE%%"))
                    parsedLine.replace("%%QR_CODE%%", "<<qr:$qrContent>>")
                else parsedLine
            parsedLines.add(parsedLine)
        }

        return parsedLines
    }
}