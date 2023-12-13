package dev.themobileapps.cp3.action

import dev.themobileapps.cp3.enums.RetailTransactionStatus
import dev.themobileapps.cp3.model.DiscountType
import dev.themobileapps.cp3.model.RetailTransaction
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


class GenerateBirScPwdSalesReportAction : ViewBaseAction(), IForwardAction {

    private val SHEET_NAME = "BIRSCPWDSalesReport"

    private var current: Date
    private var savePath: String
    private var filename: String = ""
    private var terminal: Terminal? = null
    private val transactionDate: Date? = null
    private lateinit var startDate: Date
    private lateinit var endDate: Date

    init {
        current = Date()
        savePath = Common.getSavePath()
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
        param["date_printed"] = "Date/Time Generated:  " + Common.dateToString(current, "MMM d, yyyy h:mm a")
        param["printed_by"] = "Printed By:  $currentUser"
        param["report_range"] =
            (("Report Range:  " + Common.dateToString(startDate, "MMM d, yyyy")).toString() + " to " +
                    Common.dateToString(endDate, "MMM d, yyyy"))
        try {
            val transactionIds = getTransactions()
            for (transactionId: Int in transactionIds) {
                val transaction = em.find(RetailTransaction::class.java, transactionId)
                if (transaction != null) {
                    val orNo = transaction.orNo.toString()
                    var discountInfo: String = ""
                    val amount = transaction.totalAmount
                    var grossSales = BigDecimal.ZERO
                    var vatExempt = BigDecimal.ZERO
                    var discount = BigDecimal.ZERO
                    var lessVat = BigDecimal.ZERO
                    val remarks = ""

                    // Senior Citizen
                    if (transaction.discountType!!.code!!.compareTo("SC") == 0) {
                        vatExempt = transaction.vatExempt!!
                        discountInfo = "SC: " + transaction.discountName + " " + transaction.discountNo
                        discount = transaction.discount!!
                        lessVat = transaction.vatDiscount!!
                        grossSales = transaction.subtotal!!
                    } else if (transaction.discountType!!.code!!.compareTo("PWD") == 0) {
                        vatExempt = transaction.vatExempt!!
                        discountInfo = "PWD: " + transaction.discountName + " " + transaction.discountNo
                        discount = transaction.discount!!
                        lessVat = transaction.vatDiscount!!
                        grossSales = transaction.subtotal!!
                    }
                    records.add(
                        listOf(
                            Common.dateToString(transaction.timeOfPayment!!, "MM/dd/yyyy HH:mm"),
                            orNo,
                            discountInfo,
                            grossSales.toString(),
                            lessVat.toString(),
                            vatExempt.toString(),
                            discount.toString(),
                            amount.toString(),
                            remarks
                        )
                    )
                }
            }
            param["records"] = records
            param["records_format"] = listOf(
                "date",
                "general",
                "general",
                "money",
                "money",
                "money",
                "money",
                "money",
                "general"
            )
            val ce = CreateExcel(
                templatePath = "reports/BIR_SC_PWD_Sales_Report.xlsx",
                sheetIndex = 0,
                savePath = savePath + filename,
                sheetName = SHEET_NAME,
                placeholders = param
            )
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

    private fun getTransactions(): List<Int> {
        val result: MutableList<Int> = ArrayList()
        val em = XPersistence.createManager()

        // define date range
        val date = "yyyy-MM-dd"
        val dateTime = "yyyy-MM-dd HH:mm:ss"
        var startRange: Date? = transactionDate
        var endRange: Date? = transactionDate
        try {
            startRange = SimpleDateFormat(dateTime).parse(
                SimpleDateFormat(date).format(startDate) +
                        " 00:00:00"
            )
            endRange = SimpleDateFormat(dateTime).parse(
                SimpleDateFormat(date).format(endDate) +
                        " 23:59:59"
            )
        } catch (e: ParseException) {
            // do nothing
        }

        // get SC and PWD discount type
        var query = em.createQuery(
        "SELECT d " +
                "FROM DiscountType d " +
                "WHERE d.code in :discountList"
        )
        query.setParameter("discountList", listOf("SC", "PWD"))
        val discountTypes = query.resultList
        val searchTypes = discountTypes.map { it as DiscountType }

        // get first POS Day within range
        query = em.createQuery(
        "SELECT t " +
                "FROM TransactionDay t " +
                "WHERE t.terminal = :terminal AND " +
                "t.openedAt BETWEEN :startRange AND :endRange " +
                "ORDER BY t.id"
        )
        query.setParameter("terminal", terminal)
        query.setParameter("startRange", startRange)
        query.setParameter("endRange", endRange)
        val posDays = query.resultList
        for (posDay in posDays) {
            if (posDay is TransactionDay) {
                query = em.createQuery(
                "SELECT r " +
                        "FROM RetailTransaction r " +
                        "WHERE r.transactionDay = :transactionDay AND " +
                        "r.status in :statusList AND " +
                        "r.discountType in :searchTypes " +
                        "ORDER BY r.orNo"
                )
                query.setParameter("transactionDay", posDay)
                query.setParameter("statusList",
                    EnumSet.of(RetailTransactionStatus.Exited, RetailTransactionStatus.Paid)
                )
                query.setParameter("searchTypes", searchTypes)
                val transactions = query.resultList
                for (transaction in transactions) {
                    if (transaction is RetailTransaction) {
                        transaction.id?.let { result.add(it) }
                    }
                }
            }
        }

        if (em.isOpen) {
            em.close()
        }

        return result
    }


    /**
     * Get user-selected Retail Exit Terminal.
     *
     * @return Instance of RetailExitTerminal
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
        return ("/DownloadGeneratedFile?path=$savePath&filename=$filename").replace("\\", "/")
    }

    override fun inNewWindow(): Boolean {
        return true
    }

}