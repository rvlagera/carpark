package dev.themobileapps.cp3.action

import dev.themobileapps.cp3.model.Terminal
import dev.themobileapps.cp3.model.TransactionDay
import dev.themobileapps.cp3.service.SystemParameterService
import dev.themobileapps.cp3.utility.Common
import org.openxava.actions.IForwardAction
import org.openxava.actions.ViewBaseAction
import org.openxava.jpa.XPersistence
import org.openxava.util.Users
import java.io.File
import java.math.BigDecimal
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap


class GenerateBirSalesSummaryReportAction : ViewBaseAction(), IForwardAction {

    private val SHEET_NAME = "BIRSalesSummaryReport"

    private lateinit var current: Date
    private var savePath: String = ""
    private var filename: String = ""
    private var terminal: Terminal? = null
    private lateinit var startDate: Date
    private lateinit var endDate: Date

    fun GenerateBirSalesSummaryReportAction() {
        current = Date()
        savePath = getSavePath()
    }

    @Throws(Exception::class)
    override fun execute() {
        // Create the save path initially to avoid error later
        val file = File(savePath)
        if (!file.exists() && !file.mkdirs()) {
            println("Cannot create save folder!")
            addError("create_directory_error", savePath)
        }
        if (process()) {
            addMessage("report_generate_success", "BirReport")
        } else {
            addError("report_generate_error", "BirReport")
        }
        println()
    }

    /**
     * Process the report.
     *
     * @return True if processing of report occurs no error, otherwise false
     */
    private fun process(): Boolean {
        val em = XPersistence.createManager()
        terminal = getTerminal()
        if (terminal != null) {
            terminal = em.find(Terminal::class.java, terminal!!.id)
        }
        startDate = view.getValue("startDate") as Date
        endDate = view.getValue("endDate") as Date
        val date = "yyyy-MM-dd"
        val dateTime = "yyyy-MM-dd HH:mm:ss"
        try {
            startDate = SimpleDateFormat(dateTime).parse(SimpleDateFormat(date).format(startDate) + " 00:00:00")
            endDate = SimpleDateFormat(dateTime).parse(SimpleDateFormat(date).format(endDate) + " 00:00:00")
        } catch (e: ParseException) {
            // TODO Auto-generated catch block
            e.printStackTrace()
        }
        filename = getFilename() + ".xlsx"
        val file = File(filename)
        if (file.exists()) {
            file.delete() // To ensure a completely new copy
        }
        if (em.isOpen) {
            em.close()
        }
        return generate()
    }

