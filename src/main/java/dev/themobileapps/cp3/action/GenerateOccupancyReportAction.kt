package dev.themobileapps.cp3.action

import dev.themobileapps.cp3.model.ParkerType
import dev.themobileapps.cp3.service.*
import dev.themobileapps.cp3.utility.Common
import org.openxava.actions.IForwardAction
import org.openxava.actions.ViewBaseAction
import org.openxava.jpa.XPersistence
import java.time.LocalTime
import java.util.*
import javax.persistence.EntityManager

class GenerateOccupancyReportAction : ViewBaseAction(), IForwardAction {

    private var startDate: Date? = null
    private var endDate: Date? = null
    private var dateGenerated = Date()
    private lateinit var parkerTypes: List<ParkerType>

    override fun execute() {
        startDate = view.getValue("startDate") as Date?
        endDate = view.getValue("endDate") as Date?

        if (startDate == null || endDate == null) {
            addError("start_end_date_required", "Start date and end date are required")
            return
        }
        if (startDate!!.after(endDate)) {
            addError("invalid_date_range", "Start date must be before or equal to end date")
            return
        }

        if (process()) {
            addMessage("report_success", "Occupancy Report")
        } else {
            addError("report_error", "Occupancy Report")
        }
    }

    private fun process(): Boolean {
        var result = false

        try {
            // get parker types
            parkerTypes = getParkingTypes()

            val report = ExcelReportService(Common.getReportSavePath() + getFilename())

            val columnWidths = mutableListOf(
                15, 15
            )
            for (parkerType in parkerTypes) {
                columnWidths.add(10)
                columnWidths.add(10)
            }
            val sheetIndex = report.createSheet(
                name = "Occupancy Report",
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

        var lastDate: Date? = null

        while (startCalendar.time.before(endCalendar.time)) {
            val currentDate = startCalendar.time
            val currentDayStart = startCalendar.clone() as Calendar
            currentDayStart.set(Calendar.HOUR_OF_DAY, 0)
            currentDayStart.set(Calendar.MINUTE, 0)
            currentDayStart.set(Calendar.SECOND, 0)
            currentDayStart.set(Calendar.MILLISECOND, 0)

            for (hour in 0 until 24) {
                val record: MutableList<Any?> = mutableListOf()

                // Date Column
                if (lastDate == null || !isSameDay(currentDate, lastDate)) {
                    record.add(Common.formatDate(currentDate))
                    lastDate = currentDate
                } else {
                    record.add("")
                }

                // Time Column
                val startTime = LocalTime.of(hour, 0)
                val endTime = LocalTime.of(hour, 59)
                record.add("$startTime - $endTime")

                // Parker Type Counts
                for (parkerType in parkerTypes) {
                    val inCount = getTransactionCount(
                        date = currentDayStart.time,
                        hour = hour,
                        parkerType = parkerType,
                        isIn = true
                    )
                    val outCount = getTransactionCount(
                        date = currentDayStart.time,
                        hour = hour,
                        parkerType = parkerType,
                        isIn = false
                    )
                    record.add(inCount.toDouble())
                    record.add(outCount.toDouble())
                }
                records.add(record)
            }
            startCalendar.add(Calendar.DAY_OF_MONTH, 1) // Move to the next day
            lastDate = null
        }
        return records
    }

    private fun isSameDay(date1: Date, date2: Date): Boolean {
        val cal1 = Calendar.getInstance()
        cal1.time = date1
        val cal2 = Calendar.getInstance()
        cal2.time = date2
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun getTransactionCount(date: Date, hour: Int, parkerType: ParkerType, isIn: Boolean): Int {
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

        val baseQuery = if (isIn) {
            "SELECT COUNT(rt) FROM RetailTransaction rt " +
                    "WHERE rt.parkerType = :parkerType " +
                    "AND rt.timeOfEntry BETWEEN :startDate AND :endDate "
        } else {
            "SELECT COUNT(rt) FROM RetailTransaction rt " +
                    "WHERE rt.parkerType = :parkerType " +
                    "AND rt.timeOfExit IS NOT NULL " +
                    "AND rt.timeOfExit BETWEEN :startDate AND :endDate "
        }

        val query = em.createQuery(baseQuery, java.lang.Long::class.java)

        query.setParameter("parkerType", parkerType)
        query.setParameter("startDate", startCalendar.time)
        query.setParameter("endDate", endCalendar.time)

        val result = query.singleResult.toInt()

        if (em.isOpen) em.close()

        return result
    }

    private fun buildTableHeader(): TableHeaderMultiple {
        val columnList: MutableList<List<String>> = mutableListOf()
        val styles: MutableList<Any?> = mutableListOf("c", "c")
        var columns = mutableListOf("Date", "Time")
        for (parkerType in parkerTypes) {
            columns.add((parkerType.code ?: "") + "{m}")
            columns.add("")
            styles.add("r,n")
            styles.add("r,n")
        }
        columnList.add(columns)
        columns = mutableListOf("", "")
        for (parkerType in parkerTypes) {
            columns.add("In")
            columns.add("Out")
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

        rows.add(listOf("Occupancy Report: " +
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
            "Occupancy_Report_${Common.formatDate(dateGenerated, "yyyyMMdd_HHmmss")}"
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