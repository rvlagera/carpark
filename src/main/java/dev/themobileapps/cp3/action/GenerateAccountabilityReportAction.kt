package dev.themobileapps.cp3.action

import dev.themobileapps.cp3.enums.RetailTransactionStatus
import dev.themobileapps.cp3.model.ParkerType
import dev.themobileapps.cp3.model.Terminal
import dev.themobileapps.cp3.service.ExcelReportService
import dev.themobileapps.cp3.service.Section
import dev.themobileapps.cp3.service.SystemParameterService
import dev.themobileapps.cp3.service.TableHeaderMultiple
import dev.themobileapps.cp3.utility.Common
import dev.themobileapps.cp3.utility.EntityUtil
import org.openxava.actions.IForwardAction
import org.openxava.actions.ViewBaseAction
import org.openxava.jpa.XPersistence
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.*
import javax.persistence.EntityManager

class GenerateAccountabilityReportAction : ViewBaseAction(), IForwardAction {

    private var startDate: Date? = null
    private var endDate: Date? = null
    private var terminal: Terminal? = null
    private var dateGenerated = Date()
    private lateinit var parkerTypes: List<ParkerType>

    override fun execute() {
        startDate = view.getValue("startDate") as Date?
        endDate = view.getValue("endDate") as Date?
        val terminalId = view.getValue("terminal.id") as? Int ?: 0
        terminal = EntityUtil.find(Terminal::class.java, terminalId)

        if (startDate == null || endDate == null) {
            addError("start_end_date_required", "Start date and end date are required")
            return
        }
        if (startDate!!.after(endDate)) {
            addError("invalid_date_range", "Start date must be before or equal to end date")
            return
        }
        if (terminal == null) {
            addError("terminal_required", "Terminal is required")
            return
        }

        if (process()) {
            addMessage("report_success", "Accountability Report")
        } else {
            addError("report_error", "Accountability Report")
        }
    }

