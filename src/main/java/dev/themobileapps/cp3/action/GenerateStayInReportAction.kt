package dev.themobileapps.cp3.action

import dev.themobileapps.cp3.enums.RetailTransactionStatus
import dev.themobileapps.cp3.model.ParkerType
import dev.themobileapps.cp3.model.RetailTransaction
import dev.themobileapps.cp3.service.ExcelReportService
import dev.themobileapps.cp3.service.Section
import dev.themobileapps.cp3.service.SystemParameterService
import dev.themobileapps.cp3.service.TableHeader
import dev.themobileapps.cp3.utility.Common
import dev.themobileapps.cp3.utility.EntityUtil
import org.openxava.actions.IForwardAction
import org.openxava.actions.ViewBaseAction
import org.openxava.jpa.XPersistence
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.*
import javax.persistence.EntityManager

class GenerateStayInReportAction : ViewBaseAction(), IForwardAction {

    private var cutoffDate: Date? = null
    private var parkerType: ParkerType? = null
    private var dateGenerated = Date()

    override fun execute() {
        cutoffDate = view.getValue("cutoffDate") as Date?
        val parkerTypeId = view.getValue("parkerType.id") as? Int ?: 0
        parkerType = EntityUtil.find(ParkerType::class.java, parkerTypeId)

        if (process()) {
            addMessage("report_success", "Stay In Report")
        } else {
            addError("report_error", "Stay In Report")
        }
    }

    private fun process(): Boolean {
        var result = false

        try {
            val report = ExcelReportService(Common.getReportSavePath() + getFilename())
            val sheetIndex = report.createSheet(
                name = "Stay In Report",
                columnWidths = listOf(
                    18, 15, 13,
                    15, 30
                ),
            )

            // write header
            val (headerRows, headerStyles) = buildSheetHeader()
            report.writeSection(
                sheetIndex = sheetIndex,
                data = headerRows,
                styles = headerStyles
            )

            // write table
            val (tableColumns, tableStyles) = buildTableHeader()
            report.createTable(
                sheetIndex = sheetIndex,
                headers = tableColumns,
                styles = tableStyles
            )

            // write records
            writeRecords(report, sheetIndex)

            // save report
            report.save()

            result = true
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return result
    }

    private fun writeRecords(report: ExcelReportService, sheetIndex: Int) {
        val records = populateRecords()
        for (record in records) {
            report.writeTableRow(
                sheetIndex = sheetIndex,
                data = record
            )
        }
    }

    private fun populateRecords(): List<List<Any?>> {
        val records = mutableListOf<List<Any?>>()

        val em: EntityManager = XPersistence.createManager()

        val sb = StringBuilder("SELECT rt FROM RetailTransaction rt WHERE rt.status = :status ")

        // cutoff date
        var cutoffCal: Calendar? = null
        if (cutoffDate != null) {
            cutoffCal = Calendar.getInstance().apply {
                time = cutoffDate!!
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            sb.append("AND rt.timeOfEntry >= :cutoffDate ")
        }

        // parker type
        if (parkerType != null) {
            sb.append("AND rt.parkerType = :parkerType ")
        }
        sb.append("ORDER BY rt.timeOfEntry ASC") // Order by payment time

        val query = em.createQuery(sb.toString(), RetailTransaction::class.java)
        query.setParameter("status", RetailTransactionStatus.Parked)
        if (cutoffCal != null) {
            query.setParameter("cutoffDate", cutoffCal.time)
        }
        if (parkerType != null) {
            query.setParameter("parkerType", parkerType)
        }

        val transactions = query.resultList
        for (transaction in transactions) {
            val record = mutableListOf<Any?>()
            record.add(Common.formatDate(transaction.timeOfEntry!!, "MM/dd/yyyy HH:mm"))
            record.add(transaction.plateNo ?: "")
            val durationMillis = Date().time - transaction.timeOfEntry!!.time
            val durationHours = BigDecimal(durationMillis.toDouble() / (1000 * 60 * 60))
                .setScale(1, RoundingMode.HALF_UP)
            record.add(durationHours.toDouble())
            record.add(transaction.parkerType?.code ?: "")
            record.add(transaction.notes ?: "")

            records.add(record)
        }

        if (em.isOpen) em.close()

        return records
    }

    private fun buildTableHeader(): TableHeader {
        return TableHeader(
            listOf(
                "Entry Date/Time", "Plate No.", "Duration (hr)",
                "Parker Type", "Notes"
            ),
            listOf(
                "c", "l", "r,a",
                "l", "l"
            )
        )
    }

    private fun buildSheetHeader(): Section {
        val rows = mutableListOf<List<Any?>>()
        val styles = mutableListOf<List<Any?>>()

        rows.add(listOf(SystemParameterService.getParameterValue("Facility Name") ?: ""))
        styles.add(listOf("b"))

        rows.add(listOf(SystemParameterService.getParameterValue("Facility Address") ?: ""))
        styles.add(listOf())

        rows.add(listOf("Run Date/Time: " + Common.formatDate(dateGenerated, "MMM dd, yyyy HH:mm a")))
        styles.add(listOf())

        rows.add(listOf())
        styles.add(listOf())

        rows.add(listOf("Stay In Report: " +
                (if (cutoffDate != null) "Cutoff Date " + Common.formatDate(cutoffDate!!, "MMMM dd, yyyy") else "") +
                (if (parkerType != null) (if (cutoffDate != null) " - " else "") + "Parker Type " + parkerType!!.code  else "")
        ))
        styles.add(listOf("b"))

        rows.add(listOf())
        styles.add(listOf())

        return Section(rows, styles)
    }

    private fun getFilename(): String {
        val filename =
            "Stay_In_Report_${Common.formatDate(dateGenerated, "yyyyMMdd_HHmmss")}"
        return filename.replace("([^a-zA-Z0-9]|\\s)+".toRegex(), "_") + ".xlsx"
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