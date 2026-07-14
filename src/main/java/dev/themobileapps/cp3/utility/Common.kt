package dev.themobileapps.cp3.utility

import org.openxava.util.Users
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date

object Common {

    fun getCurrentUser(): String {
        var currentUser = Users.getCurrentUserInfo()?.email
        if (currentUser.isNullOrBlank()) {
            return Users.getCurrent()
        } else {
            return currentUser
        }
    }

    fun dateToString(date: Date, pattern: String): String {
        return SimpleDateFormat(pattern).format(date)
    }

    fun isWindows(): Boolean {
        return System.getProperty("os.name").lowercase().contains("win")
    }

    fun getSavePath(): String {
        val homePath = StringBuilder()
        if (Common.isWindows()) {
            return System.getenv("USERPROFILE") + "\\Desktop\\GeneratedReports\\"
        } else {
            homePath.append(System.getenv("HOME"))
        }
        return homePath.append("/").toString().replace("\\\\".toRegex(), "/")
    }

    fun getReportSavePath(): String {
        val osName = System.getProperty("os.name").lowercase()
        return when {
            "win" in osName -> System.getenv("USERPROFILE") + "\\Desktop\\GeneratedReports\\"
            "mac" in osName -> System.getenv("HOME") + "/Desktop/GeneratedReports/"
            listOf("nix", "nux", "aix", "sunos").any { it in osName }  -> "/opt/tomcat/GeneratedReports/"
            else -> System.getenv("HOME") + "/GeneratedReports/"
        }
    }

    fun formatDate(date: Date, pattern: String = "MM/dd/yyyy"): String {
        return SimpleDateFormat(pattern).format(date)
    }

    fun formatDate(date: LocalDateTime?, format: String = "MM/dd/yyyy"): String {
        if (date == null) return ""

        return DateTimeFormatter.ofPattern(format).format(date)
    }

    fun formatCurrency(amount: BigDecimal?, pattern: String = "##,##0.00"): String {
        val symbols = DecimalFormatSymbols()
        val formatter = DecimalFormat(pattern, symbols)

        return formatter.format(amount ?: BigDecimal.ZERO)
    }

    fun formatNumber(number: Int?, length: Int): String {
        var result = "0".repeat(length)
        if (number == null) return result

        return (result + number.toString()).takeLast(length)
    }

    fun formatDuration(duration: Int?): String {
        if (duration == null) return ""

        val hours = duration / 60
        val minutes = duration % 60

        return if (hours > 0) "$hours hr. $minutes min." else "$minutes min."
    }

}