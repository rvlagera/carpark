package dev.themobileapps.cp3.action

import dev.themobileapps.cp3.model.PaymentType
import dev.themobileapps.cp3.model.RetailTransaction
import dev.themobileapps.cp3.service.ExcelReportService
import dev.themobileapps.cp3.service.Section
import dev.themobileapps.cp3.service.SystemParameterService
import dev.themobileapps.cp3.service.TableHeader
import dev.themobileapps.cp3.utility.Common
import org.openxava.actions.IForwardAction
import org.openxava.actions.ViewBaseAction
import org.openxava.jpa.XPersistence
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.*
import javax.persistence.EntityManager

class GeneratePaymentTypeTransactionReportAction : ViewBaseAction(), IForwardAction {

    private var startDate: Date? = null
    private var endDate: Date? = null
    private var paymentTypes: List<PaymentType> = listOf()
    private var dateGenerated = Date()

    override fun execute() {
        startDate = view.getValue("startDate") as Date?
        endDate = view.getValue("endDate") as Date?
        val paymentTypeList = view.getValueString("paymentTypes")
        paymentTypes = getPaymentTypes(paymentTypeList)

        if (startDate == null || endDate == null) {
            addError("start_end_date_required", "Start date and end date are required")
            return
        }
        if (startDate!!.after(endDate)) {
            addError("invalid_date_range", "Start date must be before or equal to end date")
            return
        }

        if (paymentTypes.isEmpty()) {
            addError("payment_type_required", "Payment Type is required")
            return
        }

        if (process()) {
            addMessage("report_success", "Retail Transaction Report")
        } else {
            addError("report_error", "Retail Transaction Report")
        }
    }

    private fun process(): Boolean {
        var result = false

        try {
            val report = ExcelReportService(Common.getReportSavePath() + getFilename())
            val sheetIndex = report.createSheet(
                name = "Payment Types",
                columnWidths = listOf(
                    18, 15, 10,
                    15, 12, 12,
                    12, 12, 30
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

    private fun getPaymentTypes(paymentTypeList: String): List<PaymentType> {
        val em: EntityManager = XPersistence.createManager()

        val paymentTypeCodes = paymentTypeList.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val query = em.createQuery(
            "SELECT pt FROM PaymentType pt WHERE pt.code IN :codes", PaymentType::class.java)
        query.setParameter("codes", paymentTypeCodes)
        val result = query.resultList

        if (em.isOpen) em.close()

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

        val sb = StringBuilder("SELECT rt FROM RetailTransaction rt WHERE rt.timeOfPayment IS NOT NULL ")

        // Adjust dates to cover the whole start and end days
        val startCal = Calendar.getInstance().apply {
            time = startDate!!
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCal = Calendar.getInstance().apply {
            time = endDate!!
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        sb.append("AND rt.timeOfPayment BETWEEN :startDate AND :endDate ")
        sb.append("AND rt.paymentType IN :paymentTypes ")
        sb.append("ORDER BY rt.timeOfPayment ASC") // Order by payment time

        val query = em.createQuery(sb.toString(), RetailTransaction::class.java)
        query.setParameter("startDate", startCal.time)
        query.setParameter("endDate", endCal.time)
        query.setParameter("paymentTypes", paymentTypes)

        val transactions = query.resultList
        for (transaction in transactions) {
            val record = mutableListOf<Any?>()
            record.add(Common.formatDate(transaction.timeOfPayment!!, "MM/dd/yyyy HH:mm"))
            record.add(transaction.plateNo ?: "")
            val durationMinutes = BigDecimal(transaction.parkingDuration ?: 0).divide(
                BigDecimal(60), 1,
                RoundingMode.HALF_UP)
            record.add(durationMinutes.toDouble())
            record.add(transaction.parkerType?.code ?: "")
            record.add(transaction.orNo ?: "")
            record.add((transaction.totalAmount ?: BigDecimal.ZERO).toDouble())
            record.add(transaction.paymentType?.code ?: "")
            record.add(transaction.paymentRefNo ?: "")
            record.add(transaction.notes ?: "")

            records.add(record)
        }

        if (em.isOpen) em.close()

        return records
    }

    private fun buildTableHeader(): TableHeader {
        return TableHeader(
            listOf(
                "Payment Date/Time", "Plate No.", "Duration",
                "Parker Type", "SI No.", "Amount{t}",
                "Payment Type", "Payment Ref. No.", "Notes"
            ),
            listOf(
                "c", "l", "r,a",
                "l", "c", "r,a",
                "l", "l", "l"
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

        val paymentTypeCodes = paymentTypes.joinToString(", ") { it.code!! }
        rows.add(listOf("Payment Type Transaction Report: " +
                "Payment Types " + paymentTypeCodes + " - " +
                Common.formatDate(startDate!!, "MMMM dd, yyyy") +
                " to " + Common.formatDate(endDate!!, "MMMM dd, yyyy")
        ))
        styles.add(listOf("b"))

        rows.add(listOf())
        styles.add(listOf())

        return Section(rows, styles)
    }

    private fun getFilename(): String {
        val filename =
            "Payment_Type_Transaction_Report_${Common.formatDate(dateGenerated, "yyyyMMdd_HHmmss")}"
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