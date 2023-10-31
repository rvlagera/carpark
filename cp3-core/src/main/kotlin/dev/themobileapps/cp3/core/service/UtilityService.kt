package dev.themobileapps.cp3.core.service

import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class UtilityService {
    fun formatDate(date: LocalDateTime?): String {
        return formatDate(date, "MM/dd/yyyy")
    }

    fun formatDate(date: LocalDateTime?, format: String): String {
        if (date == null) return ""

        return DateTimeFormatter.ofPattern(format).format(date)
    }

    fun formatTime(date: LocalDateTime?): String {
        return formatTime(date, "HH:mma")
    }

    fun formatTime(date: LocalDateTime?, format: String): String {
        if (date == null) return ""

        return DateTimeFormatter.ofPattern(format).format(date)
    }

    fun formatCurrency(amount: BigDecimal?): String {
        val symbols = DecimalFormatSymbols()
        val formatter = DecimalFormat("##,##0.00", symbols)

        return formatter.format(amount ?: BigDecimal.ZERO)
    }

    fun formatNumber(number: Int?, length: Int): String {
        var result = "0".repeat(length)
        if (number == null) return result

        return (result + number.toString()).takeLast(length)
    }
}