    /**
     * Generate BIR Monthly report.
     *
     * @return True if BIR Monthly report generated successfully, otherwise
     * false
     */
    private fun generate(): Boolean {
        var result = false
        val em = XPersistence.createManager()
        val param: MutableMap<String, Any> = HashMap()
        val records: MutableList<List<String>> = ArrayList()
        // Setup parameters
        var terminal: Terminal? = null
        if (getTerminal()!!.id!! > 0) {
            terminal = em.find(Terminal::class.java, getTerminal()!!.id)
        }

        val systemParameterService = SystemParameterService()
        val companyName: String = systemParameterService.getParameterValue("Company Name") ?: ""
        val facilityName: String = systemParameterService.getParameterValue("Facility Name") ?: ""
        val facilityAddress: String = systemParameterService.getParameterValue("Facility Address") ?: ""
        val companyTIN: String = systemParameterService.getParameterValue("Company TIN") ?: ""
        val posName: String = systemParameterService.getParameterValue("POS Name") ?: ""
        var currentUser = Users.getCurrentUserInfo().email
        currentUser = if (currentUser == null || currentUser === "") Users.getCurrent() else currentUser
        currentUser = currentUser ?: ""
        param["company_name"] = companyName
        param["facility_name"] = facilityName
        param["facility_address"] = facilityAddress
        param["company_tin"] = "VAT REG TIN $companyTIN"
        param["pos_name"] = posName
        param["serial_no"] = "Serial No.:  " + terminal!!.serialNo
        param["min_no"] = "Machine Identification No.:  " + terminal.accNo
        param["terminal"] = "POS Terminal:  " + terminal.description
        param["date_printed"] = "Date/Time Generated:  " + Common.dateToString(current, "MMM d, yyyy h:mmaa")
        param["printed_by"] = "Printed By:  $currentUser"
        param["report_range"] =
            (("Report Range:  " + Common.dateToString(startDate, "MMM d, yyyy")).toString() + " to " +
                    Common.dateToString(endDate, "MMM d, yyyy"))
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd")
            var refDate = Date(startDate.getTime())
            while (sdf.format(refDate).compareTo(sdf.format(endDate)) <= 0) {
                println("Processing $refDate...")
                var dBegOrNo = ""
                var dEndOrNo = ""
                var dGrandEndSales = BigDecimal.ZERO
                var dGrandBegSales = BigDecimal.ZERO
                val dManualIssued = BigDecimal.ZERO
                var dGrossSales = BigDecimal.ZERO
                var dVatSales = BigDecimal.ZERO
                var dVatGross = BigDecimal.ZERO
                var dVatExempt = BigDecimal.ZERO
                val dZeroRated = BigDecimal.ZERO
                var dDeductSenior = BigDecimal.ZERO
                var dDeductPwd = BigDecimal.ZERO
                var dDeductOthers = BigDecimal.ZERO
                var dDeductReturns = BigDecimal.ZERO
                var dDeductVoids = BigDecimal.ZERO
                var dDeductTotal = BigDecimal.ZERO
                var dAdjvatDsenior = BigDecimal.ZERO
                var dAdjvatDpwd = BigDecimal.ZERO
                var dAdjvatDothers = BigDecimal.ZERO
                var dAdjvatReturns = BigDecimal.ZERO
                var dAdjvatOthers = BigDecimal.ZERO
                var dAdjvatTotal = BigDecimal.ZERO
                var dVatAmount = BigDecimal.ZERO
                var dNetSales = BigDecimal.ZERO
                val dSalesOverrun = BigDecimal.ZERO
                var dTotalIncome = BigDecimal.ZERO
                val dResetCounter = "N/A"
                var dZCounter = ""
                val dRemarks = ""
                val posDayId = getTransactionDayId(refDate)
                val posDay = em.find(TransactionDay::class.java, posDayId)
                if (posDay != null) {
                    dBegOrNo = posDay.begOrNo.toString()
                    dEndOrNo = posDay.endOrNo.toString()
                    dGrandEndSales = posDay.endGrandSales
                    dGrandBegSales = posDay.begGrandSales
                    dGrossSales = posDay.grossSales
                    dVatSales = posDay.vatSales
                    dVatGross = posDay.vat
                    dVatExempt = posDay.vatExempt
                    dDeductSenior = posDay.deductSenior
                    dDeductPwd = posDay.deductPwd
                    dDeductOthers = posDay.deductOthers
                    dDeductReturns = posDay.deductReturns
                    dDeductVoids = posDay.deductVoids
                    dDeductTotal = dDeductSenior.add(dDeductPwd).add(dDeductOthers)
                        .add(dDeductReturns).add(dDeductVoids)
                    dAdjvatDsenior = posDay.adjvatDsenior
                    dAdjvatDpwd = posDay.adjvatDpwd
                    dAdjvatDothers = posDay.adjvatDothers
                    dAdjvatReturns = posDay.adjvatReturns
                    dAdjvatOthers = posDay.adjvatOthers
                    dAdjvatTotal = dAdjvatDsenior.add(dAdjvatDpwd).add(dAdjvatDothers)
                        .add(dAdjvatReturns).add(dAdjvatOthers)
                    dVatAmount = posDay.vatPayable
                    dNetSales = posDay.netSales
                    dTotalIncome = posDay.netSales
                    dZCounter = java.lang.String.valueOf(posDay.zcounter)
                } else {
                    dGrandBegSales = getPreviousPosDayBalance(refDate)
                    dGrandEndSales = dGrandBegSales
                }

                // add to record
                if (!dBegOrNo.isEmpty()) {
                    dBegOrNo = "'" + String.format("%010d", dBegOrNo.toInt())
                    dEndOrNo = "'" + String.format("%010d", dEndOrNo.toInt())
                }
                if (!dZCounter.isEmpty()) {
                    dZCounter = "'" + String.format("%05d", dZCounter.toInt())
                }
                records.add(
                    Arrays.asList(
                        Common.dateToString(refDate, "MM/dd/yyyy"),
                        dBegOrNo,
                        dEndOrNo,
                        dGrandEndSales.toString(),
                        dGrandBegSales.toString(),
                        dManualIssued.toString(),
                        dGrossSales.toString(),
                        dVatSales.toString(),
                        dVatGross.toString(),
                        dVatExempt.toString(),
                        dZeroRated.toString(),
                        dDeductSenior.toString(),
                        dDeductPwd.toString(),
                        dDeductOthers.toString(),
                        dDeductReturns.toString(),
                        dDeductVoids.toString(),
                        dDeductTotal.toString(),
                        dAdjvatDsenior.toString(),
                        dAdjvatDpwd.toString(),
                        dAdjvatDothers.toString(),
                        dAdjvatReturns.toString(),
                        dAdjvatOthers.toString(),
                        dAdjvatTotal.toString(),
                        dVatAmount.toString(),
                        dNetSales.toString(),
                        dSalesOverrun.toString(),
                        dTotalIncome.toString(),
                        dResetCounter,
                        dZCounter,
                        dRemarks
                    )
                )


                // add day to refDate
                val c: Calendar = Calendar.getInstance()
                c.setTime(refDate)
                c.add(Calendar.DATE, 1)
                refDate = c.getTime()
            }
            param["records"] = records
            param["records_format"] = Arrays.asList(
                "date",
                "general",
                "general",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "money",
                "general",
                "number",
                "general"
            )
            val ce = CreateExcel2("BIR_Sales_Summary_Report.xlsx", 0, savePath + filename, SHEET_NAME, param)
            result = ce.execute()
        } catch (e: Exception) {
            e.printStackTrace()
            result = false
        }
        if (em.isOpen) {
            em.close()
        }
        return result
    }

    private fun getTransactionDayId(refDate: Date): Int {
        var result = 0
        val em = XPersistence.createManager()

        // define date range
        val date = "yyyy-MM-dd"
        val dateTime = "yyyy-MM-dd HH:mm:ss"
        var startRange: Date? = Date(refDate.getTime())
        var endRange: Date? = Date(refDate.getTime())
        try {
            startRange = SimpleDateFormat(dateTime).parse(
                SimpleDateFormat(date).format(refDate) +
                        " 00:00:00"
            )
            endRange = SimpleDateFormat(dateTime).parse(
                SimpleDateFormat(date).format(refDate) +
                        " 23:59:59"
            )
        } catch (e: ParseException) {
            // do nothing
        }

        // get first POS Day within range
        val query = em.createQuery(
            "SELECT p.id " +
                    "FROM TransactionDay p " +
                    "WHERE p.terminal = :terminal AND " +
                    "p.openedAt BETWEEN :startRange AND :endRange " +
                    "ORDER BY p.id DESC ", Int::class.java
        )
        query.setParameter("terminal", terminal)
        query.setParameter("startRange", startRange)
        query.setParameter("endRange", endRange)
        val posDayIds = query.resultList
        for (entry: Int in posDayIds) {
            result = entry
            break
        }
        if (em.isOpen) {
            em.close()
        }
        return result
    }


    private fun getPreviousPosDayBalance(refDate: Date): BigDecimal? {
        var result = BigDecimal.ZERO
        val em = XPersistence.createManager()

        // define date range
        val startRange = Date(refDate.getTime())

        // get first POS Day within range
        val query = em.createQuery(
            ("SELECT p " +
                    "FROM TransactionDay p " +
                    "WHERE p.terminal = :terminal AND " +
                    "p.openedAt < :refDate " +
                    "ORDER BY p.id DESC "), TransactionDay::class.java
        )
        query.setParameter("terminal", terminal)
        query.setParameter("refDate", startRange)
        val posDays = query.resultList
        for (posDay: TransactionDay in posDays) {
            result = posDay.begGrandSales
            break
        }
        if (em.isOpen) {
            em.close()
        }
        return result
    }

    /**
     * Get user-selected Terminal.
     *
     * @return Instance of Terminal
     */
    private fun getTerminal(): Terminal? {
        var result: Terminal? = null
        try {
            result = view.getSubview("terminal").entity as Terminal
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

    /**
     * Get user's input for filename.
     *
     * @return Possible filename
     */
    private fun getFilename(): String {
        val result = StringBuilder()
        // Default name
        result.append(SimpleDateFormat("yyyyMMdd").format(startDate))
            .append("_").append(SimpleDateFormat("yyyyMMdd").format(endDate))
            .append("_").append(if (terminal == null) "ALL-Terminal" else terminal!!.description)
            .append("_").append(SHEET_NAME)
        return result.toString().replace("\\s".toRegex(), "-")
    }

    override fun getForwardURI(): String {
        return "/DownloadGeneratedFile?path=$savePath&filename=$filename"
    }

    override fun inNewWindow(): Boolean {
        return true
    }

    /**
     * Get the save path
     *
     * @return Save path
     */
    private fun getSavePath(): String {
        val homePath = StringBuilder()
        if (Common.isWindows()) {
            return System.getenv("USERPROFILE") + "\\Desktop\\GeneratedReports\\"
        } else {
            homePath.append(System.getenv("HOME"))
        }
        return homePath.append("/").toString().replace("\\\\".toRegex(), "/")
    }

}