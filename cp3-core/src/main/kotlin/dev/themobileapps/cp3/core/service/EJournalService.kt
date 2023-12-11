package dev.themobileapps.cp3.core.service

import dev.themobileapps.cp3.core.model.Terminal
import dev.themobileapps.cp3.core.model.TransactionDay
import org.springframework.stereotype.Service
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime

@Service
class EJournalService(
    val transactionDayService: TransactionDayService,
    val systemParameterService: SystemParameterService,
    val utilityService: UtilityService
) {

    fun saveReport(terminal: Terminal, lines: List<String>, folder: String, filename: String, includeStart: Int, includeEnd: Int) {
        var transactionDate: LocalDateTime? = null
        var day: TransactionDay? = null

        if (terminal.transactionDay != null) {
            day = transactionDayService.getTransactionDay(terminal.transactionDay!!.id!!)
            if (day != null) {
                transactionDate = day.openedAt
            } else {
                if (terminal.lastTransactionDay != null) {
                    day = transactionDayService.getTransactionDay(terminal.lastTransactionDay!!.id!!)
                    if (day != null) {
                        transactionDate = day.openedAt
                    }
                }
            }
        }
        if (transactionDate == null) return

        val ejFilename = "ejournal_${utilityService.formatDate(transactionDate, "yyyyMMdd")}.txt"

        try {
            val reportCopy = File(folder, filename)
            if (reportCopy.exists()) {
                reportCopy.delete()
            }
            val fos = FileOutputStream(reportCopy)
            val fosej = FileOutputStream(File(folder, ejFilename), true)
            var lineNo = 1
            for (line in lines) {
                val saveLine = "$line\n"
                fos.write(saveLine.toByteArray())
                if (includeStart > 0 && includeEnd > 0) {
                    if (lineNo in includeStart..includeEnd) {
                        fosej.write(saveLine.toByteArray())
                    }
                } else {
                    fosej.write(saveLine.toByteArray())
                }
                lineNo++
            }
            fos.close()

            val length = (systemParameterService.getParameterValue("Default Length of Report Separator") ?: "10").toInt()
            fosej.write("\n${">".repeat(length)}\n".toByteArray())
            fosej.close()

        } catch (e: Exception) {
            e.printStackTrace()
        }

    }
}