    private fun process(): Boolean {
        var result = false

        try {
            // get parker types
            parkerTypes = getParkingTypes()

            val report = ExcelReportService(Common.getReportSavePath() + getFilename())

            val columnWidths = mutableListOf(
                15, 15, 15,
                15, 9, 13
            )
            for (parkerType in parkerTypes) {
                columnWidths.add(9)
                columnWidths.add(13)
            }
            val sheetIndex = report.createSheet(
                name = "Accountability Report",
                columnWidths = columnWidths,
            )

            // write header
            val (headerRows, headerStyles) = buildSheetHeader()
            report.writeSection(
                sheetIndex = sheetIndex,
                data = headerRows,
                styles = headerStyles
            )

            // write table
            val (tableColumnList, tableStyles) = buildTableHeader()
            report.createTableMultiHeader(
                sheetIndex = sheetIndex,
                headers = tableColumnList,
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

    private fun getParkingTypes(): List<ParkerType> {
        val result: List<ParkerType>

        val em: EntityManager = XPersistence.createManager()

        val startCalendar = Calendar.getInstance().apply {
            time = startDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCalendar = Calendar.getInstance().apply {
            time = endDate
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        val query = em.createQuery(
            "SELECT DISTINCT rt.parkerType FROM RetailTransaction rt " +
                    "WHERE rt.timeOfEntry BETWEEN :startDate AND :endDate " +
                    "ORDER BY rt.parkerType.code", ParkerType::class.java
        )
        query.setParameter("startDate", startCalendar.time)
        query.setParameter("endDate", endCalendar.time)

        val parkerTypes = query.resultList as List<ParkerType>

        // Prioritize CAR, MOTORCYCLE, and DELIVERY
        val prioritizedTypes = mutableListOf<ParkerType>()
        val remainingTypes = mutableListOf<ParkerType>()

        val carType = parkerTypes.find { it.code == "CAR" }
        val motorcycleType = parkerTypes.find { it.code == "MOTORCYCLE" }
        val deliveryType = parkerTypes.find { it.code == "DELIVERY" }

        carType?.let { prioritizedTypes.add(it) }
        motorcycleType?.let { prioritizedTypes.add(it) }
        deliveryType?.let { prioritizedTypes.add(it) }

        parkerTypes.forEach {
            if (it != carType && it != motorcycleType && it != deliveryType) {
                remainingTypes.add(it)
            }
        }
        result = prioritizedTypes + remainingTypes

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

        var lastDate: Date? = null
        val dateFormat = SimpleDateFormat("MM/dd/yyyy")

        val startCalendar = Calendar.getInstance().apply {
            time = startDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCalendar = Calendar.getInstance().apply {
            time = endDate
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        while (startCalendar.time.before(endCalendar.time)) {
            val currentDate = startCalendar.time

            for (hour in 0 until 24) {
                val record: MutableList<Any?> = mutableListOf()

                // Date
                if (lastDate == null || !dateFormat.format(currentDate).equals(dateFormat.format(lastDate))) {
                    record.add(Common.formatDate(currentDate))
                    lastDate = currentDate
                } else {
                    record.add("")
                }

                // Time
                val startTime = String.format("%02d:00", hour)
                val endTime = String.format("%02d:59", hour)
                record.add("$startTime - $endTime")

                // Grace Period Count
                val gracePeriodCount = getCount(currentDate, hour, "gracePeriod")
                record.add(gracePeriodCount.toDouble())

                // Complimentary Count
                val complimentaryCount = getCount(currentDate, hour, "complimentary")
                record.add(complimentaryCount.toDouble())

                // Lost Ticket Count and Amount
                val lostTicket = getLostTicketCountAndAmount(currentDate, hour)
                record.add(lostTicket.first.toDouble())
                record.add(lostTicket.second.toDouble())

                for (parkerType in parkerTypes) {
                    val data = getParkerTypeCountAndAmount(currentDate, hour, parkerType.code!!)
                    record.add(data.first.toDouble())
                    record.add(data.second.toDouble())
                }

                records.add(record)
            }

            startCalendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        return records
    }

    private fun getCount(date: Date, hour: Int, type: String): Int {
        val em: EntityManager = XPersistence.createManager()

        val startCalendar = Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val endCalendar = Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        val query = em.createQuery(
            """
            SELECT COUNT(rt) FROM RetailTransaction rt
            WHERE rt.paymentTerminal = :terminal
            AND rt.timeOfPayment BETWEEN :startDate AND :endDate
            AND rt.status IN :statuses
            AND rt.$type = true
        """.trimIndent(), Long::class.javaObjectType
        )

        query.setParameter("terminal", terminal)
        query.setParameter("startDate", startCalendar.time)
        query.setParameter("endDate", endCalendar.time)
        query.setParameter("statuses", listOf(RetailTransactionStatus.Paid, RetailTransactionStatus.Exited))
        val result = query.singleResult.toInt()

        if (em.isOpen) em.close()

        return result
    }

    private fun getLostTicketCountAndAmount(date: Date, hour: Int): Pair<Int, BigDecimal> {
        val em: EntityManager = XPersistence.createManager()

        val startCalendar = Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val endCalendar = Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        val query = em.createQuery(
            """
            SELECT COUNT(rt), SUM(rt.totalAmount) FROM RetailTransaction rt
            WHERE rt.paymentTerminal = :terminal
            AND rt.timeOfPayment BETWEEN :startDate AND :endDate
            AND rt.status IN :statuses
            AND rt.lostTicket = true
        """.trimIndent()
        )

        query.setParameter("terminal", terminal)
        query.setParameter("startDate", startCalendar.time)
        query.setParameter("endDate", endCalendar.time)
        query.setParameter("statuses", listOf(RetailTransactionStatus.Paid, RetailTransactionStatus.Exited))

        val result = query.resultList
        var count = 0
        var amount = BigDecimal.ZERO

        if (result.isNotEmpty()) {
            val row = result[0] as Array<*>
            val countObj = row[0]
            val amountObj = row[1]

            count = (countObj as? Long)?.toInt() ?: 0
            amount = (amountObj as? BigDecimal) ?: BigDecimal.ZERO
        }

        if (em.isOpen) em.close()

        return Pair(count, amount)
    }

    private fun getParkerTypeCountAndAmount(date: Date, hour: Int, parkerTypeCode: String): Pair<Int, BigDecimal> {
        val em: EntityManager = XPersistence.createManager()

        val parkerType: ParkerType = EntityUtil.find(ParkerType::class.java, "code", parkerTypeCode)
            ?: return Pair(0, BigDecimal.ZERO)

        val startCalendar = Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val endCalendar = Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        val query = em.createQuery(
            """
            SELECT COUNT(rt), SUM(rt.totalAmount) FROM RetailTransaction rt
            WHERE rt.paymentTerminal = :terminal
            AND rt.timeOfPayment BETWEEN :startDate AND :endDate
            AND rt.status IN :statuses
            AND rt.parkerType = :parkerType
            AND rt.gracePeriod = false
            AND rt.complimentary = false
            AND rt.lostTicket = false
        """.trimIndent()
        )

        query.setParameter("terminal", terminal)
        query.setParameter("startDate", startCalendar.time)
        query.setParameter("endDate", endCalendar.time)
        query.setParameter("statuses", listOf(RetailTransactionStatus.Paid, RetailTransactionStatus.Exited))
        query.setParameter("parkerType", parkerType)

        val result = query.resultList
        var count = 0
        var amount = BigDecimal.ZERO

        if (result.isNotEmpty()) {
            val row = result[0] as Array<*>
            val countObj = row[0]
            val amountObj = row[1]

            count = (countObj as? Long)?.toInt() ?: 0
            amount = (amountObj as? BigDecimal) ?: BigDecimal.ZERO
        }

        if (em.isOpen) em.close()

        return Pair(count, amount)
    }

    private fun buildTableHeader(): TableHeaderMultiple {
        val columnList: MutableList<List<String>> = mutableListOf()
        var columns = mutableListOf("Date", "Time", "Grace Period", "Complimentary", "Lost Ticket{m}", "")
        val styles: MutableList<Any?> = mutableListOf("c", "c", "r,n", "r,n", "r,n", "r,a")
        for (parkerType in parkerTypes) {
            columns.add((parkerType.code ?: "") + "{m}")
            columns.add("")
            styles.add("r,n")
            styles.add("r,a")
        }
        columnList.add(columns)
        columns = mutableListOf("", "", "", "", "Count", "Amount")
        for (parkerType in parkerTypes) {
            columns.add("Count")
            columns.add("Amount")
        }
        columnList.add(columns)
        return TableHeaderMultiple(
            columnList,
            styles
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

        rows.add(listOf("Accountability Report: " +
                "Terminal " + terminal?.code + " - " +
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
            "Accountability_Report_${Common.formatDate(dateGenerated, "yyyyMMdd_HHmmss")}"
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