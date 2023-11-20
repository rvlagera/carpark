package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.dto.DispenserReportDto
import dev.themobileapps.cp3.core.model.RetailTransaction
import dev.themobileapps.cp3.core.model.Terminal
import org.springframework.stereotype.Service
import java.io.File

@Service
class DispenserReportService(
    private val terminalService: TerminalService,
    private val retailTransactionService: RetailTransactionService,
    private val printerService: PrinterService,
    private val utilityService: UtilityService
) {

    fun printQrCode(terminalCode: String, request: DispenserReportDto) {
        val terminal = terminalService.getTerminal(terminalCode)
        val transaction = retailTransactionService.getRetailTransaction(request.transactionId)
        if (terminal != null && transaction != null) {
            val file = File(request.templateFile)
            val lines = file.readLines()

            val parsedLines: List<String> = parseDispenserTemplate(lines, terminal, transaction, request.qrCodeContent)
            if (parsedLines.isNotEmpty()) {
                printerService.printReport(parsedLines, request.printerPort)
            }
        }
    }

    fun parseDispenserTemplate(lines: List<String>, terminal: Terminal, transaction: RetailTransaction, qrContent: String): List<String> {
        val parsedLines: MutableList<String> = mutableListOf()

        for (line in lines) {
            var parsedLine = line
            parsedLine =
                if (parsedLine.contains("%%TERMINAL_NAME%%"))
                    parsedLine.replace("%%TERMINAL_NAME%%", terminal.code!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%CARD_UID%%"))
                    parsedLine.replace("%%CARD_UID%%", transaction.cardUid!!)
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TIME_OF_ENTRY%%"))
                    parsedLine.replace("%%DATE_IN%%", utilityService.formatDate(transaction.timeOfEntry))
                else parsedLine
            parsedLine =
                if (parsedLine.contains("%%TIME_OF_ENTRY%%"))
                    parsedLine.replace("%%TIME_IN%%", utilityService.formatTime(transaction.timeOfEntry))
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